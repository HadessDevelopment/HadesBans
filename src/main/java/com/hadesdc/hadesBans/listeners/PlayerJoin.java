package com.hadesdc.hadesBans.listeners;

import com.hadesdc.hadesBans.HadesBans;
import com.hadesdc.hadesBans.utils.Punishment;
import com.hadesdc.hadesBans.utils.PunishmentType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;

import java.util.List;

public class PlayerJoin implements Listener {
    private final HadesBans plugin;

    public PlayerJoin(HadesBans plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        String playerIp = event.getAddress().getHostAddress();

        // Check Bukkit's IP ban list first
        if (Bukkit.getIPBans().contains(playerIp)) {
            // Find the corresponding punishment in our database to get the reason
            for (Punishment punishment : plugin.getDatabaseManager().getDatabase().getPunishments(player.getUniqueId())) {
                if (punishment.getType() == PunishmentType.IP_BAN && punishment.isActive()) {
                    String message = plugin.getConfig().getString("messages.ban")
                            .replace("{punisher}", punishment.getPunisher())
                            .replace("{reason}", punishment.getReason());
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, ChatColor.translateAlternateColorCodes('&', message));
                    return; // Exit early
                }
            }
            // Fallback message if no specific reason is found in our DB
            event.disallow(PlayerLoginEvent.Result.KICK_BANNED, "You are IP banned from this server.");
            return;
        }

        // Check for regular bans
        List<Punishment> punishments = plugin.getDatabaseManager().getDatabase().getActivePunishments(player.getUniqueId());
        for (Punishment punishment : punishments) {
            if (punishment.getType() == PunishmentType.BAN || punishment.getType() == PunishmentType.TEMP_BAN) {
                String message = plugin.getConfig().getString("messages." + punishment.getType().toString().toLowerCase().replace("_", ""));
                if (message != null) {
                    message = message.replace("{time}", punishment.getDuration() == -1 ? "Permanent" : formatDuration(punishment.getDuration()))
                            .replace("{punisher}", punishment.getPunisher())
                            .replace("{reason}", punishment.getReason());
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, ChatColor.translateAlternateColorCodes('&', message));
                    return;
                }
            }
        }
    }

    private String formatDuration(long duration) {
        long seconds = duration / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        return days + "d " + hours % 24 + "h " + minutes % 60 + "m " + seconds % 60 + "s";
    }
}
