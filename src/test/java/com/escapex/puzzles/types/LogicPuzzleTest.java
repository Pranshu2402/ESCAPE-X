
package com.escapex.puzzles.types;

import com.escapex.puzzles.PuzzleDifficulty;
import com.escapex.puzzles.PuzzleResult;
import com.escapex.puzzles.PuzzleStatus;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LogicPuzzleTest {

    private LogicPuzzle createPuzzle() {
        return new LogicPuzzle(
                "L001",
                "The Three Suspects",
                "Determine who had access to the vault.",
                PuzzleDifficulty.HARD,
                Set.of("Alex", "Maya")
        );
    }

    @Test
    void testCorrectAcceptedAnswer() {

        LogicPuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("Alex");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
        assertEquals(2, puzzle.getAttemptsRemaining());
    }

    @Test
    void testAlternativeAcceptedAnswer() {

        LogicPuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("Maya");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testAnswerIgnoresCaseAndExtraWhitespace() {

        LogicPuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("  mAyA  ");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testIncorrectAnswerDecreasesAttempts() {

        LogicPuzzle puzzle = createPuzzle();

        PuzzleResult result = puzzle.submitAnswer("Noah");

        assertEquals(PuzzleStatus.IN_PROGRESS, result.getStatus());
        assertEquals(1, result.getAttemptsRemaining());

        assertEquals(1, puzzle.getAttemptsRemaining());
        assertFalse(puzzle.isSolved());
    }

    @Test
    void testNullAcceptedAnswersThrowsException() {

        assertThrows(IllegalArgumentException.class,
                () -> new LogicPuzzle(
                        "L001",
                        "Test Logic Puzzle",
                        "Test Description",
                        PuzzleDifficulty.HARD,
                        null
                ));
    }

    @Test
    void testEmptyAcceptedAnswersThrowsException() {

        assertThrows(IllegalArgumentException.class,
                () -> new LogicPuzzle(
                        "L001",
                        "Test Logic Puzzle",
                        "Test Description",
                        PuzzleDifficulty.HARD,
                        Set.of()
                ));
    }

    @Test
    void testNullOrBlankAcceptedAnswerThrowsException() {

        assertThrows(IllegalArgumentException.class,
                () -> new LogicPuzzle(
                        "L001",
                        "Test Logic Puzzle",
                        "Test Description",
                        PuzzleDifficulty.HARD,
                        new HashSet<>(Arrays.asList("Alex", null))
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new LogicPuzzle(
                        "L001",
                        "Test Logic Puzzle",
                        "Test Description",
                        PuzzleDifficulty.HARD,
                        Set.of("Alex", " ")
                ));
    }

    @Test
    void testAcceptedAnswersCannotBeModifiedExternally() {

        Set<String> originalAnswers =
                new HashSet<>(Set.of("Alex", "Maya"));

        LogicPuzzle puzzle = new LogicPuzzle(
                "L002",
                "Protected Logic Puzzle",
                "Determine the correct suspect.",
                PuzzleDifficulty.HARD,
                originalAnswers
        );

        originalAnswers.clear();
        originalAnswers.add("Noah");

        PuzzleResult result = puzzle.submitAnswer("Alex");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertTrue(puzzle.isSolved());
    }
}