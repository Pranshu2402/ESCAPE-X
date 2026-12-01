package com.escapex.engine;

public sealed interface GameEvent {
    record StateChanged(GameState from, GameState to) implements GameEvent {}
    record RoomEntered(int playerId, String roomId) implements GameEvent {}
    record PuzzleSolved(int playerId, String roomId, String puzzleId) implements GameEvent {}
    record WrongAnswer(int playerId, String roomId, String puzzleId) implements GameEvent {}
    record RoomCompleted(int playerId, String roomId) implements GameEvent {}
    record RoomFailed(int playerId, String roomId) implements GameEvent {}
    record TimerTick(int remainingSeconds) implements GameEvent {}
    record HintUsed(int playerId, String roomId, String puzzleId) implements GameEvent {}
    record ScoreChanged(int score) implements GameEvent {}
}