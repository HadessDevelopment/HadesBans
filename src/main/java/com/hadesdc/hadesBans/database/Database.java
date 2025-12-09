package com.hadesdc.hadesBans.database;

import com.hadesdc.hadesBans.utils.Punishment;

import java.util.List;
import java.util.UUID;

public interface Database {
    void connect();
    void disconnect();
    void addPunishment(Punishment punishment);
    void updatePunishment(Punishment punishment);
    List<Punishment> getPunishments(UUID player);
    List<Punishment> getActivePunishments(UUID player);
}
