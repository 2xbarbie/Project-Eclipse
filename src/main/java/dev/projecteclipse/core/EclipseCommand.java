package dev.projecteclipse.core;

import dev.projecteclipse.core.data.PlayerProfile;
import dev.projecteclipse.core.data.ProfileStore;
import dev.projecteclipse.core.quest.QuestCatalogue;
import dev.projecteclipse.core.quest.QuestDefinition;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class EclipseCommand implements CommandExecutor, TabCompleter {
    private final EclipseCore plugin;
    private final ProfileStore profiles;
    private final QuestCatalogue quests;

    public EclipseCommand(EclipseCore plugin, ProfileStore profiles, QuestCatalogue quests) {
        this.plugin = plugin;
        this.profiles = profiles;
        this.quests = quests;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(plugin.prefix() + "Welcome to Project ECLIPSE.");
            sender.sendMessage("§7/eclipse stats §8- §fView your RPG profile");
            sender.sendMessage("§7/eclipse quest list §8- §fBrowse quest catalogue");
            if (sender.hasPermission("eclipse.admin")) {
                sender.sendMessage("§7/eclipse xp give <player> <amount> §8- §fGrant XP");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("stats")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("This command must be used by a player.");
                return true;
            }
            PlayerProfile profile = profiles.get(player.getUniqueId());
            int base = plugin.getConfig().getInt("progression.base-xp", 100);
            int step = plugin.getConfig().getInt("progression.xp-per-level", 50);
            player.sendMessage(plugin.prefix() + "§dLevel: §f" + profile.getLevel()
                    + " §8| §dXP: §f" + profile.getExperience()
                    + "§7/§f" + profile.xpToNextLevel(base, step));
            return true;
        }

        if (args[0].equalsIgnoreCase("quest")) {
            if (args.length < 2 || !args[1].equalsIgnoreCase("list")) {
                sender.sendMessage(plugin.prefix() + "Usage: /eclipse quest list");
                return true;
            }
            sender.sendMessage(plugin.prefix() + "§dQuest catalogue:");
            for (QuestDefinition quest : quests.all()) {
                sender.sendMessage("§5• §f" + quest.name() + " §8(" + quest.category()
                        + ", level " + quest.requiredLevel() + ")");
                sender.sendMessage("  §7" + quest.description());
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("xp") && args.length == 4
                && args[1].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("eclipse.admin")) {
                sender.sendMessage("§cYou don't have permission.");
                return true;
            }
            Player target = Bukkit.getPlayerExact(args[2]);
            if (target == null) {
                sender.sendMessage("§cThat player is not online.");
                return true;
            }
            try {
                long amount = Long.parseLong(args[3]);
                if (amount < 1 || amount > 1_000_000) {
                    sender.sendMessage("§cAmount must be between 1 and 1,000,000.");
                    return true;
                }
                PlayerProfile profile = profiles.get(target.getUniqueId());
                int base = plugin.getConfig().getInt("progression.base-xp", 100);
                int step = plugin.getConfig().getInt("progression.xp-per-level", 50);
                int oldLevel = profile.getLevel();
                profile.addExperience(amount, base, step);
                profiles.save(target.getUniqueId());
                target.sendMessage(plugin.prefix() + "§aYou received " + amount + " XP.");
                sender.sendMessage(plugin.prefix() + "Granted " + amount + " XP to " + target.getName()
                        + ". Level: " + oldLevel + " → " + profile.getLevel());
            } catch (NumberFormatException exception) {
                sender.sendMessage("§cAmount must be a whole number.");
            }
            return true;
        }

        sender.sendMessage(plugin.prefix() + "Unknown command. Use /eclipse.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();
        if (args.length == 1) {
            suggestions.add("stats");
            suggestions.add("quest");
            if (sender.hasPermission("eclipse.admin")) suggestions.add("xp");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("quest")) {
            suggestions.add("list");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("xp")
                && sender.hasPermission("eclipse.admin")) {
            suggestions.add("give");
        } else if (args.length == 3 && args[0].equalsIgnoreCase("xp")
                && args[1].equalsIgnoreCase("give") && sender.hasPermission("eclipse.admin")) {
            Bukkit.getOnlinePlayers().forEach(player -> suggestions.add(player.getName()));
        }
        String current = args[args.length - 1].toLowerCase();
        return suggestions.stream().filter(s -> s.toLowerCase().startsWith(current)).toList();
    }
}
