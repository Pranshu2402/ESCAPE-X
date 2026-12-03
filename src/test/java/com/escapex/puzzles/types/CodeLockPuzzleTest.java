
package com.escapex.puzzles.types;

import com.escapex.puzzles.PuzzleDifficulty;
import com.escapex.puzzles.PuzzleResult;
import com.escapex.puzzles.PuzzleStatus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CodeLockPuzzleTest {

    private CodeLockPuzzle createPuzzle() {
        return new CodeLockPuzzle(
                "C001",
                "The Vault Lock",
                "Enter the four-digit combination.",
                PuzzleDifficulty.EASY,
                "1234"
        );
    }

    @Test
    void testCorrectNumericCode() {

        CodeLockPuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("1234");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
        assertEquals(5, puzzle.getAttemptsRemaining());
    }

    @Test
    void testLeadingZerosArePreserved() {

        CodeLockPuzzle puzzle = new CodeLockPuzzle(
                "C002",
                "The Hidden Lock",
                "Enter the correct combination.",
                PuzzleDifficulty.EASY,
                "0427"
        );

        PuzzleResult result = puzzle.submitAnswer("0427");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testExtraWhitespaceIsIgnored() {

        CodeLockPuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer(" 1234 ");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testIncorrectCodeDecreasesAttempts() {

        CodeLockPuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("5678");

        assertEquals(PuzzleStatus.IN_PROGRESS, result.getStatus());
        assertEquals(4, result.getAttemptsRemaining());

        assertEquals(4, puzzle.getAttemptsRemaining());
        assertFalse(puzzle.isSolved());
    }

    @Test
    void testNullCorrectCodeThrowsException() {

        assertThrows(IllegalArgumentException.class,
                () -> new CodeLockPuzzle(
                        "C001",
                        "Test Lock",
                        "Test Description",
                        PuzzleDifficulty.EASY,
                        null
                ));
    }

    @Test
    void testNonNumericCodeThrowsException() {

        assertThrows(IllegalArgumentException.class,
                () -> new CodeLockPuzzle(
                        "C001",
                        "Test Lock",
                        "Test Description",
                        PuzzleDifficulty.EASY,
                        "12AB"
                ));
    }

    @Test
    void testEmptyCodeThrowsException() {

        assertThrows(IllegalArgumentException.class,
                () -> new CodeLockPuzzle(
                        "C001",
                        "Test Lock",
                        "Test Description",
                        PuzzleDifficulty.EASY,
                        ""
                ));
    }
}
