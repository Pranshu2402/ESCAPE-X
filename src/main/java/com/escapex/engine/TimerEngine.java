package com.escapex.engine;

import com.escapex.contract.GameEventListener;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Countdown for the current room, running on its own background thread.
 * Starts when a room is entered, pauses with the game, and calls engine.onTimeUp() at zero.
 */
public class TimerEngine implements GameEventListener {
    private final GameEngine engine;
    private final EventBus events;
    private final ScheduledExecutorService scheduler;   // null in tests: tests call tick() themselves
    private ScheduledFuture<?> ticking;

    private int remainingSeconds;
    private int elapsedSeconds;
    private boolean running;

    public TimerEngine(GameEngine engine, EventBus events) {
        this(engine, events, Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "escape-x-timer");
            thread.setDaemon(true);   // don't keep the app alive after the window closes
            return thread;
        }));
    }

    TimerEngine(GameEngine engine, EventBus events, ScheduledExecutorService scheduler) {
        this.engine = Objects.requireNonNull(engine);
        this.events = Objects.requireNonNull(events);
        this.scheduler = scheduler;
    }

    @Override
    public void onEvent(GameEvent event) {
        // Java 21 pattern matching on the sealed GameEvent interface
        switch (event) {
            case GameEvent.RoomEntered entered ->
                    engine.getCurrentRoom().ifPresent(room -> start(room.getTimeLimitSeconds()));
            case GameEvent.StateChanged changed when changed.to() == GameState.PAUSED -> pause();
            case GameEvent.StateChanged changed
                    when changed.from() == GameState.PAUSED && changed.to() == GameState.IN_ROOM -> resume();
            case GameEvent.StateChanged changed when changed.to() != GameState.IN_ROOM -> stop();
            default -> { }
        }
    }

    public void start(int seconds) {
        synchronized (this) {
            cancelTicking();
            remainingSeconds = seconds;
            elapsedSeconds = 0;
            running = true;
            if (scheduler != null) {
                ticking = scheduler.scheduleAtFixedRate(this::tick, 1, 1, TimeUnit.SECONDS);
            }
        }
        events.publish(new GameEvent.TimerTick(seconds));
    }

    /** One second passes. Called by the background thread every second (or directly by tests). */
    void tick() {
        int remaining;
        boolean timeUp;
        synchronized (this) {
            if (!running) return;
            remainingSeconds--;
            elapsedSeconds++;
            remaining = remainingSeconds;
            timeUp = remainingSeconds <= 0;
            if (timeUp) {
                running = false;
                cancelTicking();
            }
        }
        // Published OUTSIDE our lock, so the timer lock and the engine lock are never held together (no deadlock)
        events.publish(new GameEvent.TimerTick(remaining));
        if (timeUp) {
            engine.onTimeUp();
        }
    }

    public synchronized void pause()  { running = false; }
    public synchronized void resume() { if (remainingSeconds > 0) running = true; }

    public synchronized void stop() {
        running = false;
        cancelTicking();
    }

    public synchronized int getRemainingSeconds() { return remainingSeconds; }
    public synchronized int getElapsedSeconds()   { return elapsedSeconds; }

    /** Call when the application closes. */
    public void shutdown() {
        stop();
        if (scheduler != null) scheduler.shutdownNow();
    }

    private void cancelTicking() {
        if (ticking != null) {
            ticking.cancel(false);
            ticking = null;
        }
    }
}