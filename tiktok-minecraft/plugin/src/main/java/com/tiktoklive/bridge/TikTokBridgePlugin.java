package com.tiktoklive.bridge;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;

public class TikTokBridgePlugin extends JavaPlugin {

    private BridgeServer bridgeServer;
    private Thread bridgeThread;
    private RuleEngine ruleEngine;
    private ActionQueue actionQueue;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        FileConfiguration cfg = getConfig();
        int port = cfg.getInt("bridge.port", 7700);
        int actionsPerTick = cfg.getInt("bridge.actionsPerTick", 2);

        this.ruleEngine = new RuleEngine(cfg);

        this.actionQueue = new ActionQueue(this, actionsPerTick);
        this.actionQueue.start();

        this.bridgeServer = new BridgeServer(port, this::onTikTokEvent, getLogger());
        this.bridgeThread = new Thread(bridgeServer, "TikTokBridge-Server");
        this.bridgeThread.setDaemon(true);
        this.bridgeThread.start();

        var executor = new TikTokBridgeCommand(this);
        var command = getCommand("tiktokbridge");
        if (command != null) {
            command.setExecutor(executor);
        }

        getLogger().info("TikTokBridge включён. Жду подключения слушателя на порту " + port + ".");
    }

    @Override
    public void onDisable() {
        if (bridgeServer != null) {
            bridgeServer.shutdown();
        }
        if (actionQueue != null) {
            actionQueue.stop();
        }
    }

    /** Перечитывает config.yml и пересоздаёт движок правил с нуля. */
    public void reloadPlugin() {
        reloadConfig();
        this.ruleEngine = new RuleEngine(getConfig());
    }

    /** Используется и реальными TCP-событиями, и командой /tiktokbridge test. */
    public void simulateEvent(Map<String, Object> event) {
        onTikTokEvent(event);
    }

    private void onTikTokEvent(Map<String, Object> event) {
        Object typeObj = event.get("type");
        if (!(typeObj instanceof String type)) {
            return;
        }

        List<Action> actions;
        switch (type) {
            case "like" -> actions = ruleEngine.onLike(event);
            case "gift" -> actions = ruleEngine.onGift(event);
            case "chat" -> actions = ruleEngine.onChat(event);
            case "follow" -> actions = ruleEngine.onFollow(event);
            case "share" -> actions = ruleEngine.onShare(event);
            case "subscribe" -> actions = ruleEngine.onSubscribe(event);
            default -> actions = List.of();
        }

        if (!actions.isEmpty()) {
            actionQueue.enqueueAll(actions);
        }
    }
}
