package com.tiktoklive.bridge;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Очередь действий с ограничением скорости выполнения: события из TikTok
 * прилетают на отдельном сетевом потоке, а выполняться в игре должны только
 * на главном потоке сервера, да ещё и не все разом (иначе шквал лайков
 * положит сервер).
 */
public class ActionQueue {

    private final JavaPlugin plugin;
    private final int actionsPerTick;
    private final ConcurrentLinkedQueue<Action> queue = new ConcurrentLinkedQueue<>();
    private final Random random = new Random();
    private BukkitTask task;

    public ActionQueue(JavaPlugin plugin, int actionsPerTick) {
        this.plugin = plugin;
        this.actionsPerTick = Math.max(1, actionsPerTick);
    }

    public void start() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::drain, 1L, 1L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
        }
        queue.clear();
    }

    public void enqueueAll(List<Action> actions) {
        queue.addAll(actions);
    }

    private void drain() {
        for (int i = 0; i < actionsPerTick; i++) {
            Action action = queue.poll();
            if (action == null) {
                break;
            }
            execute(action);
        }
    }

    private void execute(Action action) {
        try {
            switch (action.type) {
                case COMMAND -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), action.command);
                case EXPLODE -> {
                    for (Location loc : resolveTargets(action.at)) {
                        World world = loc.getWorld();
                        if (world != null) {
                            world.createExplosion(loc, (float) action.power, action.fire, action.breakBlocks);
                        }
                    }
                }
                case DROP_TNT -> {
                    for (Location loc : resolveTargets(action.at)) {
                        spawnFallingTnt(loc, action);
                    }
                }
            }
        } catch (Exception ex) {
            plugin.getLogger().warning("TikTokBridge: ошибка выполнения действия: " + ex.getMessage());
        }
    }

    /**
     * Спавнит настоящую зажжённую тротиловую шашку над целью — она физически
     * падает (гравитация включена, как у ванильного динамита). fuseTicks при
     * спавне — это запас НА ПОЛЁТ (подстраховка, вдруг бомба никогда не
     * коснётся земли). Как только она физически приземлится, отдельный
     * наблюдатель перезаписывает фитиль на groundTicks — ровно столько она
     * ещё шипит и лежит на земле, прежде чем взорваться с настраиваемой
     * силой (Yield). Внешний вид меняется текстур-паком сервера.
     */
    private void spawnFallingTnt(Location target, Action action) {
        World world = target.getWorld();
        if (world == null) {
            return;
        }
        double offsetX = (random.nextDouble() * 2 - 1) * action.spread;
        double offsetZ = (random.nextDouble() * 2 - 1) * action.spread;
        Location spawnLoc = target.clone().add(offsetX, action.height, offsetZ);

        TNTPrimed tnt = world.spawn(spawnLoc, TNTPrimed.class, entity -> {
            entity.setFuseTicks(Math.max(1, action.fuseTicks));
            entity.setYield((float) action.power);
            entity.setIsIncendiary(action.fire);
            if (action.label != null && !action.label.isBlank()) {
                entity.setCustomName("§e§l" + action.label);
                entity.setCustomNameVisible(true);
            }
        });

        watchForLanding(tnt, action.groundTicks);
    }

    /**
     * Раз в тик проверяет, коснулась ли падающая бомба земли (isOnGround()).
     * Как только это случилось — один раз выставляет короткий фитиль
     * (groundTicks), чтобы бомба ещё немного "полежала и пошипела" перед
     * взрывом, независимо от того, с какой высоты и как долго она падала.
     */
    private void watchForLanding(TNTPrimed tnt, int groundTicks) {
        BukkitTask[] holder = new BukkitTask[1];
        holder[0] = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!tnt.isValid() || tnt.isDead()) {
                holder[0].cancel();
                return;
            }
            if (tnt.isOnGround()) {
                tnt.setFuseTicks(Math.max(1, groundTicks));
                holder[0].cancel();
            }
        }, 1L, 1L);
    }

    private List<Location> resolveTargets(String at) {
        List<Location> result = new ArrayList<>();
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());

        if (online.isEmpty()) {
            if (!Bukkit.getWorlds().isEmpty()) {
                World world = Bukkit.getWorlds().get(0);
                result.add(world.getSpawnLocation());
            }
            return result;
        }

        if ("all_players".equalsIgnoreCase(at)) {
            for (Player p : online) {
                result.add(p.getLocation());
            }
        } else {
            Player chosen = online.get(random.nextInt(online.size()));
            result.add(chosen.getLocation());
        }
        return result;
    }
}
