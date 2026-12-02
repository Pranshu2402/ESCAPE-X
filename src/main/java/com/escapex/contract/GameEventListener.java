package com.escapex.contract;

import com.escapex.engine.GameEvent;

@FunctionalInterface
public interface GameEventListener {
    void onEvent(GameEvent event);
}