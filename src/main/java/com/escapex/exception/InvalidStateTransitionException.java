package com.escapex.exception;

import com.escapex.engine.GameState;

public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(GameState from, GameState to) {
        super("Cannot go from " + from + " to " + to);
    }
}