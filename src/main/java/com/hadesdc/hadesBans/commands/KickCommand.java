package com.hadesdc.hadesBans.commands;

import com.hadesdc.hadesBans.HadesBans;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class KickCommand implements CommandExecutor {
    private final HadesBans plugin;

    public KickCommand(HadesBans plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("Usage: /kick <player> [reason]");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage("Player not found.");
            return true;
        }

        String reason = args.length > 1 ? String.join(" ", args).substring(args[0].length() + 1) : "No reason provided.";
        String kickMessage = plugin.getConfig().getString("messages.kick")
                .replace("{punisher}", sender.getName())
                .replace("{reason}", reason);
        target.kickPlayer(ChatColor.translateAlternateColorCodes('&', kickMessage));
        sender.sendMessage("Player " + target.getName() + " has been kicked.");
        return true;
    }
}
