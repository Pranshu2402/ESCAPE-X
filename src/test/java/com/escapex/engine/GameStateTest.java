package com.escapex.engine;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {
    @Test
    void menuCanGoToRoomSelect() {
        assertTrue(GameState.MAIN_MENU.canMoveTo(GameState.ROOM_SELECT));
    }

    @Test
    void menuCannotJumpStraightIntoRoom() {
        assertFalse(GameState.MAIN_MENU.canMoveTo(GameState.IN_ROOM));
    }

    @Test
    void failedRoomCanBeRetried() {
        assertTrue(GameState.ROOM_FAILED.canMoveTo(GameState.IN_ROOM));
    }
}