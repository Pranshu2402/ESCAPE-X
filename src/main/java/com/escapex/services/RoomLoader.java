package com.escapex.services;

import com.escapex.contract.PuzzleFactory;
import com.escapex.contract.Solvable;
import com.escapex.exception.RoomLoadException;
import com.escapex.models.Difficulty;
import com.escapex.models.Room;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RoomLoader {
    private final PuzzleFactory puzzleFactory;

    public RoomLoader(PuzzleFactory puzzleFactory) {
        this.puzzleFactory = Objects.requireNonNull(puzzleFactory);
    }

    public List<Room> loadAll(List<String> fileNames) throws RoomLoadException {
        List<Room> rooms = new ArrayList<>();
        for (String fileName : fileNames) {
            rooms.add(load(fileName));
        }
        return rooms;
    }

    public Room load(String fileName) throws RoomLoadException {
        String path = "/rooms/" + fileName;
        // getResourceAsStream (not new File(...)) so it still works when the game is packaged as a .jar
        try (InputStream in = RoomLoader.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new RoomLoadException("Room file not found: " + path, null);
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                return toRoom(json);
            }
        } catch (IOException | RuntimeException e) {
            // RuntimeException covers malformed JSON, missing fields and unknown difficulty values
            throw new RoomLoadException("Could not load " + path + ": " + e.getMessage(), e);
        }
    }

    private Room toRoom(JsonObject json) {
        List<Solvable> puzzles = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray("puzzles")) {
            puzzles.add(puzzleFactory.create(element.getAsJsonObject()));
        }
        return new Room(
                json.get("id").getAsString(),
                json.get("order").getAsInt(),
                json.get("title").getAsString(),
                json.get("story").getAsString(),
                Difficulty.valueOf(json.get("difficulty").getAsString()),
                json.get("timeLimitSeconds").getAsInt(),
                puzzles);
    }
}