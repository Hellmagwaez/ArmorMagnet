package com.copperarmor.util;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Player;

public class ArmorUtil {
    public enum ArmorType {
        HELMET("helmet", getMaterialSafely("COPPER_HELMET")),
        CHESTPLATE("chestplate", getMaterialSafely("COPPER_CHESTPLATE")),
        LEGGINGS("leggings", getMaterialSafely("COPPER_LEGGINGS")),
        BOOTS("boots", getMaterialSafely("COPPER_BOOTS"));

        private final String name;
        private final Material material;

        ArmorType(String name, Material material) {
            this.name = name;
            this.material = material;
        }

        public String getName() {
            return name;
        }

        public Material getMaterial() {
            return material;
        }

        public static ArmorType fromString(String str) {
            for (ArmorType type : ArmorType.values()) {
                if (type.name.equalsIgnoreCase(str)) {
                    return type;
                }
            }
            return null;
        }

        public static ArmorType fromMaterial(Material material) {
            for (ArmorType type : ArmorType.values()) {
                if (type.material == material) {
                    return type;
                }
            }
            return null;
        }
    }

    private static Material getMaterialSafely(String name) {
        try {
            return Material.valueOf(name);
        } catch (IllegalArgumentException e) {
            return Material.AIR;
        }
    }

    public static boolean isCopperArmor(ItemStack item) {
        if (item == null) return false;
        Material material = item.getType();
        Material helmet = getMaterialSafely("COPPER_HELMET");
        Material chestplate = getMaterialSafely("COPPER_CHESTPLATE");
        Material leggings = getMaterialSafely("COPPER_LEGGINGS");
        Material boots = getMaterialSafely("COPPER_BOOTS");
        return material == helmet ||
                material == chestplate ||
                material == leggings ||
                material == boots;
    }

    public static boolean isHelmet(ItemStack item) {
        return item != null && item.getType() == getMaterialSafely("COPPER_HELMET");
    }

    public static boolean isChestplate(ItemStack item) {
        return item != null && item.getType() == getMaterialSafely("COPPER_CHESTPLATE");
    }

    public static boolean isLeggings(ItemStack item) {
        return item != null && item.getType() == getMaterialSafely("COPPER_LEGGINGS");
    }

    public static boolean isBoots(ItemStack item) {
        return item != null && item.getType() == getMaterialSafely("COPPER_BOOTS");
    }

    public static boolean hasUpgradedHelmet(Player player) {
        ItemStack helmet = player.getEquipment().getHelmet();
        return helmet != null && isHelmet(helmet) && NBTUtil.isUpgraded(helmet);
    }

    public static boolean hasUpgradedChestplate(Player player) {
        ItemStack chestplate = player.getEquipment().getChestplate();
        return chestplate != null && isChestplate(chestplate) && NBTUtil.isUpgraded(chestplate);
    }

    public static boolean hasUpgradedLeggings(Player player) {
        ItemStack leggings = player.getEquipment().getLeggings();
        return leggings != null && isLeggings(leggings) && NBTUtil.isUpgraded(leggings);
    }

    public static boolean hasUpgradedBoots(Player player) {
        ItemStack boots = player.getEquipment().getBoots();
        return boots != null && isBoots(boots) && NBTUtil.isUpgraded(boots);
    }

    public static boolean hasFullUpgradedSet(Player player) {
        return hasUpgradedHelmet(player) &&
                hasUpgradedChestplate(player) &&
                hasUpgradedLeggings(player) &&
                hasUpgradedBoots(player);
    }

    public static boolean hasAnyUpgradedArmor(Player player) {
        return hasUpgradedHelmet(player) ||
                hasUpgradedChestplate(player) ||
                hasUpgradedLeggings(player) ||
                hasUpgradedBoots(player);
    }

    public static int countUpgradedPieces(Player player) {
        int count = 0;
        if (hasUpgradedHelmet(player)) count++;
        if (hasUpgradedChestplate(player)) count++;
        if (hasUpgradedLeggings(player)) count++;
        if (hasUpgradedBoots(player)) count++;
        return count;
    }
}
