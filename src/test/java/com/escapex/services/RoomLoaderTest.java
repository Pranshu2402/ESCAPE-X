package com.escapex.services;

import com.escapex.engine.FakePuzzle;
import com.escapex.exception.RoomLoadException;
import com.escapex.models.Room;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoomLoaderTest {
    private final RoomLoader loader = new RoomLoader(
            def -> new FakePuzzle(def.get("id").getAsString(), def.get("answer").getAsString()));

    @Test
    void loadsValidRoom() throws Exception {
        Room room = loader.load("test_room.json");
        assertEquals("Test Room", room.getTitle());
        assertEquals(1, room.getPuzzles().size());
    }

    @Test
    void missingFileThrows() {
        assertThrows(RoomLoadException.class, () -> loader.load("does_not_exist.json"));
    }

    @Test
    void malformedFileThrows() {
        assertThrows(RoomLoadException.class, () -> loader.load("broken_room.json"));
    }
}