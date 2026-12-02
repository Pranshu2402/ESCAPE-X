
package com.escapex.puzzles.types;

import com.escapex.puzzles.Puzzle;
import com.escapex.puzzles.PuzzleDifficulty;

import java.util.Locale;

/**
 * Represents a riddle-based puzzle in ESCAPE-X.
 *
 * Players must enter the correct text answer
 * to solve the riddle.
 */
public class RiddlePuzzle extends Puzzle {

    private final String correctAnswer;

    /**
     * Creates a new riddle puzzle.
     */
    public RiddlePuzzle(String puzzleId,
                        String title,
                        String description,
                        PuzzleDifficulty difficulty,
                        String correctAnswer) {

        super(puzzleId, title, description, difficulty);

        if (correctAnswer == null || correctAnswer.isBlank()) {
            throw new IllegalArgumentException(
                    "Correct answer cannot be empty."
            );
        }

        this.correctAnswer = normalizeAnswer(correctAnswer);
    }

    /**
     * Validates the player's submitted answer.
     *
     * Comparison is case-insensitive and ignores
     * unnecessary spaces.
     */
    @Override
    protected boolean isCorrectAnswer(String answer) {
        return correctAnswer.equals(normalizeAnswer(answer));
    }

    /**
     * Normalizes an answer before comparison.
     */
    private static String normalizeAnswer(String answer) {
        return answer.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}
