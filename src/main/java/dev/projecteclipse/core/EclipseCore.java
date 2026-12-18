package dev.projecteclipse.core;

import dev.projecteclipse.core.data.ProfileStore;
import dev.projecteclipse.core.quest.QuestCatalogue;
import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class EclipseCore extends JavaPlugin {
    private ProfileStore profileStore;
    private QuestCatalogue questCatalogue;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("quests.yml", false);

        this.profileStore = new ProfileStore(this);
        this.questCatalogue = new QuestCatalogue(this);

        getServer().getPluginManager().registerEvents(
                new PlayerLifecycleListener(profileStore), this);

        PluginCommand command = getCommand("eclipse");
        if (command == null) {
            getLogger().severe("Command 'eclipse' is missing from plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        EclipseCommand executor = new EclipseCommand(this, profileStore, questCatalogue);
        command.setExecutor(executor);
        command.setTabCompleter(executor);

        getLogger().info("EclipseCore enabled. Project ECLIPSE foundation is online.");
    }

    @Override
    public void onDisable() {
        if (profileStore != null) {
            profileStore.saveAll();
        }
        getLogger().info("EclipseCore disabled.");
    }

    public String prefix() {
        return color(getConfig().getString("messages.prefix", "&8[&5ECLIPSE&8] &r"));
    }

    public static String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input == null ? "" : input);
    }
}
