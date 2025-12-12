package com.copperarmor.manager;

import com.copperarmor.CopperArmorMagnetPlugin;
import com.copperarmor.util.ArmorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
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
    private final Set<String> manuallyDisabled = new HashSet<>();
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

        // Если выключено вручную - не обновляем статус на активный
        if (manuallyDisabled.contains(playerName)) {
            activeFullSets.remove(playerName);
            activeIndividualItems.remove(playerName);
            playerMagnetStatus.put(playerName, false);
            return;
        }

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
        if (!playerMagnetStatus.getOrDefault(player.getName(), false)) {
            return;
        }

        String playerName = player.getName();
        FileConfiguration config = plugin.getConfigManager().getConfig();

        boolean fullSetEnabled = config.getBoolean("magnet.full-set-enabled", true);
        boolean individualEnabled = config.getBoolean("magnet.individual-item-enabled", true);

        boolean shouldActivateFullSet = fullSetEnabled && activeFullSets.contains(playerName);
        boolean shouldActivateIndividual = individualEnabled && activeIndividualItems.contains(playerName);

        if (!shouldActivateFullSet && !shouldActivateIndividual) {
            return;
        }

        double radius = config.getDouble("magnet.radius", 4.0);
        double pullSpeed = config.getDouble("magnet.pull-speed", 0.3);
        boolean particlesEnabled = config.getBoolean("magnet.particles-enabled", true);
        boolean soundEnabled = config.getBoolean("magnet.sound-enabled", true);
        String particleTypeStr = config.getString("magnet.particle-type", "DUST");

        Location playerLoc = player.getLocation();
        double radiusSquared = radius * radius; // Исправлено на double для точности

        for (Item item : player.getWorld().getEntitiesByClass(Item.class)) {
            if (item.getLocation().distanceSquared(playerLoc) <= radiusSquared) {
                pullItemToPlayer(item, player, pullSpeed, particlesEnabled, soundEnabled, particleTypeStr);
            }
        }
    }

    private void pullItemToPlayer(Item item, Player player, double pullSpeed, boolean particlesEnabled, boolean soundEnabled, String particleTypeStr) {
        Vector target = player.getLocation().toVector();
        Vector itemPos = item.getLocation().toVector();
        Vector direction = target.subtract(itemPos);

        // Проверка на деление на ноль
        if (direction.lengthSquared() < 0.00001) {
            return;
        }

        direction.normalize().multiply(pullSpeed);
        item.setVelocity(direction);

        if (particlesEnabled) {
            Particle particle;
            try {
                particle = Particle.valueOf(particleTypeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                particle = Particle.DUST; // Фолбэк, если в конфиге ошибка
            }
            player.getWorld().spawnParticle(particle, item.getLocation(), 3);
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
        manuallyDisabled.remove(playerName);
    }

    public boolean isMagnetActive(Player player) {
        return playerMagnetStatus.getOrDefault(player.getName(), false);
    }

    public void toggleMagnetForPlayer(Player player) {
        String playerName = player.getName();
        if (manuallyDisabled.contains(playerName)) {
            manuallyDisabled.remove(playerName);
            updatePlayerStatus(player); // Перепроверяем броню
        } else {
            manuallyDisabled.add(playerName);
            playerMagnetStatus.put(playerName, false);
        }
    }
}