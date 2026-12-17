package com.aetherium.visuals.client.network;

import java.util.Objects;

/**
 * Immutable, versioned view model for the unified systems screen.
 * It contains display data only; Paper remains authoritative for every value and action.
 * A transport adapter must reject unsupported protocol versions before constructing it.
 */
public record SystemsSnapshot(
        int protocolVersion,
        long serverTimestamp,
        Economy economy,
        Portals portals,
        Rifts rifts,
        Divinities divinities,
        Civilizations civilizations) {

    public static final int CURRENT_PROTOCOL = 1;

    public SystemsSnapshot {
        if (protocolVersion != CURRENT_PROTOCOL)
            throw new IllegalArgumentException("Unsupported AETHERIUM systems protocol: " + protocolVersion);
        if (serverTimestamp < 0) throw new IllegalArgumentException("Invalid server timestamp.");
        Objects.requireNonNull(economy);
        Objects.requireNonNull(portals);
        Objects.requireNonNull(rifts);
        Objects.requireNonNull(divinities);
        Objects.requireNonNull(civilizations);
    }

    public record Economy(long balanceAc, int openShops) {
        public Economy { if (balanceAc < 0 || openShops < 0) throw new IllegalArgumentException("Invalid economy snapshot."); }
    }
    public record Portals(int permanentPortals, int reachableWorlds) {
        public Portals { if (permanentPortals < 0 || reachableWorlds < 0) throw new IllegalArgumentException("Invalid portal snapshot."); }
    }
    public record Rifts(int activeRifts, long nearestExpiry) {
        public Rifts { if (activeRifts < 0 || nearestExpiry < 0) throw new IllegalArgumentException("Invalid rift snapshot."); }
    }
    public record Divinities(int unreadNotifications, int publicMessages) {
        public Divinities { if (unreadNotifications < 0 || publicMessages < 0) throw new IllegalArgumentException("Invalid divinity snapshot."); }
    }
    public record Civilizations(int knownCivilizations, int activeMarkets) {
        public Civilizations { if (knownCivilizations < 0 || activeMarkets < 0) throw new IllegalArgumentException("Invalid civilization snapshot."); }
    }
}
