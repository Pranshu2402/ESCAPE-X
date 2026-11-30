package com.escapex.services;

import com.escapex.contract.ProgressRepository;
import com.escapex.exception.GameDataException;
import com.escapex.models.GameProgress;

import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

/**
 * Adapter pattern: lets the game engine use Member 5's GameProgressService
 * without depending on it directly.
 */
public class GameProgressRepository implements ProgressRepository {
    private final GameProgressService service;

    public GameProgressRepository(GameProgressService service) {
        this.service = Objects.requireNonNull(service);
    }

    @Override
    public Optional<String> loadCurrentRoom(int playerId) {
        try {
            GameProgress saved = service.loadProgress(playerId);
            return saved == null ? Optional.empty() : Optional.ofNullable(saved.getCurrentRoom());
        } catch (SQLException e) {
            throw new GameDataException("Could not load progress for player " + playerId, e);
        }
    }

    @Override
    public void saveCurrentRoom(int playerId, String roomId) {
        try {
            GameProgress saved = service.loadProgress(playerId);
            if (saved == null) {
                saved = new GameProgress(playerId, roomId, 0, 0, "[]");
            } else {
                // Only change the room: saveProgress() overwrites the whole record,
                // so score, time and inventory must be kept as they are.
                saved.setCurrentRoom(roomId);
            }
            service.saveProgress(saved);
        } catch (SQLException e) {
            throw new GameDataException("Could not save progress for player " + playerId, e);
        }
    }
}