
package com.escapex.puzzles.types;

import com.escapex.puzzles.Puzzle;
import com.escapex.puzzles.PuzzleDifficulty;

/**
 * Represents a numeric combination lock puzzle.
 *
 * Players must enter the correct numeric code
 * to solve the puzzle.
 */
public class CodeLockPuzzle extends Puzzle {

    private final String correctCode;

    /**
     * Creates a new combination lock puzzle.
     */
    public CodeLockPuzzle(String puzzleId,
                          String title,
                          String description,
                          PuzzleDifficulty difficulty,
                          String correctCode) {

        super(puzzleId, title, description, difficulty);

        if (correctCode == null || !correctCode.matches("[0-9]+")) {
            throw new IllegalArgumentException(
                    "Correct code must contain digits only."
            );
        }

        this.correctCode = correctCode;
    }

    /**
     * Validates the player's submitted numeric code.
     */
    @Override
    protected boolean isCorrectAnswer(String answer) {
        return correctCode.equals(answer.trim());
    }
}
