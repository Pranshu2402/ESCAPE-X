
package com.escapex.puzzles;

import com.escapex.puzzles.types.RiddlePuzzle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PuzzleTest {

    private Puzzle createPuzzle(PuzzleDifficulty difficulty) {
        return new RiddlePuzzle(
                "P001",
                "Test Riddle",
                "A test puzzle.",
                difficulty,
                "Echo"
        );
    }

    @Test
    void testInitialPuzzleState() {

        Puzzle puzzle = createPuzzle(PuzzleDifficulty.EASY);

        assertEquals("P001", puzzle.getPuzzleId());
        assertEquals("Test Riddle", puzzle.getTitle());
        assertEquals("A test puzzle.", puzzle.getDescription());

        assertEquals(PuzzleStatus.NOT_STARTED, puzzle.getStatus());
        assertEquals(5, puzzle.getAttemptsRemaining());

        assertFalse(puzzle.isSolved());
        assertFalse(puzzle.isFailed());
    }

    @Test
    void testDifficultyAttemptLimits() {

        assertEquals(5,
                createPuzzle(PuzzleDifficulty.EASY)
                        .getAttemptsRemaining());

        assertEquals(3,
                createPuzzle(PuzzleDifficulty.MEDIUM)
                        .getAttemptsRemaining());

        assertEquals(2,
                createPuzzle(PuzzleDifficulty.HARD)
                        .getAttemptsRemaining());
    }

    @Test
    void testCorrectAnswerSolvesPuzzle() {

        Puzzle puzzle = createPuzzle(PuzzleDifficulty.EASY);

        PuzzleResult result = puzzle.submitAnswer("Echo");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertEquals(5, result.getAttemptsRemaining());

        assertTrue(result.isSolved());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testIncorrectAnswerDecreasesAttempts() {

        Puzzle puzzle = createPuzzle(PuzzleDifficulty.EASY);

        PuzzleResult result = puzzle.submitAnswer("Wrong");

        assertEquals(PuzzleStatus.IN_PROGRESS, result.getStatus());
        assertEquals(4, result.getAttemptsRemaining());

        assertEquals(4, puzzle.getAttemptsRemaining());
        assertFalse(puzzle.isSolved());
        assertFalse(puzzle.isFailed());
    }

    @Test
    void testPuzzleFailsWhenAttemptsReachZero() {

        Puzzle puzzle = createPuzzle(PuzzleDifficulty.HARD);

        puzzle.submitAnswer("Wrong");

        PuzzleResult result = puzzle.submitAnswer("Incorrect");

        assertEquals(PuzzleStatus.FAILED, result.getStatus());
        assertEquals(0, result.getAttemptsRemaining());

        assertTrue(result.isFailed());
        assertTrue(puzzle.isFailed());
    }

    @Test
    void testSolvedPuzzleRejectsFurtherSubmissions() {

        Puzzle puzzle = createPuzzle(PuzzleDifficulty.EASY);

        puzzle.submitAnswer("Echo");

        PuzzleResult result = puzzle.submitAnswer("Wrong");

        assertEquals(PuzzleStatus.SOLVED, result.getStatus());
        assertEquals(5, result.getAttemptsRemaining());

        assertTrue(puzzle.isSolved());
    }

    @Test
    void testFailedPuzzleRejectsFurtherSubmissions() {

        Puzzle puzzle = createPuzzle(PuzzleDifficulty.HARD);

        puzzle.submitAnswer("Wrong");
        puzzle.submitAnswer("Incorrect");

        PuzzleResult result = puzzle.submitAnswer("Echo");

        assertEquals(PuzzleStatus.FAILED, result.getStatus());
        assertEquals(0, result.getAttemptsRemaining());

        assertTrue(puzzle.isFailed());
    }

    @Test
    void testEmptyAndNullAnswersDoNotDecreaseAttempts() {

        Puzzle puzzle = createPuzzle(PuzzleDifficulty.EASY);

        PuzzleResult nullResult = puzzle.submitAnswer(null);
        PuzzleResult emptyResult = puzzle.submitAnswer("");
        PuzzleResult blankResult = puzzle.submitAnswer("   ");

        assertEquals(5, nullResult.getAttemptsRemaining());
        assertEquals(5, emptyResult.getAttemptsRemaining());
        assertEquals(5, blankResult.getAttemptsRemaining());

        assertEquals(PuzzleStatus.NOT_STARTED, puzzle.getStatus());
        assertEquals(5, puzzle.getAttemptsRemaining());
    }

    @Test
    void testInvalidConstructorArguments() {

        assertThrows(IllegalArgumentException.class,
                () -> new RiddlePuzzle(
                        "", "Title", "Description",
                        PuzzleDifficulty.EASY, "Answer"
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new RiddlePuzzle(
                        "P001", " ", "Description",
                        PuzzleDifficulty.EASY, "Answer"
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new RiddlePuzzle(
                        "P001", "Title", null,
                        PuzzleDifficulty.EASY, "Answer"
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new RiddlePuzzle(
                        "P001", "Title", "Description",
                        null, "Answer"
                ));
    }
}
