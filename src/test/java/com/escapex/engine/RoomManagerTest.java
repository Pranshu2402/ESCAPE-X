package com.escapex.engine;

import com.escapex.exception.RoomLockedException;
import com.escapex.models.RoomStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RoomManagerTest {
    private RoomManager manager;

    @BeforeEach
    void setUp() {
        manager = new RoomManager();
        manager.register(TestRooms.room("r1", 1, new FakePuzzle("p1", "a")));
        manager.register(TestRooms.room("r2", 2, new FakePuzzle("p2", "b")));
        manager.applyProgress(Optional.empty());
    }

    @Test
    void newPlayerStartsAtRoomOne() {
        assertEquals(RoomStatus.UNLOCKED, manager.get("r1").getStatus());
        assertEquals(RoomStatus.LOCKED, manager.get("r2").getStatus());
    }

    @Test
    void lockedRoomThrows() {
        assertThrows(RoomLockedException.class, () -> manager.open("r2"));
    }

    @Test
    void completingRoomUnlocksNext() {
        manager.complete("r1");
        assertEquals(RoomStatus.COMPLETED, manager.get("r1").getStatus());
        assertEquals(RoomStatus.UNLOCKED, manager.get("r2").getStatus());
        assertEquals("r2", manager.progressMarker());
    }

    @Test
    void savedProgressIsRestored() {
        manager.applyProgress(Optional.of("r2"));
        assertEquals(RoomStatus.COMPLETED, manager.get("r1").getStatus());
        assertEquals(RoomStatus.UNLOCKED, manager.get("r2").getStatus());
    }

    @Test
    void finishingEverythingGivesAllCompletedMarker() {
        manager.complete("r1");
        manager.complete("r2");
        assertTrue(manager.allCompleted());
        assertEquals(RoomManager.ALL_COMPLETED, manager.progressMarker());
    }

    @Test
    void replayingOldRoomDoesNotSkipAhead() {
        manager.register(TestRooms.room("r3", 3));
        manager.applyProgress(Optional.of("r2"));
        manager.complete("r1");
        assertEquals(RoomStatus.LOCKED, manager.get("r3").getStatus());
    }

    @Test
    void duplicateRoomIdRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.register(TestRooms.room("r1", 9)));
    }
}