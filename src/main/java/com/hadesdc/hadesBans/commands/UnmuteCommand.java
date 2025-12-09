package com.hadesdc.hadesBans.commands;

import com.hadesdc.hadesBans.HadesBans;
import com.hadesdc.hadesBans.utils.Punishment;
import com.hadesdc.hadesBans.utils.PunishmentType;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;

public class UnmuteCommand implements CommandExecutor {
    private final HadesBans plugin;

    public UnmuteCommand(HadesBans plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("Usage: /unmute <player>");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        List<Punishment> punishments = plugin.getDatabaseManager().getDatabase().getActivePunishments(target.getUniqueId());

        for (Punishment punishment : punishments) {
            if (punishment.getType() == PunishmentType.MUTE || punishment.getType() == PunishmentType.TEMP_MUTE) {
                punishment.setActive(false);
                plugin.getDatabaseManager().getDatabase().updatePunishment(punishment);
            }
        }

        sender.sendMessage("Player " + target.getName() + " has been unmuted.");
        return true;
    }
}
