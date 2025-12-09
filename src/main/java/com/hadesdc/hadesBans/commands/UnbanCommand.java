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

public class UnbanCommand implements CommandExecutor {
    private final HadesBans plugin;

    public UnbanCommand(HadesBans plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("Usage: /unban <player>");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        boolean unbanned = false;

        for (Punishment punishment : plugin.getDatabaseManager().getDatabase().getPunishments(target.getUniqueId())) {
            if (punishment.isActive()) {
                if (punishment.getType() == PunishmentType.BAN || punishment.getType() == PunishmentType.TEMP_BAN) {
                    punishment.setActive(false);
                    plugin.getDatabaseManager().getDatabase().updatePunishment(punishment);
                    unbanned = true;
                } else if (punishment.getType() == PunishmentType.IP_BAN) {
                    punishment.setActive(false);
                    plugin.getDatabaseManager().getDatabase().updatePunishment(punishment);
                    // Also unban from Bukkit's IP list
                    if (punishment.getIp() != null) {
                        Bukkit.unbanIP(punishment.getIp());
                    }
                    unbanned = true;
                }
            }
        }

        if (unbanned) {
            sender.sendMessage("Player " + target.getName() + " has been unbanned.");
        } else {
            sender.sendMessage("Player " + target.getName() + " is not banned.");
        }

        return true;
    }
}
