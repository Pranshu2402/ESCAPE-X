package com.escapex.engine;

import com.escapex.contract.InventoryStore;
import com.escapex.contract.ProgressRepository;
import com.escapex.contract.PuzzleFactory;
import com.escapex.database.DatabaseManager;
import com.escapex.exception.GameDataException;
import com.escapex.exception.RoomLoadException;
import com.escapex.services.GameProgressRepository;
import com.escapex.services.GameProgressService;
import com.escapex.services.RoomLoader;
import com.escapex.services.ScoreService;

import java.util.List;
import java.util.Objects;

/**
 * Composition root: builds and connects every game module in one place.
 * The UI creates one GameContext at startup and gets the engine from it.
 */
public final class GameContext implements AutoCloseable {
    private final EventBus events;
    private final GameEngine engine;
    private final TimerEngine timer;
    private final ScoreKeeper scoreKeeper;

    /** Real setup: SQLite database, rooms from JSON files, Member 5's services. */
    public static GameContext create(PuzzleFactory puzzleFactory, List<String> roomFiles,
                                     InventoryStore inventory) throws RoomLoadException {
        try {
            DatabaseManager.initializeDatabase();
        } catch (Exception e) {   // catches whatever the database setup throws
            throw new GameDataException("Could not initialise the database", e);
        }
        RoomManager rooms = new RoomManager();
        new RoomLoader(puzzleFactory).loadAll(roomFiles).forEach(rooms::register);
        ProgressRepository progress = new GameProgressRepository(new GameProgressService());
        return new GameContext(new EventBus(), rooms, progress, inventory);
    }

    /** Package-private so tests can pass in fakes instead of the real database. */
    GameContext(EventBus events, RoomManager rooms, ProgressRepository progress, InventoryStore inventory) {
        this.events = Objects.requireNonNull(events);
        this.engine = new GameEngine(rooms, progress, events);
        this.timer = new TimerEngine(engine, events);
        this.scoreKeeper = new ScoreKeeper(new ScoreService(), timer, events);

        events.subscribe(timer);
        events.subscribe(scoreKeeper);
        events.subscribe(new SessionPersistence(engine, progress, scoreKeeper, timer, Objects.requireNonNull(inventory)));
    }

    public GameEngine getEngine()           { return engine; }
    public EventBus getEvents()             { return events; }
    public TimerEngine getTimer()           { return timer; }
    public ScoreKeeper getScoreKeeper()     { return scoreKeeper; }

    /** Stops the timer thread. Call when the window closes. */
    @Override
    public void close() {
        timer.shutdown();
    }
}