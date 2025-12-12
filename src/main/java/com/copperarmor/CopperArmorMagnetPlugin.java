package com.copperarmor;

import com.copperarmor.listener.SmithingListener;
import com.copperarmor.listener.EquipListener;
import com.copperarmor.manager.ConfigManager;
import com.copperarmor.manager.MagnetManager;
import com.copperarmor.command.CopperArmorCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class CopperArmorMagnetPlugin extends JavaPlugin {
    private static CopperArmorMagnetPlugin instance;
    private ConfigManager configManager;
    private MagnetManager magnetManager;

    @Override
    public void onEnable() {
        instance = this;
        getLogger().info("Включение CopperArmorMagnet...");

        configManager = new ConfigManager(this);
        configManager.loadConfig();

        magnetManager = new MagnetManager(this);

        registerListeners();
        registerCommands();

        magnetManager.startMagnetTask();

        getLogger().info("CopperArmorMagnet успешно включен!");
    }

    @Override
    public void onDisable() {
        if (magnetManager != null) {
            magnetManager.stopMagnetTask();
        }
        getLogger().info("CopperArmorMagnet отключен!");
    }

    private void registerListeners() {
        // Удалите CraftListener
        // getServer().getPluginManager().registerEvents(new CraftListener(this), this);

        // Добавьте SmithingListener
        getServer().getPluginManager().registerEvents(new com.copperarmor.listener.SmithingListener(this), this);

        getServer().getPluginManager().registerEvents(new EquipListener(this), this);
    }

    private void registerCommands() {
        getCommand("copperarmor").setExecutor(new CopperArmorCommand(this));
    }

    public static CopperArmorMagnetPlugin getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MagnetManager getMagnetManager() {
        return magnetManager;
    }
}
