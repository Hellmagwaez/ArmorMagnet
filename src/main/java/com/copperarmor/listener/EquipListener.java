package com.copperarmor.listener;

import com.copperarmor.CopperArmorMagnetPlugin;
import com.copperarmor.util.ArmorUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class EquipListener implements Listener {
    private final CopperArmorMagnetPlugin plugin;

    public EquipListener(CopperArmorMagnetPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getMagnetManager().updatePlayerStatus(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getMagnetManager().removePlayer(player);
    }
}
