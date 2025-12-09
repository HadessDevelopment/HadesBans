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

public class TempMuteCommand implements CommandExecutor {
    private final HadesBans plugin;

    public TempMuteCommand(HadesBans plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /tempmute <player> <time> [reason]");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        long duration = parseDuration(args[1]);
        String reason = args.length > 2 ? String.join(" ", args).substring(args[0].length() + args[1].length() + 2) : "No reason provided.";

        Punishment punishment = new Punishment(PunishmentType.TEMP_MUTE, target.getUniqueId(), sender.getName(), reason, duration);
        plugin.getDatabaseManager().getDatabase().addPunishment(punishment);

        if (target.isOnline()) {
            String message = plugin.getConfig().getString("messages.mute")
                    .replace("{punisher}", sender.getName())
                    .replace("{reason}", reason);
            ((Player) target).sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        }

        sender.sendMessage("Player " + target.getName() + " has been temporarily muted for " + formatDuration(duration) + ".");
        return true;
    }

    private long parseDuration(String time) {
        long duration = 0;
        StringBuilder number = new StringBuilder();
        for (char c : time.toCharArray()) {
            if (Character.isDigit(c)) {
                number.append(c);
            } else {
                long value = Long.parseLong(number.toString());
                switch (c) {
                    case 's':
                        duration += value * 1000;
                        break;
                    case 'm':
                        duration += value * 60 * 1000;
                        break;
                    case 'h':
                        duration += value * 60 * 60 * 1000;
                        break;
                    case 'd':
                        duration += value * 24 * 60 * 60 * 1000;
                        break;
                }
                number = new StringBuilder();
            }
        }
        return duration;
    }

    private String formatDuration(long duration) {
        long seconds = duration / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        return days + "d " + hours % 24 + "h " + minutes % 60 + "m " + seconds % 60 + "s";
    }
}
