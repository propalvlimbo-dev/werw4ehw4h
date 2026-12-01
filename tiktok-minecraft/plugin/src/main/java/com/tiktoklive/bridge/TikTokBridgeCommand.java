package com.tiktoklive.bridge;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.HashMap;
import java.util.Map;

/**
 * /tiktokbridge reload           — перечитать config.yml
 * /tiktokbridge status           — показать текущий порт моста
 * /tiktokbridge test chat тнт    — вручную прогнать событие без реального эфира
 * /tiktokbridge test like 100
 * /tiktokbridge test gift rose
 */
public class TikTokBridgeCommand implements CommandExecutor {

    private final TikTokBridgePlugin plugin;

    public TikTokBridgeCommand(TikTokBridgePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§eИспользование: /tiktokbridge <reload|status|test>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reloadPlugin();
                sender.sendMessage("§aTikTokBridge: конфиг перезагружен.");
            }
            case "status" -> {
                int port = plugin.getConfig().getInt("bridge.port", 7700);
                sender.sendMessage("§bTikTokBridge: порт моста §f" + port);
                sender.sendMessage("§7Проверить без реального эфира: /tiktokbridge test chat тнт");
            }
            case "test" -> handleTest(sender, args);
            default -> sender.sendMessage("§cНеизвестная подкоманда. Используй: reload | status | test");
        }
        return true;
    }

    private void handleTest(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cПримеры:");
            sender.sendMessage("§7/tiktokbridge test chat тнт");
            sender.sendMessage("§7/tiktokbridge test like 100");
            sender.sendMessage("§7/tiktokbridge test gift rose");
            return;
        }

        Map<String, Object> event = new HashMap<>();
        switch (args[1].toLowerCase()) {
            case "chat" -> {
                event.put("type", "chat");
                event.put("text", args.length > 2 ? args[2] : "тнт");
                event.put("player", sender.getName());
            }
            case "like" -> {
                double count = args.length > 2 ? parseDoubleOrDefault(args[2], 100) : 100;
                event.put("type", "like");
                event.put("count", count);
                event.put("total", count);
                event.put("player", sender.getName());
            }
            case "gift" -> {
                event.put("type", "gift");
                event.put("name", args.length > 2 ? args[2] : "rose");
                event.put("repeatCount", 1.0);
                event.put("repeatEnd", true);
                event.put("giftType", 1.0);
                event.put("diamondCount", 10.0);
                event.put("player", sender.getName());
            }
            default -> {
                sender.sendMessage("§cНеизвестный тип теста. Используй: chat | like | gift");
                return;
            }
        }

        plugin.simulateEvent(event);
        sender.sendMessage("§aТестовое событие отправлено в движок правил.");
    }

    private double parseDoubleOrDefault(String s, double def) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException ex) {
            return def;
        }
    }
}
