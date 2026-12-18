package dev.projecteclipse.core;

import dev.projecteclipse.core.data.ProfileStore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerLifecycleListener implements Listener {
    private final ProfileStore profiles;

    public PlayerLifecycleListener(ProfileStore profiles) {
        this.profiles = profiles;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        profiles.load(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        profiles.save(event.getPlayer().getUniqueId());
    }
}
