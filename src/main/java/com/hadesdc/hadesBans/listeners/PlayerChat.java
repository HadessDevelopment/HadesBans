package com.hadesdc.hadesBans.listeners;

import com.hadesdc.hadesBans.HadesBans;
import com.hadesdc.hadesBans.utils.Punishment;
import com.hadesdc.hadesBans.utils.PunishmentType;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.List;

public class PlayerChat implements Listener {
    private final HadesBans plugin;

    public PlayerChat(HadesBans plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        List<Punishment> punishments = plugin.getDatabaseManager().getDatabase().getActivePunishments(player.getUniqueId());
        for (Punishment punishment : punishments) {
            if (punishment.getType() == PunishmentType.MUTE || punishment.getType() == PunishmentType.TEMP_MUTE) {
                String message = plugin.getConfig().getString("messages.mute");
                if (message != null) {
                    message = message.replace("{punisher}", punishment.getPunisher());
                    message = message.replace("{reason}", punishment.getReason());
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                    event.setCancelled(true);
                }
            }
        }
    }
}
