package dev.gteeri.antiafk;

import dev.gteeri.antiafk.commands.AfkCommand;
import dev.gteeri.antiafk.commands.AdminCommand;
import dev.gteeri.antiafk.lang.Messages;
import dev.gteeri.antiafk.listeners.ActivityListener;
import dev.gteeri.antiafk.tracker.AfkTracker;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class AntiAFK extends JavaPlugin {

    private static AntiAFK instance;
    private AfkTracker tracker;
    private Messages messages;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        saveResource("lang/en.yml", false);
        saveResource("lang/ru.yml", false);

        messages = new Messages();
        loadMessages();

        tracker = new AfkTracker(this);
        tracker.start();

        getServer().getPluginManager().registerEvents(new ActivityListener(this), this);

        AfkCommand afkCmd = new AfkCommand(this);
        getCommand("afk").setExecutor(afkCmd);
        getCommand("afk").setTabCompleter(afkCmd);

        AdminCommand adminCmd = new AdminCommand(this);
        getCommand("antiafk").setExecutor(adminCmd);
        getCommand("antiafk").setTabCompleter(adminCmd);

        getLogger().info("AntiAFK enabled.");
    }

    @Override
    public void onDisable() {
        if (tracker != null) tracker.stop();
    }

    public void reload() {
        reloadConfig();
        loadMessages();
        tracker.stop();
        tracker.start();
    }

    private void loadMessages() {
        String lang = getConfig().getString("language", "en");
        File file = new File(getDataFolder(), "lang/" + lang + ".yml");
        if (!file.exists()) file = new File(getDataFolder(), "lang/en.yml");
        messages.load(file);
    }

    public static AntiAFK getInstance() { return instance; }
    public AfkTracker getTracker() { return tracker; }
    public Messages getMessages() { return messages; }
}
