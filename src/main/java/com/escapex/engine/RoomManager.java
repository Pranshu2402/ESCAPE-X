package com.escapex.engine;

import com.escapex.exception.RoomLockedException;
import com.escapex.models.Room;
import com.escapex.models.RoomStatus;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RoomManager {
    /** Saved instead of a room id once every room is finished. */
    public static final String ALL_COMPLETED = "ALL_COMPLETED";

    private final Map<String, Room> rooms = new LinkedHashMap<>();

    public void register(Room room) {
        if (rooms.containsKey(room.getId())) {
            throw new IllegalArgumentException("Duplicate room id: " + room.getId());
        }
        rooms.put(room.getId(), room);
    }

    /** Rooms before the saved room are completed, the saved room is unlocked, later rooms are locked. */
    public void applyProgress(Optional<String> savedRoomId) {
        List<Room> ordered = all();
        if (ordered.isEmpty()) return;

        int currentOrder;
        if (savedRoomId.isEmpty()) {
            currentOrder = ordered.get(0).getOrder();              // new player: room 1
        } else if (ALL_COMPLETED.equals(savedRoomId.get())) {
            currentOrder = Integer.MAX_VALUE;                       // finished the game
        } else {
            currentOrder = get(savedRoomId.get()).getOrder();
        }

        for (Room room : ordered) {
            if (room.getOrder() < currentOrder) room.markCompleted();
            else if (room.getOrder() == currentOrder) room.unlock();
            else room.lock();
        }
    }

    public Room get(String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) throw new IllegalArgumentException("No room with id: " + roomId);
        return room;
    }

    public Room open(String roomId) throws RoomLockedException {
        Room room = get(roomId);
        if (room.getStatus() == RoomStatus.LOCKED) throw new RoomLockedException(roomId);
        return room;
    }

    public void complete(String roomId) {
        get(roomId).markCompleted();
        // Only unlock the next room if no unfinished room is open
        // (so replaying an old room can't skip ahead).
        boolean unfinishedRoomOpen = all().stream()
                .anyMatch(r -> r.getStatus() == RoomStatus.UNLOCKED);
        if (!unfinishedRoomOpen) {
            all().stream()
                 .filter(r -> r.getStatus() == RoomStatus.LOCKED)
                 .findFirst()
                 .ifPresent(Room::unlock);
        }
    }

    /** What to save in GameProgress.currentRoom: the first unfinished room, or ALL_COMPLETED. */
    public String progressMarker() {
        return all().stream()
                .filter(r -> r.getStatus() != RoomStatus.COMPLETED)
                .map(Room::getId)
                .findFirst()
                .orElse(ALL_COMPLETED);
    }

    public boolean allCompleted() {
        return !rooms.isEmpty()
                && all().stream().allMatch(r -> r.getStatus() == RoomStatus.COMPLETED);
    }

    /** Rooms sorted by order number (1..5). */
    public List<Room> all() {
        return rooms.values().stream()
                .sorted(Comparator.comparingInt(Room::getOrder))
                .toList();
    }
}