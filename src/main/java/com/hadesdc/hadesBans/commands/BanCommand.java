package com.hadesdc.hadesBans.commands;

import com.hadesdc.hadesBans.HadesBans;
import com.hadesdc.hadesBans.utils.Punishment;
import com.hadesdc.hadesBans.utils.PunishmentType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BanCommand implements CommandExecutor {
    private final HadesBans plugin;

    public BanCommand(HadesBans plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("Usage: /ban <player> [reason]");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        String reason = args.length > 1 ? String.join(" ", args).substring(args[0].length() + 1) : "No reason provided.";
        String ip = target.isOnline() ? ((Player) target).getAddress().getAddress().getHostAddress() : null;

        Punishment punishment = new Punishment(PunishmentType.BAN, target.getUniqueId(), sender.getName(), reason, -1, ip);
        plugin.getDatabaseManager().getDatabase().addPunishment(punishment);

        if (target.isOnline()) {
            String message = plugin.getConfig().getString("messages.ban")
                    .replace("{punisher}", sender.getName())
                    .replace("{reason}", reason);
            ((Player) target).kickPlayer(ChatColor.translateAlternateColorCodes('&', message));
        }

        sender.sendMessage("Player " + target.getName() + " has been banned.");
        return true;
    }
}
