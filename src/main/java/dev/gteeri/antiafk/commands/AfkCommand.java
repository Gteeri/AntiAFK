package dev.gteeri.antiafk.commands;

import dev.gteeri.antiafk.AntiAFK;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class AfkCommand implements CommandExecutor, TabCompleter {

    private final AntiAFK plugin;

    public AfkCommand(AntiAFK plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0) {
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage("§cPlayer not found.");
                return true;
            }
            sendStatus(sender, target);
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cConsole must specify a player.");
            return true;
        }

        plugin.getTracker().setAfk(player, !plugin.getTracker().isAfk(player.getUniqueId()));
        return true;
    }

    private void sendStatus(CommandSender sender, Player target) {
        if (plugin.getTracker().isAfk(target.getUniqueId())) {
            long idle = plugin.getTracker().getIdleTime(target.getUniqueId());
            String msg = plugin.getMessages().get("status-afk")
                    .replace("{player}", target.getName())
                    .replace("{time}", formatTime(idle));
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', msg));
        } else {
            String msg = plugin.getMessages().get("status-active").replace("{player}", target.getName());
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', msg));
        }
    }

    private String formatTime(long seconds) {
        long m = seconds / 60;
        long s = seconds % 60;
        return m > 0 ? m + "m " + s + "s" : s + "s";
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            Bukkit.getOnlinePlayers().forEach(p -> result.add(p.getName()));
        }
        return result.stream().filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase())).toList();
    }
}
