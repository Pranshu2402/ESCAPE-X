
package com.escapex.puzzles.types;

import com.escapex.puzzles.PuzzleDifficulty;
import com.escapex.puzzles.PuzzleResult;
import com.escapex.puzzles.PuzzleStatus;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SequencePuzzleTest {

    private SequencePuzzle createPuzzle() {
        return new SequencePuzzle(
                "S001",
                "The Color Sequence",
                "Enter the colors in the correct order.",
                PuzzleDifficulty.EASY,
                List.of("Red", "Blue", "Green")
        );
    }

    @Test
    void testCorrectSequence() {

        SequencePuzzle puzzle = createPuzzle();

        PuzzleResult result =
                puzzle.submitAnswer("Red, Blue, Green");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
        assertEquals(5, puzzle.getAttemptsRemaining());
    }

    @Test
    void testSequenceIgnoresCaseAndExtraWhitespace() {

        SequencePuzzle puzzle = createPuzzle();

        PuzzleResult result =
                puzzle.submitAnswer("  red ,   BLUE, green  ");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testIncorrectSequenceOrder() {

        SequencePuzzle puzzle = createPuzzle();

        PuzzleResult result =
                puzzle.submitAnswer("Green, Blue, Red");

        assertEquals(PuzzleStatus.IN_PROGRESS, result.getStatus());
        assertEquals(4, puzzle.getAttemptsRemaining());
        assertFalse(puzzle.isSolved());
    }

    @Test
    void testMissingOrExtraSequenceElements() {

        SequencePuzzle puzzle = createPuzzle();

        PuzzleResult firstResult =
                puzzle.submitAnswer("Red, Blue");

        assertEquals(PuzzleStatus.IN_PROGRESS,
                firstResult.getStatus());

        assertEquals(4, puzzle.getAttemptsRemaining());

        PuzzleResult secondResult =
                puzzle.submitAnswer("Red, Blue, Green, Yellow");

        assertEquals(PuzzleStatus.IN_PROGRESS,
                secondResult.getStatus());

        assertEquals(3, puzzle.getAttemptsRemaining());
    }

    @Test
    void testBlankAnswerDoesNotDecreaseAttempts() {

        SequencePuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("   ");

        assertEquals(PuzzleStatus.NOT_STARTED, result.getStatus());
        assertEquals(5, puzzle.getAttemptsRemaining());
    }

    @Test
    void testInvalidSequenceConstructorArguments() {

        assertThrows(IllegalArgumentException.class,
                () -> new SequencePuzzle(
                        "S001",
                        "Test",
                        "Description",
                        PuzzleDifficulty.EASY,
                        null
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new SequencePuzzle(
                        "S001",
                        "Test",
                        "Description",
                        PuzzleDifficulty.EASY,
                        List.of()
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new SequencePuzzle(
                        "S001",
                        "Test",
                        "Description",
                        PuzzleDifficulty.EASY,
                        Arrays.asList("Red", null)
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new SequencePuzzle(
                        "S001",
                        "Test",
                        "Description",
                        PuzzleDifficulty.EASY,
                        List.of("Red", " ")
                ));
    }

    @Test
    void testOriginalSequenceCannotBeModifiedExternally() {

        List<String> originalSequence =
                new ArrayList<>(List.of("Red", "Blue", "Green"));

        SequencePuzzle puzzle = new SequencePuzzle(
                "S002",
                "Protected Sequence",
                "Enter the original sequence.",
                PuzzleDifficulty.EASY,
                originalSequence
        );

        originalSequence.add("Yellow");

        PuzzleResult result =
                puzzle.submitAnswer("Red, Blue, Green");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
    }
}