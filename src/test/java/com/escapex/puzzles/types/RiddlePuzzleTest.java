
package com.escapex.puzzles.types;

import com.escapex.puzzles.PuzzleDifficulty;
import com.escapex.puzzles.PuzzleResult;
import com.escapex.puzzles.PuzzleStatus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RiddlePuzzleTest {

    private RiddlePuzzle createPuzzle() {
        return new RiddlePuzzle(
                "R001",
                "The Silent Witness",
                "I speak without a mouth and hear without ears.",
                PuzzleDifficulty.EASY,
                "The Echo"
        );
    }

    @Test
    void testCorrectAnswer() {

        RiddlePuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("The Echo");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
        assertEquals(5, puzzle.getAttemptsRemaining());
    }

    @Test
    void testCaseInsensitiveAnswer() {

        RiddlePuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("the echo");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(result.isSolved());
    }

    @Test
    void testAnswerIgnoresExtraWhitespace() {

        RiddlePuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("  THE    ECHO  ");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testIncorrectAnswer() {

        RiddlePuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("Shadow");

        assertEquals(PuzzleStatus.IN_PROGRESS, result.getStatus());
        assertEquals(4, puzzle.getAttemptsRemaining());
        assertFalse(puzzle.isSolved());
    }

    @Test
    void testNullCorrectAnswerThrowsException() {

        assertThrows(IllegalArgumentException.class,
                () -> new RiddlePuzzle(
                        "R001",
                        "Test Riddle",
                        "Test Description",
                        PuzzleDifficulty.EASY,
                        null
                ));
    }

    @Test
    void testBlankCorrectAnswerThrowsException() {

        assertThrows(IllegalArgumentException.class,
                () -> new RiddlePuzzle(
                        "R001",
                        "Test Riddle",
                        "Test Description",
                        PuzzleDifficulty.EASY,
                        "   "
                ));
    }
}