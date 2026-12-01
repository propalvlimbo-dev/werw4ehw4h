package com.tiktoklive.bridge;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;
import java.util.Map;

public class TikTokBridgePlugin extends JavaPlugin {

    /**
     * Версия схемы config.yml. Поднимай это число каждый раз, когда меняешь
     * структуру/смысл config.yml в коде — тогда у игроков со старым файлом
     * конфиг автоматически обновится до нового при следующем запуске (старый
     * файл не теряется, а переименовывается в .backup-*).
     */
    private static final int CURRENT_CONFIG_VERSION = 2;

    private BridgeServer bridgeServer;
    private Thread bridgeThread;
    private RuleEngine ruleEngine;
    private ActionQueue actionQueue;

    @Override
    public void onEnable() {
        migrateConfigIfOutdated();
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

    /**
     * Bukkit's saveDefaultConfig() только копирует config.yml из jar'а, если
     * файла ещё нет на диске — если игрок уже один раз запускал плагин, его
     * старый config.yml (например, со старыми "type: explode" правилами)
     * навсегда остаётся как есть при обновлении jar'а. Поэтому при смене
     * схемы конфига нужно явно обновить файл: старая версия сохраняется в
     * backup, а на её месте saveDefaultConfig() создаст свежий файл с новыми
     * правилами (drop_tnt и т.д.).
     */
    private void migrateConfigIfOutdated() {
        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            return;
        }
        FileConfiguration existing = YamlConfiguration.loadConfiguration(configFile);
        int version = existing.getInt("configVersion", 1);
        if (version >= CURRENT_CONFIG_VERSION) {
            return;
        }
        File backup = new File(getDataFolder(), "config.yml.backup-v" + version + "-" + System.currentTimeMillis());
        if (configFile.renameTo(backup)) {
            getLogger().warning("TikTokBridge: найден устаревший config.yml (версия " + version
                    + "), заменяю на новый (версия " + CURRENT_CONFIG_VERSION
                    + "). Старые правила сохранены в " + backup.getName());
        } else {
            getLogger().warning("TikTokBridge: не удалось сохранить резервную копию старого config.yml, перезаписываю его.");
            if (!configFile.delete()) {
                getLogger().severe("TikTokBridge: не получилось удалить старый config.yml — новые правила (drop_tnt) могут не применяться!");
            }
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
