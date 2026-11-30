package com.escapex.engine;

import com.escapex.contract.Solvable;
import com.escapex.models.Difficulty;
import com.escapex.models.Room;

import java.util.List;

final class TestRooms {
    private TestRooms() {}

    static Room room(String id, int order, Solvable... puzzles) {
        return new Room(id, order, "Test " + id, "Test story", Difficulty.BEGINNER, 600, List.of(puzzles));
    }
}