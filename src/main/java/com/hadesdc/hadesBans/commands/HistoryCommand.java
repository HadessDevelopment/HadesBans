package com.hadesdc.hadesBans.commands;

import com.hadesdc.hadesBans.HadesBans;
import com.hadesdc.hadesBans.utils.Punishment;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class HistoryCommand implements CommandExecutor {
    private final HadesBans plugin;

    public HistoryCommand(HadesBans plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be executed by a player.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage("Usage: /history <player>");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        List<Punishment> punishments = plugin.getDatabaseManager().getDatabase().getPunishments(target.getUniqueId());

        Player player = (Player) sender;
        String title = ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("history.menu.title").replace("{player}", target.getName()));
        Inventory historyMenu = Bukkit.createInventory(null, plugin.getConfig().getInt("history.menu.size", 27), title);

        for (Punishment punishment : punishments) {
            ItemStack item = new ItemStack(Material.valueOf(plugin.getConfig().getString("history.menu.item.material", "PAPER")));
            ItemMeta meta = item.getItemMeta();

            String displayName = plugin.getConfig().getString("history.menu.item.name")
                    .replace("{type}", punishment.getType().toString())
                    .replace("{id}", String.valueOf(punishments.indexOf(punishment)));
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', displayName));

            List<String> lore = plugin.getConfig().getStringList("history.menu.item.lore").stream()
                    .map(line -> ChatColor.translateAlternateColorCodes('&', line
                            .replace("{punisher}", punishment.getPunisher())
                            .replace("{reason}", punishment.getReason())
                            .replace("{duration}", punishment.getDuration() == -1 ? "Permanent" : formatDuration(punishment.getDuration()))
                            .replace("{date}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(punishment.getIssuedAt())))))
                    .collect(Collectors.toList());
            meta.setLore(lore);

            item.setItemMeta(meta);
            historyMenu.addItem(item);
        }

        player.openInventory(historyMenu);
        return true;
    }

    private String formatDuration(long duration) {
        long seconds = duration / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        return days + "d " + hours % 24 + "h " + minutes % 60 + "m " + seconds % 60 + "s";
    }
}
