package com.escapex.contract;

import java.util.Optional;

public interface ProgressRepository {
    /** The room the player has reached, or empty for a new player. */
    Optional<String> loadCurrentRoom(int playerId);

    void saveCurrentRoom(int playerId, String roomId);
}