package dev.projecteclipse.core.quest;

import dev.projecteclipse.core.EclipseCore;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class QuestCatalogue {
    private final List<QuestDefinition> quests = new ArrayList<>();

    public QuestCatalogue(EclipseCore plugin) {
        File file = new File(plugin.getDataFolder(), "quests.yml");
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("quests");
        if (section == null) return;

        for (String id : section.getKeys(false)) {
            ConfigurationSection quest = section.getConfigurationSection(id);
            if (quest == null) continue;

            quests.add(new QuestDefinition(
                    id,
                    quest.getString("name", id),
                    quest.getString("description", ""),
                    quest.getInt("level", 1),
                    quest.getString("category", "side")
            ));
        }
    }

    public List<QuestDefinition> all() {
        return Collections.unmodifiableList(quests);
    }
}
