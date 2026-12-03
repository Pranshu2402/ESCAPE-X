package com.escapex.models;

/** Score, total play time and inventory: everything saved besides the current room. */
public record SessionStats(int score, int elapsedSeconds, String inventoryJson) {
    public static final SessionStats EMPTY = new SessionStats(0, 0, "[]");

    public SessionStats {
        if (score < 0 || elapsedSeconds < 0) {
            throw new IllegalArgumentException("Score and time cannot be negative");
        }
        if (inventoryJson == null) inventoryJson = "[]";
    }
}