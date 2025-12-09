package com.hadesdc.hadesBans.database.mongodb;

import com.hadesdc.hadesBans.HadesBans;
import com.hadesdc.hadesBans.database.Database;
import com.hadesdc.hadesBans.utils.Punishment;
import com.hadesdc.hadesBans.utils.PunishmentType;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MongoDB implements Database {
    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> collection;
    private final HadesBans plugin;

    public MongoDB(HadesBans plugin) {
        this.plugin = plugin;
    }

    @Override
    public void connect() {
        mongoClient = MongoClients.create(plugin.getConfig().getString("database.mongodb.uri"));
        database = mongoClient.getDatabase(plugin.getConfig().getString("database.mongodb.database"));
        collection = database.getCollection("punishments");
    }

    @Override
    public void disconnect() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    @Override
    public void addPunishment(Punishment punishment) {
        Document document = new Document("type", punishment.getType().toString())
                .append("player", punishment.getPlayer().toString())
                .append("punisher", punishment.getPunisher())
                .append("reason", punishment.getReason())
                .append("duration", punishment.getDuration())
                .append("issuedAt", punishment.getIssuedAt())
                .append("active", punishment.isActive())
                .append("ip", punishment.getIp());
        collection.insertOne(document);
    }

    @Override
    public void updatePunishment(Punishment punishment) {
        Document filter = new Document("player", punishment.getPlayer().toString())
                .append("type", punishment.getType().toString())
                .append("issuedAt", punishment.getIssuedAt());
        Document update = new Document("$set", new Document("active", punishment.isActive()));
        collection.updateOne(filter, update);
    }

    @Override
    public List<Punishment> getPunishments(UUID player) {
        List<Punishment> punishments = new ArrayList<>();
        for (Document document : collection.find(new Document("player", player.toString()))) {
            PunishmentType type = PunishmentType.valueOf(document.getString("type"));
            String punisher = document.getString("punisher");
            String reason = document.getString("reason");
            long duration = document.getLong("duration");
            long issuedAt = document.getLong("issuedAt");
            boolean active = document.getBoolean("active");
            String ip = document.getString("ip");
            punishments.add(new Punishment(type, player, punisher, reason, duration, issuedAt, active, ip));
        }
        return punishments;
    }

    @Override
    public List<Punishment> getActivePunishments(UUID player) {
        List<Punishment> punishments = new ArrayList<>();
        for (Punishment punishment : getPunishments(player)) {
            if (punishment.isActive()) {
                punishments.add(punishment);
            }
        }
        return punishments;
    }
}
