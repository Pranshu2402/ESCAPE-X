package com.escapex.contract;

import com.escapex.exception.InvalidAnswerException;

public interface Solvable {
    String getId();
    boolean attempt(String answer) throws InvalidAnswerException;
    boolean isSolved();
    void reset();
}