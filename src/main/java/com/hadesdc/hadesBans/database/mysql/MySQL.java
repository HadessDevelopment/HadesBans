package com.hadesdc.hadesBans.database.mysql;

import com.hadesdc.hadesBans.HadesBans;
import com.hadesdc.hadesBans.database.Database;
import com.hadesdc.hadesBans.utils.Punishment;
import com.hadesdc.hadesBans.utils.PunishmentType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MySQL implements Database {
    private Connection connection;
    private final HadesBans plugin;

    public MySQL(HadesBans plugin) {
        this.plugin = plugin;
    }

    @Override
    public void connect() {
        try {
            Class.forName("com.mysql.jdbc.Driver");
            connection = DriverManager.getConnection("jdbc:mysql://" + plugin.getConfig().getString("database.mysql.host") + ":" + plugin.getConfig().getInt("database.mysql.port") + "/" + plugin.getConfig().getString("database.mysql.database"), plugin.getConfig().getString("database.mysql.username"), plugin.getConfig().getString("database.mysql.password"));
            Statement statement = connection.createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS punishments (id INTEGER PRIMARY KEY AUTO_INCREMENT, type VARCHAR(20), player VARCHAR(36), punisher VARCHAR(36), reason TEXT, duration BIGINT, issuedAt BIGINT, active BOOLEAN, ip VARCHAR(45))");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void disconnect() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void addPunishment(Punishment punishment) {
        try {
            PreparedStatement statement = connection.prepareStatement("INSERT INTO punishments (type, player, punisher, reason, duration, issuedAt, active, ip) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
            statement.setString(1, punishment.getType().toString());
            statement.setString(2, punishment.getPlayer().toString());
            statement.setString(3, punishment.getPunisher());
            statement.setString(4, punishment.getReason());
            statement.setLong(5, punishment.getDuration());
            statement.setLong(6, punishment.getIssuedAt());
            statement.setBoolean(7, punishment.isActive());
            statement.setString(8, punishment.getIp());
            statement.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updatePunishment(Punishment punishment) {
        try {
            PreparedStatement statement = connection.prepareStatement("UPDATE punishments SET active = ? WHERE player = ? AND type = ? AND issuedAt = ?");
            statement.setBoolean(1, punishment.isActive());
            statement.setString(2, punishment.getPlayer().toString());
            statement.setString(3, punishment.getType().toString());
            statement.setLong(4, punishment.getIssuedAt());
            statement.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Punishment> getPunishments(UUID player) {
        List<Punishment> punishments = new ArrayList<>();
        try {
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM punishments WHERE player = ?");
            statement.setString(1, player.toString());
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                PunishmentType type = PunishmentType.valueOf(resultSet.getString("type"));
                String punisher = resultSet.getString("punisher");
                String reason = resultSet.getString("reason");
                long duration = resultSet.getLong("duration");
                long issuedAt = resultSet.getLong("issuedAt");
                boolean active = resultSet.getBoolean("active");
                String ip = resultSet.getString("ip");
                punishments.add(new Punishment(type, player, punisher, reason, duration, issuedAt, active, ip));
            }
        } catch (Exception e) {
            e.printStackTrace();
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
