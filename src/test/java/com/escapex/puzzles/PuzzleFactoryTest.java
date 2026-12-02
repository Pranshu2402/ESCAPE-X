
package com.escapex.puzzles;

import com.escapex.puzzles.types.RiddlePuzzle;
import com.escapex.puzzles.types.CodeLockPuzzle;
import com.escapex.puzzles.types.SequencePuzzle;
import com.escapex.puzzles.types.LogicPuzzle;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PuzzleFactoryTest {

    @Test
    void testCreateRiddlePuzzle() {

        Puzzle puzzle = PuzzleFactory.createRiddlePuzzle(
                "R001",
                "The Silent Witness",
                "I speak without a mouth.",
                PuzzleDifficulty.EASY,
                "Echo"
        );

        assertInstanceOf(RiddlePuzzle.class, puzzle);
        assertEquals("R001", puzzle.getPuzzleId());
        assertEquals(PuzzleDifficulty.EASY, puzzle.getDifficulty());

        PuzzleResult result = puzzle.submitAnswer("Echo");

        assertTrue(result.isSolved());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testCreateCodeLockPuzzle() {

        Puzzle puzzle = PuzzleFactory.createCodeLockPuzzle(
                "C001",
                "The Vault Lock",
                "Enter the four-digit combination.",
                PuzzleDifficulty.MEDIUM,
                "0427"
        );

        assertInstanceOf(CodeLockPuzzle.class, puzzle);
        assertEquals("C001", puzzle.getPuzzleId());
        assertEquals(PuzzleDifficulty.MEDIUM, puzzle.getDifficulty());

        PuzzleResult result = puzzle.submitAnswer("0427");

        assertTrue(result.isSolved());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testCreateSequencePuzzle() {

        Puzzle puzzle = PuzzleFactory.createSequencePuzzle(
                "S001",
                "The Color Sequence",
                "Enter the colors in the correct order.",
                PuzzleDifficulty.EASY,
                List.of("Red", "Blue", "Green")
        );

        assertInstanceOf(SequencePuzzle.class, puzzle);
        assertEquals("S001", puzzle.getPuzzleId());
        assertEquals(PuzzleDifficulty.EASY, puzzle.getDifficulty());

        PuzzleResult result =
                puzzle.submitAnswer("Red, Blue, Green");

        assertTrue(result.isSolved());
        assertTrue(puzzle.isSolved());
    }

    @Test
    void testCreateLogicPuzzle() {

        Puzzle puzzle = PuzzleFactory.createLogicPuzzle(
                "L001",
                "The Three Suspects",
                "Determine who had access to the vault.",
                PuzzleDifficulty.HARD,
                Set.of("Alex", "Maya")
        );

        assertInstanceOf(LogicPuzzle.class, puzzle);
        assertEquals("L001", puzzle.getPuzzleId());
        assertEquals(PuzzleDifficulty.HARD, puzzle.getDifficulty());

        PuzzleResult result = puzzle.submitAnswer("Maya");

        assertTrue(result.isSolved());
        assertTrue(puzzle.isSolved());
    }
}