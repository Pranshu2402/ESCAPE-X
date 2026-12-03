package com.escapex.engine;

import com.escapex.contract.ProgressRepository;
import com.escapex.models.SessionStats;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

class InMemoryProgressRepository implements ProgressRepository {
    private final Map<Integer, String> currentRooms = new HashMap<>();
    private final Map<Integer, SessionStats> stats = new HashMap<>();

    @Override
    public Optional<String> loadCurrentRoom(int playerId) {
        return Optional.ofNullable(currentRooms.get(playerId));
    }

    @Override
    public void saveCurrentRoom(int playerId, String roomId) {
        currentRooms.put(playerId, roomId);
    }

    @Override
    public Optional<SessionStats> loadStats(int playerId) {
        return Optional.ofNullable(stats.get(playerId));
    }

    @Override
    public void saveStats(int playerId, SessionStats sessionStats) {
        stats.put(playerId, sessionStats);
    }
}