
package com.escapex.puzzles;

/**
 * Stores the result of a player's puzzle attempt.
 *
 * This class is immutable, meaning its values cannot
 * be changed after the object has been created.
 */
public final class PuzzleResult {

    private final PuzzleStatus status;
    private final int attemptsRemaining;
    private final String message;

    /**
     * Creates a result for a puzzle attempt.
     */
    public PuzzleResult(PuzzleStatus status,
                        int attemptsRemaining,
                        String message) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Puzzle status cannot be null."
            );
        }

        if (attemptsRemaining < 0) {
            throw new IllegalArgumentException(
                    "Remaining attempts cannot be negative."
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Result message cannot be empty."
            );
        }

        this.status = status;
        this.attemptsRemaining = attemptsRemaining;
        this.message = message;
    }

    public PuzzleStatus getStatus() {
        return status;
    }

    public int getAttemptsRemaining() {
        return attemptsRemaining;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSolved() {
        return status == PuzzleStatus.SOLVED;
    }

    public boolean isFailed() {
        return status == PuzzleStatus.FAILED;
    }
}
