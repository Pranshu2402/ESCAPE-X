package com.escapex.engine;

import com.escapex.contract.GameEventListener;
import com.escapex.contract.InventoryStore;
import com.escapex.contract.ProgressRepository;
import com.escapex.models.SessionStats;

import java.util.Objects;

/**
 * Restores score, time and inventory when a session starts,
 * and saves them every time a room is completed.
 * Its events always arrive while GameEngine holds its lock, so they never run in parallel.
 */
public class SessionPersistence implements GameEventListener {
    private final GameEngine engine;
    private final ProgressRepository progress;
    private final ScoreKeeper keeper;
    private final TimerEngine timer;
    private final InventoryStore inventory;
    private int totalElapsedSeconds;

    public SessionPersistence(GameEngine engine, ProgressRepository progress,
                              ScoreKeeper keeper, TimerEngine timer, InventoryStore inventory) {
        this.engine = Objects.requireNonNull(engine);
        this.progress = Objects.requireNonNull(progress);
        this.keeper = Objects.requireNonNull(keeper);
        this.timer = Objects.requireNonNull(timer);
        this.inventory = Objects.requireNonNull(inventory);
    }

    @Override
    public void onEvent(GameEvent event) {
        if (event instanceof GameEvent.StateChanged changed) {
            boolean sessionStarted = changed.from() == GameState.MAIN_MENU && changed.to() == GameState.ROOM_SELECT;
            boolean roomFinished = changed.to() == GameState.ROOM_COMPLETE || changed.to() == GameState.GAME_COMPLETE;
            if (sessionStarted) restore();
            else if (roomFinished) save();
        }
    }

    private void restore() {
        SessionStats stats = progress.loadStats(engine.getPlayerId()).orElse(SessionStats.EMPTY);
        keeper.setScore(stats.score());
        inventory.loadFromJson(stats.inventoryJson());
        totalElapsedSeconds = stats.elapsedSeconds();
    }

    private void save() {
        totalElapsedSeconds += timer.getElapsedSeconds();
        progress.saveStats(engine.getPlayerId(),
                new SessionStats(keeper.getScore(), totalElapsedSeconds, inventory.toJson()));
    }
}