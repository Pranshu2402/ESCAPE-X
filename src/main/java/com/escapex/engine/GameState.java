package com.escapex.engine;

import java.util.EnumSet;
import java.util.Set;

public enum GameState {
    MAIN_MENU, ROOM_SELECT, IN_ROOM, PAUSED, ROOM_COMPLETE, ROOM_FAILED, GAME_COMPLETE;

    private Set<GameState> allowedNext;

    static {
        MAIN_MENU.allowedNext     = EnumSet.of(ROOM_SELECT);
        ROOM_SELECT.allowedNext   = EnumSet.of(IN_ROOM, MAIN_MENU);
        IN_ROOM.allowedNext       = EnumSet.of(PAUSED, ROOM_COMPLETE, ROOM_FAILED, GAME_COMPLETE, ROOM_SELECT);
        PAUSED.allowedNext        = EnumSet.of(IN_ROOM, ROOM_SELECT);
        ROOM_COMPLETE.allowedNext = EnumSet.of(ROOM_SELECT);
        ROOM_FAILED.allowedNext   = EnumSet.of(ROOM_SELECT, IN_ROOM);
        GAME_COMPLETE.allowedNext = EnumSet.of(MAIN_MENU);
    }

    public boolean canMoveTo(GameState target) {
        return allowedNext.contains(target);
    }
}