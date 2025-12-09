package com.hadesdc.hadesBans.utils;

import java.util.UUID;

public class Punishment {
    private final PunishmentType type;
    private final UUID player;
    private final String punisher;
    private final String reason;
    private final long duration;
    private final long issuedAt;
    private boolean active;
    private String ip;

    // Constructor for punishments without a specific IP
    public Punishment(PunishmentType type, UUID player, String punisher, String reason, long duration) {
        this(type, player, punisher, reason, duration, System.currentTimeMillis(), true, null);
    }

    // Constructor for IP-related punishments
    public Punishment(PunishmentType type, UUID player, String punisher, String reason, long duration, String ip) {
        this(type, player, punisher, reason, duration, System.currentTimeMillis(), true, ip);
    }

    // Main constructor for retrieving from database
    public Punishment(PunishmentType type, UUID player, String punisher, String reason, long duration, long issuedAt, boolean active, String ip) {
        this.type = type;
        this.player = player;
        this.punisher = punisher;
        this.reason = reason;
        this.duration = duration;
        this.issuedAt = issuedAt;
        this.active = active;
        this.ip = ip;
    }

    public PunishmentType getType() {
        return type;
    }

    public UUID getPlayer() {
        return player;
    }

    public String getPunisher() {
        return punisher;
    }

    public String getReason() {
        return reason;
    }

    public long getDuration() {
        return duration;
    }

    public long getIssuedAt() {
        return issuedAt;
    }

    public boolean isActive() {
        if (!active) {
            return false;
        }
        if (duration == -1) {
            return true;
        }
        // Also check if the punishment has expired
        if (duration > 0 && (issuedAt + duration) < System.currentTimeMillis()) {
            return false;
        }
        return true;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getIp() {
        return ip;
    }
}
