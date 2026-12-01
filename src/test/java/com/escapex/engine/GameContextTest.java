package com.escapex.engine;

import com.escapex.contract.InventoryStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameContextTest {
    private InMemoryProgressRepository repo;
    private GameContext context;

    @BeforeEach
    void setUp() {
        repo = new InMemoryProgressRepository();
        RoomManager rooms = new RoomManager();
        rooms.register(TestRooms.room("r1", 1, new FakePuzzle("p1", "a")));
        context = new GameContext(new EventBus(), rooms, repo, InventoryStore.NONE);
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void allModulesAreWiredTogether() throws Exception {
        GameEngine engine = context.getEngine();
        engine.startSession(1);
        engine.enterRoom("r1");
        assertTrue(context.getTimer().getRemainingSeconds() > 590);   // timer started on its own

        engine.submitAnswer("p1", "a");
        assertTrue(context.getScoreKeeper().getScore() >= 100);      // scoring reacted
        assertTrue(repo.loadStats(1).isPresent());                    // progress was saved
        assertEquals(GameState.GAME_COMPLETE, engine.getState());
    }
}