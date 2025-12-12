package com.copperarmor.util;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import com.copperarmor.CopperArmorMagnetPlugin;
import java.util.List;
import java.util.ArrayList;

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
            // ЛОГИКА ПЕРЕВОДА НАЗВАНИЯ
            String displayName;

            // Определяем тип брони (шлем, нагрудник и т.д.) через ваш ArmorUtil
            ArmorUtil.ArmorType type = ArmorUtil.ArmorType.fromMaterial(item.getType());

            if (type != null) {
                // Если тип найден, берем перевод из messages.yml (например, armor-type.helmet -> "шлем")
                // И делаем первую букву заглавной, если нужно, или берем как есть
                String translatedName = CopperArmorMagnetPlugin.getInstance().getConfigManager()
                        .getMessage("armor-type." + type.getName());

                // Если в конфиге пусто или вернулся ключ, используем стандартное название
                if (translatedName.startsWith("armor-type.")) {
                    displayName = item.getType().toString();
                } else {
                    // Можно добавить "Медный " перед названием, если в конфиге просто "шлем"
                    // Но лучше настроить messages.yml так: helmet: "Медный шлем"
                    displayName = translatedName;
                }
            } else {
                displayName = meta.hasDisplayName() ? meta.getDisplayName() : item.getType().toString();
            }

            // Устанавливаем префикс + переведенное название
            meta.setDisplayName(prefix + displayName);

            if (addLore) {
                List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();

                // Текст лора из конфига
                String loreText = CopperArmorMagnetPlugin.getInstance().getConfigManager().getConfig()
                        .getString("appearance.lore-text", "§7Улучшено железным слитком");

                lore.add(loreText);
                meta.setLore(lore);
            }

            if (addGlow) {
                // Безопасное добавление свечения для 1.21
                Enchantment glowEnchant = Enchantment.getByKey(NamespacedKey.minecraft("unbreaking"));

                if (glowEnchant != null) {
                    meta.addEnchant(glowEnchant, 1, true);
                }

                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }

            item.setItemMeta(meta);
        }
        return item;
    }
}