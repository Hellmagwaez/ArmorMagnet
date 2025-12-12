package com.copperarmor.util;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import com.copperarmor.CopperArmorMagnetPlugin;

public class NBTUtil {
    private static final NamespacedKey UPGRADED_KEY = new NamespacedKey(CopperArmorMagnetPlugin.getInstance(), "copper_upgraded");

    public static void markAsUpgraded(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(UPGRADED_KEY, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
    }

    public static boolean isUpgraded(ItemStack item) {
        if (item == null || item.getItemMeta() == null) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(UPGRADED_KEY, PersistentDataType.BYTE);
    }

    public static ItemStack addVisualEffects(ItemStack item, String prefix, boolean addLore, boolean addGlow) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String originalName = meta.hasDisplayName() ? meta.getDisplayName() : item.getType().toString();
            meta.setDisplayName(prefix + originalName);

            if (addLore) {
                java.util.List<String> lore = meta.hasLore() ? new java.util.ArrayList<>(meta.getLore()) : new java.util.ArrayList<>();
                lore.add("§7Улучшено железным слитком");
                meta.setLore(lore);
            }

            if (addGlow) {
                meta.addEnchant(org.bukkit.enchantments.Enchantment.BINDING_CURSE, 1, true);
            }

            item.setItemMeta(meta);
        }
        return item;
    }
}
