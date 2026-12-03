package com.escapex.engine;

import com.escapex.contract.GameEventListener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventBus {
    // Thread-safe list: the timer thread can publish while the UI thread subscribes.
    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(GameEventListener listener)   { listeners.add(listener); }
    public void unsubscribe(GameEventListener listener) { listeners.remove(listener); }

    public void publish(GameEvent event) {
        for (GameEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}