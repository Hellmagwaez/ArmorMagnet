package com.copperarmor.listener;

import com.copperarmor.CopperArmorMagnetPlugin;
import com.copperarmor.util.ArmorUtil;
import com.copperarmor.util.NBTUtil;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

public class CraftListener implements Listener {
    private final CopperArmorMagnetPlugin plugin;

    public CraftListener(CopperArmorMagnetPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPrepareItemCraft(PrepareItemCraftEvent event) {
        if (!plugin.getConfigManager().getConfig().getBoolean("crafting.enabled", true)) {
            return;
        }

        CraftingInventory inventory = event.getInventory();
        ItemStack result = event.getRecipe() != null ? event.getRecipe().getResult() : null;

        if (result == null) {
            return;
        }

        if (!ArmorUtil.isCopperArmor(result)) {
            return;
        }

        if (hasIronIngot(inventory) && hasCopperArmor(inventory, result.getType())) {
            ItemStack upgradedArmor = result.clone();
            upgradedArmor.setAmount(1);

            String prefix = plugin.getConfigManager().getConfig().getString("appearance.name-prefix", "§6⚡ ");
            boolean addLore = plugin.getConfigManager().getConfig().getBoolean("appearance.add-lore", true);
            boolean addGlow = plugin.getConfigManager().getConfig().getBoolean("appearance.add-glow", true);

            NBTUtil.markAsUpgraded(upgradedArmor);
            NBTUtil.addVisualEffects(upgradedArmor, prefix, addLore, addGlow);

            inventory.setResult(upgradedArmor);
        }
    }

    private boolean hasIronIngot(CraftingInventory inventory) {
        for (ItemStack item : inventory.getMatrix()) {
            if (item != null && item.getType() == Material.IRON_INGOT && item.getAmount() >= 1) {
                return true;
            }
        }
        return false;
    }

    private boolean hasCopperArmor(CraftingInventory inventory, Material armorType) {
        for (ItemStack item : inventory.getMatrix()) {
            if (item != null && item.getType() == armorType && item.getAmount() >= 1) {
                return true;
            }
        }
        return false;
    }
}
