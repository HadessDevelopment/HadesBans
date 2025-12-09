package com.hadesdc.hadesBans.commands;

import com.hadesdc.hadesBans.HadesBans;
import com.hadesdc.hadesBans.utils.Punishment;
import com.hadesdc.hadesBans.utils.PunishmentType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class IpBanCommand implements CommandExecutor {
    private final HadesBans plugin;

    public IpBanCommand(HadesBans plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("Usage: /ipban <player> [reason]");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage("Player must be online to be IP banned.");
            return true;
        }

        String reason = args.length > 1 ? String.join(" ", args).substring(args[0].length() + 1) : "No reason provided.";
        String ip = target.getAddress().getAddress().getHostAddress();

        // Add to our database for history
        Punishment punishment = new Punishment(PunishmentType.IP_BAN, target.getUniqueId(), sender.getName(), reason, -1, ip);
        plugin.getDatabaseManager().getDatabase().addPunishment(punishment);

        // Use Bukkit's IP ban system
        Bukkit.banIP(ip);

        String message = plugin.getConfig().getString("messages.ban")
                .replace("{punisher}", sender.getName())
                .replace("{reason}", reason);
        String formattedMessage = ChatColor.translateAlternateColorCodes('&', message);

        // Kick all players from that IP
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getAddress().getAddress().getHostAddress().equals(ip)) {
                onlinePlayer.kickPlayer(formattedMessage);
            }
        }

        sender.sendMessage("Player " + target.getName() + " and their IP (" + ip + ") have been banned.");
        return true;
    }
}
