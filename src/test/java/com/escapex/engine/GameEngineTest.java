package com.escapex.engine;

import com.escapex.exception.InvalidAnswerException;
import com.escapex.exception.InvalidStateTransitionException;
import com.escapex.exception.RoomLockedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {
    private InMemoryProgressRepository repo;
    private GameEngine engine;
    private final List<GameEvent> received = new ArrayList<>();

    private GameEngine newEngine() {
        RoomManager rooms = new RoomManager();
        rooms.register(TestRooms.room("r1", 1, new FakePuzzle("r1p1", "safe")));
        rooms.register(TestRooms.room("r2", 2, new FakePuzzle("r2p1", "lab")));
        EventBus bus = new EventBus();
        bus.subscribe(received::add);
        return new GameEngine(rooms, repo, bus);
    }

    @BeforeEach
    void setUp() {
        repo = new InMemoryProgressRepository();
        engine = newEngine();
        engine.startSession(1);
    }

    @Test
    void startSessionGoesToRoomSelect() {
        assertEquals(GameState.ROOM_SELECT, engine.getState());
    }

    @Test
    void lockedRoomCannotBeEntered() {
        assertThrows(RoomLockedException.class, () -> engine.enterRoom("r2"));
    }

    @Test
    void solvingRoomSavesProgressAndUnlocksNext() throws Exception {
        engine.enterRoom("r1");
        assertTrue(engine.submitAnswer("r1p1", "safe"));
        assertEquals(GameState.ROOM_COMPLETE, engine.getState());
        assertEquals(Optional.of("r2"), repo.loadCurrentRoom(1));

        engine.exitRoom();
        assertDoesNotThrow(() -> engine.enterRoom("r2"));
    }

    @Test
    void finishingLastRoomCompletesGame() throws Exception {
        engine.enterRoom("r1");
        engine.submitAnswer("r1p1", "safe");
        engine.exitRoom();
        engine.enterRoom("r2");
        engine.submitAnswer("r2p1", "lab");
        assertEquals(GameState.GAME_COMPLETE, engine.getState());
        assertEquals(Optional.of(RoomManager.ALL_COMPLETED), repo.loadCurrentRoom(1));
    }

    @Test
    void savedProgressIsRestoredInNewSession() {
        repo.saveCurrentRoom(1, "r2");
        GameEngine fresh = newEngine();
        fresh.startSession(1);
        assertDoesNotThrow(() -> fresh.enterRoom("r2"));
    }

    @Test
    void wrongAnswerPublishesEvent() throws Exception {
        engine.enterRoom("r1");
        assertFalse(engine.submitAnswer("r1p1", "wrong"));
        assertTrue(received.stream().anyMatch(e -> e instanceof GameEvent.WrongAnswer));
    }

    @Test
    void emptyAnswerThrows() throws Exception {
        engine.enterRoom("r1");
        assertThrows(InvalidAnswerException.class, () -> engine.submitAnswer("r1p1", "  "));
    }

    @Test
    void timeUpFailsRoom() throws Exception {
        engine.enterRoom("r1");
        engine.onTimeUp();
        assertEquals(GameState.ROOM_FAILED, engine.getState());
    }

    @Test
    void cannotPauseOutsideRoom() {
        assertThrows(InvalidStateTransitionException.class, () -> engine.pause());
    }
}