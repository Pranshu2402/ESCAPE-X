
package com.escapex.puzzles;

import com.escapex.puzzles.types.RiddlePuzzle;
import com.escapex.puzzles.types.CodeLockPuzzle;
import com.escapex.puzzles.types.SequencePuzzle;
import com.escapex.puzzles.types.LogicPuzzle;

import java.util.List;
import java.util.Set;

/**
 * Factory class responsible for creating
 * different types of puzzles in ESCAPE-X.
 */
public final class PuzzleFactory {

    /**
     * Private constructor prevents object creation.
     */
    private PuzzleFactory() {
    }

    /**
     * Creates a riddle puzzle.
     */
    public static Puzzle createRiddlePuzzle(
            String puzzleId,
            String title,
            String description,
            PuzzleDifficulty difficulty,
            String correctAnswer) {

        return new RiddlePuzzle(
                puzzleId,
                title,
                description,
                difficulty,
                correctAnswer
        );
    }

    /**
     * Creates a numeric code lock puzzle.
     */
    public static Puzzle createCodeLockPuzzle(
            String puzzleId,
            String title,
            String description,
            PuzzleDifficulty difficulty,
            String correctCode) {

        return new CodeLockPuzzle(
                puzzleId,
                title,
                description,
                difficulty,
                correctCode
        );
    }

    /**
     * Creates a sequence puzzle.
     */
    public static Puzzle createSequencePuzzle(
            String puzzleId,
            String title,
            String description,
            PuzzleDifficulty difficulty,
            List<String> correctSequence) {

        return new SequencePuzzle(
                puzzleId,
                title,
                description,
                difficulty,
                correctSequence
        );
    }

    /**
     * Creates a logic puzzle.
     */
    public static Puzzle createLogicPuzzle(
            String puzzleId,
            String title,
            String description,
            PuzzleDifficulty difficulty,
            Set<String> acceptedAnswers) {

        return new LogicPuzzle(
                puzzleId,
                title,
                description,
                difficulty,
                acceptedAnswers
        );
    }
}
