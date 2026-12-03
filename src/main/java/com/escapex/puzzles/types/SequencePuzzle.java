
package com.escapex.puzzles.types;

import com.escapex.puzzles.Puzzle;
import com.escapex.puzzles.PuzzleDifficulty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Represents a sequence-based puzzle in ESCAPE-X.
 *
 * Players must enter the complete correct sequence
 * in the correct order.
 */
public class SequencePuzzle extends Puzzle {

    private final List<String> correctSequence;

    /**
     * Creates a new sequence puzzle.
     */
    public SequencePuzzle(String puzzleId,
                          String title,
                          String description,
                          PuzzleDifficulty difficulty,
                          List<String> correctSequence) {

        super(puzzleId, title, description, difficulty);

        if (correctSequence == null || correctSequence.isEmpty()) {
            throw new IllegalArgumentException(
                    "Correct sequence cannot be empty."
            );
        }

        List<String> normalizedSequence = new ArrayList<>();

        for (String element : correctSequence) {

            if (element == null || element.isBlank()) {
                throw new IllegalArgumentException(
                        "Sequence elements cannot be empty."
                );
            }

            normalizedSequence.add(normalizeElement(element));
        }

        this.correctSequence = List.copyOf(normalizedSequence);
    }

    /**
     * Validates the player's submitted sequence.
     *
     * Elements must be entered in the correct order,
     * separated by commas.
     */
    @Override
    protected boolean isCorrectAnswer(String answer) {

        List<String> submittedSequence = Arrays.stream(
                answer.split(",", -1)
        )
        .map(SequencePuzzle::normalizeElement)
        .toList();

        return correctSequence.equals(submittedSequence);
    }

    /**
     * Normalizes individual sequence elements.
     */
    private static String normalizeElement(String element) {
        return element.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}
