package pi6.f1xal.ru;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

 
                                                         
  
                                                                      
                                                                         
                                                                         
                       
 
public final class ProgressStorage {

    private static final String ROOT = "players";
    private static final String QUESTS = "quests";

    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, Set<String>> granted = new HashMap<>();
    private FileConfiguration data;

    public ProgressStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
        load();
    }

    public void load() {
        granted.clear();
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
        }
        data = YamlConfiguration.loadConfiguration(file);

        ConfigurationSection section = data.getConfigurationSection(ROOT);
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            List<String> quests = section.getStringList(key + "." + QUESTS);
            if (quests.isEmpty()) {
                continue;
            }
            granted.computeIfAbsent(uuid, id -> new HashSet<>()).addAll(quests);
        }
    }

    public void save() {
        if (data == null) {
            return;
        }
        data.set(ROOT, null);
        for (Map.Entry<UUID, Set<String>> entry : granted.entrySet()) {
            List<String> quests = new ArrayList<>(new TreeSet<>(entry.getValue()));
            data.set(ROOT + "." + entry.getKey() + "." + QUESTS, quests);
        }
        try {
            plugin.getDataFolder().mkdirs();
            data.save(file);
        } catch (IOException exception) {
            plugin.getLogger().warning("Не удалось сохранить " + file.getName() + ": " + exception.getMessage());
        }
    }

    public boolean isGranted(UUID uuid, String quest) {
        Set<String> quests = granted.get(uuid);
        return quests != null && quests.contains(quest);
    }

                                                                           
    public void markGranted(UUID uuid, String quest, boolean autosave) {
        granted.computeIfAbsent(uuid, id -> new HashSet<>()).add(quest);
        if (autosave) {
            save();
        }
    }

    public int count(UUID uuid) {
        Set<String> quests = granted.get(uuid);
        return quests == null ? 0 : quests.size();
    }

                                               
    public List<String> quests(UUID uuid) {
        Set<String> quests = granted.get(uuid);
        if (quests == null || quests.isEmpty()) {
            return List.of();
        }
        return new ArrayList<>(new TreeSet<>(quests));
    }

                                                                           
    public int reset(UUID uuid) {
        Set<String> quests = granted.remove(uuid);
        save();
        return quests == null ? 0 : quests.size();
    }
}
