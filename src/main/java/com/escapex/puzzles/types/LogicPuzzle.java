
package com.escapex.puzzles.types;

import com.escapex.puzzles.Puzzle;
import com.escapex.puzzles.PuzzleDifficulty;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Represents a reasoning-based puzzle in ESCAPE-X.
 *
 * Players must provide one of the accepted answers
 * based on the clues presented in the puzzle.
 */
public class LogicPuzzle extends Puzzle {

    private final Set<String> acceptedAnswers;

    /**
     * Creates a new logic puzzle.
     */
    public LogicPuzzle(String puzzleId,
                       String title,
                       String description,
                       PuzzleDifficulty difficulty,
                       Set<String> acceptedAnswers) {

        super(puzzleId, title, description, difficulty);

        if (acceptedAnswers == null || acceptedAnswers.isEmpty()) {
            throw new IllegalArgumentException(
                    "Accepted answers cannot be empty."
            );
        }

        Set<String> normalizedAnswers = new HashSet<>();

        for (String answer : acceptedAnswers) {

            if (answer == null || answer.isBlank()) {
                throw new IllegalArgumentException(
                        "Accepted answers cannot contain empty values."
                );
            }

            normalizedAnswers.add(normalizeAnswer(answer));
        }

        this.acceptedAnswers = Set.copyOf(normalizedAnswers);
    }

    /**
     * Validates the player's logical conclusion.
     */
    @Override
    protected boolean isCorrectAnswer(String answer) {
        return acceptedAnswers.contains(normalizeAnswer(answer));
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
