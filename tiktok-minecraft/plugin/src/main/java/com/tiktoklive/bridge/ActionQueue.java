package com.tiktoklive.bridge;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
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
            if (action.type == Action.Type.COMMAND) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), action.command);
            } else {
                for (Location loc : resolveTargets(action.at)) {
                    World world = loc.getWorld();
                    if (world != null) {
                        world.createExplosion(loc, (float) action.power, action.fire, action.breakBlocks);
                    }
                }
            }
        } catch (Exception ex) {
            plugin.getLogger().warning("TikTokBridge: ошибка выполнения действия: " + ex.getMessage());
        }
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
