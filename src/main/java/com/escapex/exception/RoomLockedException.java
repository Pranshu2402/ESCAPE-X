package com.escapex.exception;

public class RoomLockedException extends Exception {
    private final String roomId;

    public RoomLockedException(String roomId) {
        super("Room is locked: " + roomId);
        this.roomId = roomId;
    }

    public String getRoomId() {
        return roomId;
    }
}