package dev.projecteclipse.core.data;

import dev.projecteclipse.core.EclipseCore;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileStore {
    private final EclipseCore plugin;
    private final Map<UUID, PlayerProfile> profiles = new ConcurrentHashMap<>();
    private final File folder;

    public ProfileStore(EclipseCore plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "players");
        if (!folder.exists() && !folder.mkdirs()) {
            plugin.getLogger().severe("Could not create player data directory.");
        }
    }

    public PlayerProfile load(UUID uuid) {
        return profiles.computeIfAbsent(uuid, this::readProfile);
    }

    public PlayerProfile get(UUID uuid) {
        return load(uuid);
    }

    public void save(UUID uuid) {
        PlayerProfile profile = profiles.get(uuid);
        if (profile == null) return;

        File file = new File(folder, uuid + ".yml");
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("level", profile.getLevel());
        yaml.set("experience", profile.getExperience());

        try {
            yaml.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save profile " + uuid + ": " + exception.getMessage());
        }
    }

    public void saveAll() {
        profiles.keySet().forEach(this::save);
    }

    private PlayerProfile readProfile(UUID uuid) {
        File file = new File(folder, uuid + ".yml");
        if (!file.exists()) return new PlayerProfile(1, 0);

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        return new PlayerProfile(
                yaml.getInt("level", 1),
                yaml.getLong("experience", 0)
        );
    }
}
