package com.hadesdc.hadesBans;

import com.hadesdc.hadesBans.commands.*;
import com.hadesdc.hadesBans.database.DatabaseManager;
import com.hadesdc.hadesBans.listeners.PlayerChat;
import com.hadesdc.hadesBans.listeners.PlayerJoin;
import org.bukkit.plugin.java.JavaPlugin;

public final class HadesBans extends JavaPlugin {

    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {
        // Plugin startup logic
        this.saveDefaultConfig();

        databaseManager = new DatabaseManager(this);
        databaseManager.connect();

        this.getCommand("ban").setExecutor(new BanCommand(this));
        this.getCommand("tempban").setExecutor(new TempBanCommand(this));
        this.getCommand("mute").setExecutor(new MuteCommand(this));
        this.getCommand("tempmute").setExecutor(new TempMuteCommand(this));
        this.getCommand("ipban").setExecutor(new IpBanCommand(this));
        this.getCommand("kick").setExecutor(new KickCommand(this));
        this.getCommand("history").setExecutor(new HistoryCommand(this));
        this.getCommand("unban").setExecutor(new UnbanCommand(this));
        this.getCommand("unmute").setExecutor(new UnmuteCommand(this));

        this.getServer().getPluginManager().registerEvents(new PlayerJoin(this), this);
        this.getServer().getPluginManager().registerEvents(new PlayerChat(this), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        databaseManager.disconnect();
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
}
