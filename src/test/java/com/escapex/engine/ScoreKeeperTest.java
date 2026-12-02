package com.escapex.engine;

import com.escapex.services.ScoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoreKeeperTest {
    private EventBus bus;
    private GameEngine engine;
    private TimerEngine timer;
    private ScoreKeeper keeper;

    @BeforeEach
    void setUp() throws Exception {
        bus = new EventBus();
        RoomManager rooms = new RoomManager();
        rooms.register(TestRooms.room("r1", 1, new FakePuzzle("p1", "a"), new FakePuzzle("p2", "b")));
        engine = new GameEngine(rooms, new InMemoryProgressRepository(), bus);
        timer = new TimerEngine(engine, bus, null);
        keeper = new ScoreKeeper(new ScoreService(), timer, bus);
        bus.subscribe(timer);
        bus.subscribe(keeper);
        engine.startSession(1);
        engine.enterRoom("r1");
    }

    @Test
    void solvingPuzzleAdds100() throws Exception {
        engine.submitAnswer("p1", "a");
        assertEquals(100, keeper.getScore());
    }

    @Test
    void wrongAnswerCosts10() throws Exception {
        engine.submitAnswer("p1", "a");
        engine.submitAnswer("p2", "wrong");
        assertEquals(90, keeper.getScore());
    }

    @Test
    void scoreNeverGoesNegative() throws Exception {
        engine.submitAnswer("p1", "wrong");
        assertEquals(0, keeper.getScore());
    }

    @Test
    void hintCosts20() {
        keeper.setScore(100);
        bus.publish(new GameEvent.HintUsed(1, "r1", "p1"));
        assertEquals(80, keeper.getScore());
    }

    @Test
    void finishingRoomAddsTimeBonus() throws Exception {
        for (int i = 0; i < 100; i++) timer.tick();   // 600 - 100 = 500 seconds left
        engine.submitAnswer("p1", "a");
        engine.submitAnswer("p2", "b");
        assertEquals(200 + 50, keeper.getScore());    // 2 puzzles + 500/10 bonus
    }
}