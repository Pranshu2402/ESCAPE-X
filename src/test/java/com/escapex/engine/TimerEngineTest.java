package com.escapex.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimerEngineTest {
    private GameEngine engine;
    private TimerEngine timer;

    @BeforeEach
    void setUp() throws Exception {
        EventBus bus = new EventBus();
        RoomManager rooms = new RoomManager();
        rooms.register(TestRooms.room("r1", 1, new FakePuzzle("p1", "a")));   // 600-second limit
        engine = new GameEngine(rooms, new InMemoryProgressRepository(), bus);
        timer = new TimerEngine(engine, bus, null);   // null = no real clock; we tick by hand
        bus.subscribe(timer);
        engine.startSession(1);
        engine.enterRoom("r1");
    }

    @Test
    void enteringRoomStartsCountdown() {
        assertEquals(600, timer.getRemainingSeconds());
    }

    @Test
    void tickCountsDown() {
        timer.tick();
        assertEquals(599, timer.getRemainingSeconds());
        assertEquals(1, timer.getElapsedSeconds());
    }

    @Test
    void pausedTimerDoesNotTick() {
        engine.pause();
        timer.tick();
        assertEquals(600, timer.getRemainingSeconds());
    }

    @Test
    void reachingZeroFailsRoom() {
        for (int i = 0; i < 600; i++) timer.tick();
        assertEquals(GameState.ROOM_FAILED, engine.getState());
    }

    @Test
    void completingRoomStopsTimer() throws Exception {
        engine.submitAnswer("p1", "a");
        timer.tick();
        assertEquals(600, timer.getRemainingSeconds());
    }
}