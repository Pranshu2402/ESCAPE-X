
package com.escapex.puzzles;

/**
 * Abstract parent class for all ESCAPE-X puzzles.
 *
 * Stores common puzzle information and manages
 * answer submissions, attempts and puzzle status.
 */
public abstract class Puzzle {

    private final String puzzleId;
    private final String title;
    private final String description;
    private final PuzzleDifficulty difficulty;

    private int attemptsRemaining;
    private PuzzleStatus status;

    /**
     * Constructs a new puzzle.
     */
    public Puzzle(String puzzleId,
                  String title,
                  String description,
                  PuzzleDifficulty difficulty) {

        if (puzzleId == null || puzzleId.isBlank()) {
            throw new IllegalArgumentException(
                    "Puzzle ID cannot be empty."
            );
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Puzzle title cannot be empty."
            );
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Puzzle description cannot be empty."
            );
        }

        if (difficulty == null) {
            throw new IllegalArgumentException(
                    "Puzzle difficulty cannot be null."
            );
        }

        this.puzzleId = puzzleId.trim();
        this.title = title.trim();
        this.description = description.trim();
        this.difficulty = difficulty;

        this.attemptsRemaining = difficulty.getMaxAttempts();
        this.status = PuzzleStatus.NOT_STARTED;
    }

    /**
     * Each puzzle type implements its own answer validation.
     */
    protected abstract boolean isCorrectAnswer(String answer);

    /**
     * Processes a player's answer submission.
     */
    public final PuzzleResult submitAnswer(String answer) {

        if (status == PuzzleStatus.SOLVED) {
            return new PuzzleResult(
                    status,
                    attemptsRemaining,
                    "This puzzle has already been solved."
            );
        }

        if (status == PuzzleStatus.FAILED) {
            return new PuzzleResult(
                    status,
                    attemptsRemaining,
                    "No attempts remaining. Puzzle failed."
            );
        }

        if (answer == null || answer.isBlank()) {
            return new PuzzleResult(
                    status,
                    attemptsRemaining,
                    "Please enter an answer."
            );
        }

        boolean correct = isCorrectAnswer(answer.trim());

        if (correct) {
            status = PuzzleStatus.SOLVED;

            return new PuzzleResult(
                    status,
                    attemptsRemaining,
                    "Correct answer! Puzzle solved."
            );
        }

        attemptsRemaining--;

        if (attemptsRemaining == 0) {
            status = PuzzleStatus.FAILED;

            return new PuzzleResult(
                    status,
                    attemptsRemaining,
                    "Incorrect answer. No attempts remaining."
            );
        }

        status = PuzzleStatus.IN_PROGRESS;

        return new PuzzleResult(
                status,
                attemptsRemaining,
                "Incorrect answer. Please try again."
        );
    }

    public String getPuzzleId() {
        return puzzleId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public PuzzleDifficulty getDifficulty() {
        return difficulty;
    }

    public int getAttemptsRemaining() {
        return attemptsRemaining;
    }

    public PuzzleStatus getStatus() {
        return status;
    }

    public boolean isSolved() {
        return status == PuzzleStatus.SOLVED;
    }

    public boolean isFailed() {
        return status == PuzzleStatus.FAILED;
    }
}
