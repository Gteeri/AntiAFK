package dev.gteeri.antiafk.lang;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Messages {

    private final Map<String, String> messages = new HashMap<>();

    public void load(File file) {
        messages.clear();
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String key : config.getKeys(false)) {
            messages.put(key, config.getString(key, ""));
        }
    }

    public String get(String key) {
        return messages.getOrDefault(key, key);
    }
}
