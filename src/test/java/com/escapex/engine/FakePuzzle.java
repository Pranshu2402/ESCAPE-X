package com.escapex.engine;

import com.escapex.contract.Solvable;
import com.escapex.exception.InvalidAnswerException;

public class FakePuzzle implements Solvable {
    private final String id;
    private final String answer;
    private boolean solved;

    public FakePuzzle(String id, String answer) {
        this.id = id;
        this.answer = answer;
    }

    @Override public String getId() { return id; }

    @Override
    public boolean attempt(String guess) throws InvalidAnswerException {
        if (guess == null || guess.isBlank()) throw new InvalidAnswerException("Empty answer");
        solved = answer.equalsIgnoreCase(guess.trim());
        return solved;
    }

    @Override public boolean isSolved() { return solved; }
    @Override public void reset() { solved = false; }
}