package dev.gteeri.antiafk.tracker;

import dev.gteeri.antiafk.AntiAFK;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class AfkTracker {

    private final AntiAFK plugin;
    private final Map<UUID, Long> lastActivity = new HashMap<>();
    private final Set<UUID> afkPlayers = new HashSet<>();
    private final Set<UUID> warned = new HashSet<>();
    private BukkitTask task;

    public AfkTracker(AntiAFK plugin) {
        this.plugin = plugin;
    }

    public void start() {
        long afkAfter = plugin.getConfig().getLong("afk-after-seconds", 300) * 1000L;
        long warnBefore = plugin.getConfig().getLong("warn-before-kick-seconds", 60) * 1000L;
        long kickAfter = plugin.getConfig().getLong("kick-after-seconds", 600) * 1000L;

        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();

            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.hasPermission("antiafk.bypass")) continue;

                UUID uuid = player.getUniqueId();
                long last = lastActivity.getOrDefault(uuid, now);
                long idle = now - last;

                if (idle >= afkAfter && !afkPlayers.contains(uuid)) {
                    setAfk(player, true);
                }

                if (idle >= kickAfter - warnBefore && !warned.contains(uuid) && idle < kickAfter) {
                    long secondsLeft = (kickAfter - idle) / 1000;
                    String msg = plugin.getMessages().get("prefix") +
                            plugin.getMessages().get("warn-kick").replace("{seconds}", String.valueOf(secondsLeft));
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', msg));
                    warned.add(uuid);
                }

                if (idle >= kickAfter) {
                    String kickMsg = plugin.getConfig().getString("kick-message", "&cKicked for AFK");
                    player.kick(net.kyori.adventure.text.Component.text(
                            ChatColor.translateAlternateColorCodes('&', kickMsg)));
                    cleanup(uuid);
                }
            }
        }, 20L, 20L);
    }

    public void stop() {
        if (task != null) task.cancel();
    }

    public void recordActivity(UUID uuid) {
        lastActivity.put(uuid, System.currentTimeMillis());
        warned.remove(uuid);

        Player player = Bukkit.getPlayer(uuid);
        if (player != null && afkPlayers.contains(uuid)) {
            setAfk(player, false);
        }
    }

    public void setAfk(Player player, boolean afk) {
        UUID uuid = player.getUniqueId();
        if (afk) {
            afkPlayers.add(uuid);
            String msg = plugin.getMessages().get("prefix") + plugin.getMessages().get("now-afk");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', msg));

            if (plugin.getConfig().getBoolean("broadcast-afk", true)) {
                String broadcast = plugin.getMessages().get("broadcast-afk").replace("{player}", player.getName());
                Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', broadcast));
            }
        } else {
            afkPlayers.remove(uuid);
            String msg = plugin.getMessages().get("prefix") + plugin.getMessages().get("no-longer-afk");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', msg));

            if (plugin.getConfig().getBoolean("broadcast-return", true)) {
                String broadcast = plugin.getMessages().get("broadcast-return").replace("{player}", player.getName());
                Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', broadcast));
            }
        }
    }

    public boolean isAfk(UUID uuid) {
        return afkPlayers.contains(uuid);
    }

    public Set<UUID> getAfkPlayers() {
        return new HashSet<>(afkPlayers);
    }

    public long getIdleTime(UUID uuid) {
        Long last = lastActivity.get(uuid);
        return last == null ? 0 : (System.currentTimeMillis() - last) / 1000;
    }

    public void cleanup(UUID uuid) {
        lastActivity.remove(uuid);
        afkPlayers.remove(uuid);
        warned.remove(uuid);
    }
}
