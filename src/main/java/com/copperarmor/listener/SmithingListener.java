package com.copperarmor.listener;

import com.copperarmor.CopperArmorMagnetPlugin;
import com.copperarmor.util.ArmorUtil;
import com.copperarmor.util.NBTUtil;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SmithingInventory;

public class SmithingListener implements Listener {
    private final CopperArmorMagnetPlugin plugin;

    public SmithingListener(CopperArmorMagnetPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPrepareSmithing(PrepareSmithingEvent event) {
        if (!plugin.getConfigManager().getConfig().getBoolean("crafting.enabled", true)) {
            return;
        }

        SmithingInventory inv = event.getInventory();

        ItemStack template = inv.getItem(0); // Шаблон
        ItemStack base = inv.getItem(1);     // Броня
        ItemStack addition = inv.getItem(2); // Слиток

        if (base == null || addition == null || template == null) {
            return;
        }

        // --- НОВАЯ ПРОВЕРКА ШАБЛОНА ---
        // Если шаблон НЕ Незеритовый — выходим (ничего не крафтится)
        if (template.getType() != Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE) {
            return;
        }
        // -------------------------------

        // Проверка: Броня медная + Материал (у тебя в коде NETHERITE_INGOT)
        if (ArmorUtil.isCopperArmor(base) && addition.getType() == Material.NETHERITE_INGOT) {

            if (NBTUtil.isUpgraded(base)) {
                event.setResult(null);
                return;
            }

            ItemStack result = base.clone();
            result.setAmount(1);

            String prefix = plugin.getConfigManager().getConfig().getString("appearance.name-prefix", "§6⚡ ");
            boolean addLore = plugin.getConfigManager().getConfig().getBoolean("appearance.add-lore", true);
            boolean addGlow = plugin.getConfigManager().getConfig().getBoolean("appearance.add-glow", true);

            NBTUtil.markAsUpgraded(result);
            NBTUtil.addVisualEffects(result, prefix, addLore, addGlow);

            event.setResult(result);
        }
    }
}
