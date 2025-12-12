package com.copperarmor.command;

import com.copperarmor.CopperArmorMagnetPlugin;
import com.copperarmor.manager.ConfigManager;
import com.copperarmor.util.ArmorUtil;
import com.copperarmor.util.NBTUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CopperArmorCommand implements CommandExecutor {
    private final CopperArmorMagnetPlugin plugin;
    private final ConfigManager configManager;

    public CopperArmorCommand(CopperArmorMagnetPlugin plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(configManager.getConfig().getString("permissions.use-command", "copperarmor.command"))) {
            sender.sendMessage(getMessage("command.no-permission"));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "give":
                return handleGiveCommand(sender, args);
            case "reload":
                return handleReloadCommand(sender);
            case "status":
                return handleStatusCommand(sender, args);
            case "toggle":
                return handleToggleCommand(sender);
            case "help":
                sendHelp(sender);
                return true;
            default:
                sender.sendMessage(getMessage("command.invalid-command"));
                return true;
        }
    }

    private boolean handleGiveCommand(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(getMessage("give.types"));
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(getMessage("error.player-not-found"));
            return true;
        }

        String armorTypeStr = args[2].toLowerCase();
        ArmorUtil.ArmorType armorType = ArmorUtil.ArmorType.fromString(armorTypeStr);

        if (armorType == null) {
            sender.sendMessage(getMessage("give.invalid-type"));
            return true;
        }

        ItemStack armor = new ItemStack(armorType.getMaterial());
        String prefix = configManager.getConfig().getString("appearance.name-prefix", "§6⚡ ");
        boolean addLore = configManager.getConfig().getBoolean("appearance.add-lore", true);
        boolean addGlow = configManager.getConfig().getBoolean("appearance.add-glow", true);

        NBTUtil.markAsUpgraded(armor);
        // Текст лора подтянется автоматически из конфига внутри NBTUtil
        NBTUtil.addVisualEffects(armor, prefix, addLore, addGlow);

        target.getInventory().addItem(armor);
        sender.sendMessage(getMessage("give.success")
                .replace("%player%", target.getName())
                .replace("%type%", armorType.getName()));

        return true;
    }

    private boolean handleReloadCommand(CommandSender sender) {
        try {
            configManager.reloadConfig();
            sender.sendMessage(getMessage("reload.success"));
        } catch (Exception e) {
            sender.sendMessage(getMessage("reload.error"));
            plugin.getLogger().warning("Ошибка при перезагрузке конфига: " + e.getMessage());
        }
        return true;
    }

    private boolean handleStatusCommand(CommandSender sender, String[] args) {
        Player target;
        if (args.length > 1) {
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage(getMessage("error.player-not-found"));
                return true;
            }
        } else {
            if (!(sender instanceof Player)) {
                sender.sendMessage(getMessage("command.player-only"));
                return true;
            }
            target = (Player) sender;
        }

        sender.sendMessage(getMessage("status.header").replace("%player%", target.getName()));
        sender.sendMessage(getMessage("status.helmet")
                .replace("%status%", ArmorUtil.hasUpgradedHelmet(target) ?
                        getMessage("status.upgraded") : getMessage("status.not-upgraded")));
        sender.sendMessage(getMessage("status.chestplate")
                .replace("%status%", ArmorUtil.hasUpgradedChestplate(target) ?
                        getMessage("status.upgraded") : getMessage("status.not-upgraded")));
        sender.sendMessage(getMessage("status.leggings")
                .replace("%status%", ArmorUtil.hasUpgradedLeggings(target) ?
                        getMessage("status.upgraded") : getMessage("status.not-upgraded")));
        sender.sendMessage(getMessage("status.boots")
                .replace("%status%", ArmorUtil.hasUpgradedBoots(target) ?
                        getMessage("status.upgraded") : getMessage("status.not-upgraded")));
        sender.sendMessage(getMessage("status.full-set")
                .replace("%status%", ArmorUtil.hasFullUpgradedSet(target) ?
                        getMessage("status.upgraded") : getMessage("status.not-upgraded")));
        sender.sendMessage(getMessage("status.magnet-active")
                .replace("%status%", plugin.getMagnetManager().isMagnetActive(target) ?
                        getMessage("status.upgraded") : getMessage("status.not-upgraded")));
        // Тут можно использовать просто "Активен/Не активен", но используем ключи из конфига
        sender.sendMessage(getMessage("status.footer"));

        return true;
    }

    private boolean handleToggleCommand(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(getMessage("command.player-only"));
            return true;
        }

        Player player = (Player) sender;
        plugin.getMagnetManager().toggleMagnetForPlayer(player);

        // Получаем статус напрямую из менеджера после переключения
        if (plugin.getMagnetManager().isMagnetActive(player)) {
            player.sendMessage(getMessage("magnet.toggled-on"));
        } else {
            player.sendMessage(getMessage("magnet.toggled-off"));
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(getMessage("help.header"));
        sender.sendMessage(getMessage("help.give"));
        sender.sendMessage(getMessage("help.reload"));
        sender.sendMessage(getMessage("help.status"));
        sender.sendMessage(getMessage("help.toggle"));
        sender.sendMessage(getMessage("help.help"));
        sender.sendMessage(getMessage("help.footer"));
    }

    private String getMessage(String path) {
        return configManager.getMessage(path);
    }
}