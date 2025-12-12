package com.copperarmor.manager;

import com.copperarmor.CopperArmorMagnetPlugin;
import com.copperarmor.util.ArmorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MagnetManager {
    private final CopperArmorMagnetPlugin plugin;
    private final Map<String, Boolean> playerMagnetStatus = new HashMap<>();
    private final Set<String> activeFullSets = new HashSet<>();
    private final Set<String> activeIndividualItems = new HashSet<>();
    private int magnetTaskId = -1;

    public MagnetManager(CopperArmorMagnetPlugin plugin) {
        this.plugin = plugin;
    }

    public void startMagnetTask() {
        magnetTaskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, this::tickMagnet, 0L, 2L);
    }

    public void stopMagnetTask() {
        if (magnetTaskId != -1) {
            Bukkit.getScheduler().cancelTask(magnetTaskId);
            magnetTaskId = -1;
        }
    }

    private void tickMagnet() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            updatePlayerStatus(player);
            activateMagnet(player);
        }
    }

    public void updatePlayerStatus(Player player) {
        String playerName = player.getName();
        boolean hasFullSet = ArmorUtil.hasFullUpgradedSet(player);
        boolean hasAnyArmor = ArmorUtil.hasAnyUpgradedArmor(player);

        if (hasFullSet) {
            activeFullSets.add(playerName);
            activeIndividualItems.remove(playerName);
            playerMagnetStatus.put(playerName, true);
        } else if (hasAnyArmor) {
            activeFullSets.remove(playerName);
            activeIndividualItems.add(playerName);
            playerMagnetStatus.put(playerName, true);
        } else {
            activeFullSets.remove(playerName);
            activeIndividualItems.remove(playerName);
            playerMagnetStatus.put(playerName, false);
        }
    }

    private void activateMagnet(Player player) {
        String playerName = player.getName();
        ConfigManager configManager = plugin.getConfigManager();

        boolean fullSetEnabled = configManager.getConfig().getBoolean("magnet.full-set-enabled", true);
        boolean individualEnabled = configManager.getConfig().getBoolean("magnet.individual-item-enabled", true);

        boolean shouldActivateFullSet = fullSetEnabled && activeFullSets.contains(playerName);
        boolean shouldActivateIndividual = individualEnabled && activeIndividualItems.contains(playerName);

        if (!shouldActivateFullSet && !shouldActivateIndividual) {
            return;
        }

        double radius = configManager.getConfig().getDouble("magnet.radius", 4.0);
        double pullSpeed = configManager.getConfig().getDouble("magnet.pull-speed", 0.3);
        boolean particlesEnabled = configManager.getConfig().getBoolean("magnet.particles-enabled", true);
        boolean soundEnabled = configManager.getConfig().getBoolean("magnet.sound-enabled", true);

        Location playerLoc = player.getLocation();
        int radiusSquared = (int) (radius * radius);

        for (Item item : player.getWorld().getEntitiesByClass(Item.class)) {
            if (item.getLocation().distanceSquared(playerLoc) <= radiusSquared) {
                pullItemToPlayer(item, player, pullSpeed, particlesEnabled, soundEnabled);
            }
        }
    }

    private void pullItemToPlayer(Item item, Player player, double pullSpeed, boolean particlesEnabled, boolean soundEnabled) {
        Vector direction = player.getLocation().toVector().subtract(item.getLocation().toVector()).normalize();
        direction.multiply(pullSpeed);

        item.setVelocity(direction);

        if (particlesEnabled) {
            player.getWorld().spawnParticle(Particle.DUST, item.getLocation(), 3);
        }

        if (soundEnabled && item.getPickupDelay() == 0) {
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        }
    }

    public void removePlayer(Player player) {
        String playerName = player.getName();
        playerMagnetStatus.remove(playerName);
        activeFullSets.remove(playerName);
        activeIndividualItems.remove(playerName);
    }

    public boolean isMagnetActive(Player player) {
        return playerMagnetStatus.getOrDefault(player.getName(), false);
    }

    public boolean hasFullSet(Player player) {
        return activeFullSets.contains(player.getName());
    }

    public boolean hasIndividualItems(Player player) {
        return activeIndividualItems.contains(player.getName());
    }

    public void toggleMagnetForPlayer(Player player) {
        String playerName = player.getName();
        if (playerMagnetStatus.getOrDefault(playerName, false)) {
            playerMagnetStatus.put(playerName, false);
            activeFullSets.remove(playerName);
            activeIndividualItems.remove(playerName);
        } else {
            updatePlayerStatus(player);
        }
    }
}
