package com.escapex.contract;

import com.google.gson.JsonObject;

@FunctionalInterface
public interface PuzzleFactory {
    /** Builds one puzzle from its JSON definition. Throws IllegalArgumentException for an unknown "type". */
    Solvable create(JsonObject definition);
}