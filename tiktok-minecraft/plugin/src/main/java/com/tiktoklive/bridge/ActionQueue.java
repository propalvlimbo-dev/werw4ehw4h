package com.tiktoklive.bridge;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Очередь действий с ограничением скорости выполнения: события из TikTok
 * прилетают на отдельном сетевом потоке, а выполняться в игре должны только
 * на главном потоке сервера, да ещё и не все разом (иначе шквал лайков
 * положит сервер).
 */
public class ActionQueue implements Listener {

    /**
     * Блок, которым рисуется ОГРОМНАЯ мега-ракета (отдельная модель в
     * текстур-паке, см. assets/minecraft/models/block/dragon_egg.json).
     * Выбран специально редкий декоративный блок, который игроки почти
     * никогда не строят во время стрима, чтобы переопределение его модели
     * ни на что не влияло.
     */
    private static final Material MEGA_ROCKET_MATERIAL = Material.DRAGON_EGG;

    private final JavaPlugin plugin;
    private final int actionsPerTick;
    private final ConcurrentLinkedQueue<Action> queue = new ConcurrentLinkedQueue<>();
    private final Random random = new Random();
    private BukkitTask task;

    /** Какие именно летящие FallingBlock-и — наши мега-ракеты (а не случайный песок/гравий). */
    private final Map<UUID, PendingBoom> pendingMegaRockets = new ConcurrentHashMap<>();

    private record PendingBoom(float power, boolean fire) {
    }

    public ActionQueue(JavaPlugin plugin, int actionsPerTick) {
        this.plugin = plugin;
        this.actionsPerTick = Math.max(1, actionsPerTick);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void start() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::drain, 1L, 1L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
        }
        queue.clear();
        pendingMegaRockets.clear();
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
                case MEGA_ROCKET -> {
                    for (Location loc : resolveTargets(action.at)) {
                        spawnMegaRocket(loc, action);
                    }
                }
            }
        } catch (Exception ex) {
            plugin.getLogger().warning("TikTokBridge: ошибка выполнения действия: " + ex.getMessage());
        }
    }

    /**
     * Спавнит настоящую зажжённую ракету над целью — она физически падает
     * (гравитация включена, как у ванильного динамита). fuseTicks при спавне
     * — это запас НА ПОЛЁТ (подстраховка, вдруг ракета никогда не коснётся
     * земли). Как только она физически приземлится, отдельный наблюдатель
     * перезаписывает фитиль на groundTicks — ровно столько она ещё шипит и
     * лежит на земле, прежде чем взорваться с настраиваемой силой (Yield).
     * Внешний вид меняется текстур-паком сервера (модель block/tnt.json).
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
            applyLabel(entity, action.label);
        });

        watchForLanding(tnt, action.groundTicks);
    }

    /**
     * Спавнит ОГРОМНУЮ мега-ракету с отдельной 3D-моделью (не похожей на
     * обычную мини-ракету — см. assets/minecraft/models/block/dragon_egg.json
     * в текстур-паке). Технически это не TNTPrimed, а FallingBlock — так
     * можно нарисовать произвольный блок/модель, а не только стандартный TNT.
     * Взрывается сразу, как только физически коснётся земли (блок при этом
     * НЕ ставится в мир — только взрыв).
     */
    private void spawnMegaRocket(Location target, Action action) {
        World world = target.getWorld();
        if (world == null) {
            return;
        }
        double offsetX = (random.nextDouble() * 2 - 1) * action.spread;
        double offsetZ = (random.nextDouble() * 2 - 1) * action.spread;
        Location spawnLoc = target.clone().add(offsetX, action.height, offsetZ);

        FallingBlock rocket = world.spawnFallingBlock(spawnLoc, MEGA_ROCKET_MATERIAL.createBlockData());
        rocket.setDropItem(false);
        rocket.setHurtEntities(false);
        rocket.setGravity(true);
        applyLabel(rocket, action.label);

        pendingMegaRockets.put(rocket.getUniqueId(), new PendingBoom((float) action.power, action.fire));
    }

    /**
     * Ловим момент, когда падающий блок (мега-ракета) ФИЗИЧЕСКИ касается
     * земли и собирается превратиться в обычный поставленный блок — отменяем
     * это превращение (блок дракона в мире не появляется) и вместо этого
     * устраиваем настоящий взрыв прямо в точке падения.
     */
    @EventHandler
    public void onFallingBlockLand(EntityChangeBlockEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof FallingBlock)) {
            return;
        }
        PendingBoom boom = pendingMegaRockets.remove(entity.getUniqueId());
        if (boom == null) {
            return; // случайный ванильный падающий блок (песок/гравий) — не трогаем
        }
        event.setCancelled(true);
        Location at = entity.getLocation();
        World world = at.getWorld();
        entity.remove();
        if (world != null) {
            world.createExplosion(at, boom.power(), boom.fire(), true);
        }
    }

    private void applyLabel(Entity entity, String label) {
        if (label != null && !label.isBlank()) {
            entity.setCustomName("§e§l" + label);
            entity.setCustomNameVisible(true);
        }
    }

    /**
     * Раз в тик проверяет, коснулась ли падающая ракета земли (isOnGround()).
     * Как только это случилось — один раз выставляет короткий фитиль
     * (groundTicks), чтобы она ещё немного "полежала и пошипела" перед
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
