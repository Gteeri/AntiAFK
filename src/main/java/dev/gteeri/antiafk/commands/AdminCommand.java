package dev.gteeri.antiafk.commands;

import dev.gteeri.antiafk.AntiAFK;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class AdminCommand implements CommandExecutor, TabCompleter {

    private final AntiAFK plugin;

    public AdminCommand(AntiAFK plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("antiafk.admin")) {
            sender.sendMessage(format("no-permission"));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§eUsage: /antiafk <reload|list>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reload();
                sender.sendMessage(format("reload-success"));
            }
            case "list" -> {
                var afk = plugin.getTracker().getAfkPlayers();
                if (afk.isEmpty()) {
                    sender.sendMessage(format("afk-list-empty"));
                } else {
                    String list = afk.stream()
                            .map(uuid -> {
                                var p = Bukkit.getPlayer(uuid);
                                return p != null ? p.getName() : uuid.toString();
                            })
                            .collect(Collectors.joining(", "));
                    sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                            plugin.getMessages().get("afk-list").replace("{list}", list)));
                }
            }
            default -> sender.sendMessage("§cUnknown subcommand.");
        }
        return true;
    }

    private String format(String key) {
        return ChatColor.translateAlternateColorCodes('&',
                plugin.getMessages().get("prefix") + plugin.getMessages().get(key));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            result.addAll(List.of("reload", "list"));
        }
        return result.stream().filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase())).toList();
    }
}
