package com.escapex.engine;

import com.escapex.contract.ProgressRepository;
import com.escapex.contract.Solvable;
import com.escapex.exception.InvalidAnswerException;
import com.escapex.exception.InvalidStateTransitionException;
import com.escapex.exception.RoomLockedException;
import com.escapex.models.Room;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Facade: the single entry point the UI talks to.
 * Methods are synchronized because the timer thread calls onTimeUp()
 * while the UI thread calls the others.
 */
public class GameEngine {
    private final RoomManager rooms;
    private final ProgressRepository progress;
    private final EventBus events;

    private GameState state = GameState.MAIN_MENU;
    private Room currentRoom;
    private int playerId = -1;

    public GameEngine(RoomManager rooms, ProgressRepository progress, EventBus events) {
        this.rooms = Objects.requireNonNull(rooms);
        this.progress = Objects.requireNonNull(progress);
        this.events = Objects.requireNonNull(events);
    }

    public synchronized void startSession(int playerId) {
        this.playerId = playerId;
        rooms.applyProgress(progress.loadCurrentRoom(playerId));
        moveTo(GameState.ROOM_SELECT);
    }

    public synchronized void enterRoom(String roomId) throws RoomLockedException {
        checkCanMoveTo(GameState.IN_ROOM);
        Room room = rooms.open(roomId);
        room.reset();
        currentRoom = room;
        moveTo(GameState.IN_ROOM);
        events.publish(new GameEvent.RoomEntered(playerId, roomId));
    }

    public synchronized boolean submitAnswer(String puzzleId, String answer) throws InvalidAnswerException {
        requireState(GameState.IN_ROOM);
        Solvable puzzle = currentRoom.findPuzzle(puzzleId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown puzzle: " + puzzleId));
        if (puzzle.isSolved()) return true;

        boolean correct = puzzle.attempt(answer);
        if (correct) {
            events.publish(new GameEvent.PuzzleSolved(playerId, currentRoom.getId(), puzzleId));
        } else {
            events.publish(new GameEvent.WrongAnswer(playerId, currentRoom.getId(), puzzleId));
        }
        if (correct && currentRoom.allPuzzlesSolved()) {
            completeCurrentRoom();
        }
        return correct;
    }

    /** Called by the timer when the countdown reaches zero. */
    public synchronized void onTimeUp() {
        if (state != GameState.IN_ROOM) return;   // paused or already finished: ignore
        moveTo(GameState.ROOM_FAILED);
        events.publish(new GameEvent.RoomFailed(playerId, currentRoom.getId()));
    }

    public synchronized void pause() {
        requireState(GameState.IN_ROOM);
        moveTo(GameState.PAUSED);
    }

    public synchronized void resume() {
        requireState(GameState.PAUSED);
        moveTo(GameState.IN_ROOM);
    }

    public synchronized void exitRoom() {
        moveTo(GameState.ROOM_SELECT);
        currentRoom = null;
    }

    public synchronized void returnToMainMenu() {
        moveTo(GameState.MAIN_MENU);
        playerId = -1;
    }

    public synchronized GameState getState()            { return state; }
    public synchronized Optional<Room> getCurrentRoom() { return Optional.ofNullable(currentRoom); }
    public synchronized List<Room> getRooms()           { return rooms.all(); }
    public synchronized int getPlayerId()               { return playerId; }

    private void completeCurrentRoom() {
        rooms.complete(currentRoom.getId());
        progress.saveCurrentRoom(playerId, rooms.progressMarker());
        events.publish(new GameEvent.RoomCompleted(playerId, currentRoom.getId()));
        moveTo(rooms.allCompleted() ? GameState.GAME_COMPLETE : GameState.ROOM_COMPLETE);
    }

    private void moveTo(GameState target) {
        checkCanMoveTo(target);
        GameState old = state;
        state = target;
        events.publish(new GameEvent.StateChanged(old, target));
    }

    private void checkCanMoveTo(GameState target) {
        if (!state.canMoveTo(target)) throw new InvalidStateTransitionException(state, target);
    }

    private void requireState(GameState expected) {
        if (state != expected) throw new InvalidStateTransitionException(state, expected);
    }
}