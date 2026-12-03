
package com.escapex.puzzles;

/**
 * Represents the difficulty levels of ESCAPE-X puzzles.
 */
public enum PuzzleDifficulty {

    EASY(5),
    MEDIUM(3),
    HARD(2);

    private final int maxAttempts;

    PuzzleDifficulty(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }
}
