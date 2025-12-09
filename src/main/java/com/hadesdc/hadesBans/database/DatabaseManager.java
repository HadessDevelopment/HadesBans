package com.hadesdc.hadesBans.database;

import com.hadesdc.hadesBans.HadesBans;
import com.hadesdc.hadesBans.database.mongodb.MongoDB;
import com.hadesdc.hadesBans.database.mysql.MySQL;
import com.hadesdc.hadesBans.database.sqlite.SQLite;

public class DatabaseManager {
    private final HadesBans plugin;
    private Database database;

    public DatabaseManager(HadesBans plugin) {
        this.plugin = plugin;
    }

    public void connect() {
        String databaseType = plugin.getConfig().getString("database.type", "sqlite");
        switch (databaseType.toLowerCase()) {
            case "mysql":
                database = new MySQL(plugin);
                break;
            case "mongodb":
                database = new MongoDB(plugin);
                break;
            default:
                database = new SQLite(plugin);
                break;
        }
        database.connect();
    }

    public void disconnect() {
        if (database != null) {
            database.disconnect();
        }
    }

    public Database getDatabase() {
        return database;
    }
}
