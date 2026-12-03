package com.escapex.engine;

import com.escapex.contract.InventoryStore;
import com.escapex.models.SessionStats;
import com.escapex.services.ScoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionPersistenceTest {

    static class FakeInventory implements InventoryStore {
        String json = "[]";
        @Override public String toJson() { return json; }
        @Override public void loadFromJson(String data) { json = data; }
    }

    private InMemoryProgressRepository repo;
    private GameEngine engine;
    private TimerEngine timer;
    private ScoreKeeper keeper;
    private FakeInventory inventory;

    @BeforeEach
    void setUp() {
        repo = new InMemoryProgressRepository();
        EventBus bus = new EventBus();
        RoomManager rooms = new RoomManager();
        rooms.register(TestRooms.room("r1", 1, new FakePuzzle("p1", "a")));
        rooms.register(TestRooms.room("r2", 2, new FakePuzzle("p2", "b")));
        engine = new GameEngine(rooms, repo, bus);
        timer = new TimerEngine(engine, bus, null);
        keeper = new ScoreKeeper(new ScoreService(), timer, bus);
        inventory = new FakeInventory();
        bus.subscribe(timer);
        bus.subscribe(keeper);
        bus.subscribe(new SessionPersistence(engine, repo, keeper, timer, inventory));
    }

    @Test
    void completingRoomSavesScoreTimeAndInventory() throws Exception {
        engine.startSession(1);
        engine.enterRoom("r1");
        for (int i = 0; i < 60; i++) timer.tick();          // 540 seconds left
        inventory.json = "[\"Key\"]";
        engine.submitAnswer("p1", "a");

        SessionStats saved = repo.loadStats(1).orElseThrow();
        assertEquals(154, saved.score());                    // 100 + 540/10 time bonus
        assertEquals(60, saved.elapsedSeconds());
        assertEquals("[\"Key\"]", saved.inventoryJson());
    }

    @Test
    void newSessionRestoresScoreAndInventory() {
        repo.saveStats(1, new SessionStats(300, 120, "[\"Map\"]"));
        engine.startSession(1);
        assertEquals(300, keeper.getScore());
        assertEquals("[\"Map\"]", inventory.json);
    }

    @Test
    void elapsedTimeAddsUpAcrossRooms() throws Exception {
        engine.startSession(1);
        engine.enterRoom("r1");
        for (int i = 0; i < 30; i++) timer.tick();
        engine.submitAnswer("p1", "a");
        engine.exitRoom();
        engine.enterRoom("r2");
        for (int i = 0; i < 20; i++) timer.tick();
        engine.submitAnswer("p2", "b");

        assertEquals(50, repo.loadStats(1).orElseThrow().elapsedSeconds());
    }
}