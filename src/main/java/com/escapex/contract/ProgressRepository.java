package com.escapex.contract;

import com.escapex.models.SessionStats;

import java.util.Optional;

public interface ProgressRepository {
    /** The room the player has reached, or empty for a new player. */
    Optional<String> loadCurrentRoom(int playerId);
    void saveCurrentRoom(int playerId, String roomId);

    /** Score, total time and inventory, or empty for a new player. */
    Optional<SessionStats> loadStats(int playerId);
    void saveStats(int playerId, SessionStats stats);
}