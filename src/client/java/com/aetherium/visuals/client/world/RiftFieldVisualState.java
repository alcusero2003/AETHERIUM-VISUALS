package com.aetherium.visuals.client.world;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Ephemeral visual-only state for dimensional fields received from Paper. */
public final class RiftFieldVisualState {
    public record Field(double x, double y, double z, float radius) { }
    private static final Map<Long, Field> FIELDS = new ConcurrentHashMap<>();

    private RiftFieldVisualState() { }

    private static long key(double x, double y, double z) {
        long a = Double.doubleToLongBits(x);
        long b = Double.doubleToLongBits(y);
        long c = Double.doubleToLongBits(z);
        return a * 31L * 31L + b * 31L + c;
    }

    public static void update(double x, double y, double z, float radius, boolean active) {
        long key = key(x, y, z);
        if (!active || !Float.isFinite(radius) || radius < 1.0f || radius > 6.0f) {
            FIELDS.remove(key);
            return;
        }
        FIELDS.put(key, new Field(x, y, z, radius));
    }

    public static Collection<Field> fields() {
        return java.util.List.copyOf(FIELDS.values());
    }

    public static void clear() {
        FIELDS.clear();
    }
}
