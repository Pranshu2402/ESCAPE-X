package com.escapex.services;

import com.escapex.contract.ProgressRepository;
import com.escapex.exception.GameDataException;
import com.escapex.models.GameProgress;
import com.escapex.models.SessionStats;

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
        return load(playerId).map(GameProgress::getCurrentRoom);
    }

    @Override
    public void saveCurrentRoom(int playerId, String roomId) {
        GameProgress progress = load(playerId)
                .orElse(new GameProgress(playerId, roomId, 0, 0, "[]"));
        progress.setCurrentRoom(roomId);   // keep score, time and inventory unchanged
        save(progress);
    }

    @Override
    public Optional<SessionStats> loadStats(int playerId) {
        return load(playerId).map(p ->
                new SessionStats(p.getScore(), p.getElapsedSeconds(), p.getInventoryJson()));
    }

    @Override
    public void saveStats(int playerId, SessionStats stats) {
        GameProgress progress = load(playerId)
                .orElse(new GameProgress(playerId, null, 0, 0, "[]"));
        progress.setScore(stats.score());   // keep the current room unchanged
        progress.setElapsedSeconds(stats.elapsedSeconds());
        progress.setInventoryJson(stats.inventoryJson());
        save(progress);
    }

    private Optional<GameProgress> load(int playerId) {
        try {
            return Optional.ofNullable(service.loadProgress(playerId));
        } catch (SQLException e) {
            throw new GameDataException("Could not load progress for player " + playerId, e);
        }
    }

    private void save(GameProgress progress) {
        try {
            service.saveProgress(progress);
        } catch (SQLException e) {
            throw new GameDataException("Could not save progress for player " + progress.getPlayerId(), e);
        }
    }
}