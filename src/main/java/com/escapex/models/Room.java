package com.escapex.models;

import com.escapex.contract.Solvable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Room {
    private final String id;
    private final int order;
    private final String title;
    private final String story;
    private final Difficulty difficulty;
    private final int timeLimitSeconds;
    private final List<Solvable> puzzles;
    private RoomStatus status = RoomStatus.LOCKED;

    public Room(String id, int order, String title, String story,
                Difficulty difficulty, int timeLimitSeconds, List<Solvable> puzzles) {
        this.id = Objects.requireNonNull(id);
        this.order = order;
        this.title = Objects.requireNonNull(title);
        this.story = story;
        this.difficulty = Objects.requireNonNull(difficulty);
        this.timeLimitSeconds = timeLimitSeconds;
        this.puzzles = List.copyOf(puzzles);
    }

    public Optional<Solvable> findPuzzle(String puzzleId) {
        return puzzles.stream().filter(p -> p.getId().equals(puzzleId)).findFirst();
    }

    public boolean allPuzzlesSolved() {
        return puzzles.stream().allMatch(Solvable::isSolved);
    }

    public void reset() {
        puzzles.forEach(Solvable::reset);
    }

    public void lock()          { status = RoomStatus.LOCKED; }
    public void unlock()        { status = RoomStatus.UNLOCKED; }
    public void markCompleted() { status = RoomStatus.COMPLETED; }

    public String getId()              { return id; }
    public int getOrder()              { return order; }
    public String getTitle()           { return title; }
    public String getStory()           { return story; }
    public Difficulty getDifficulty()  { return difficulty; }
    public int getTimeLimitSeconds()   { return timeLimitSeconds; }
    public List<Solvable> getPuzzles() { return puzzles; }
    public RoomStatus getStatus()      { return status; }
}