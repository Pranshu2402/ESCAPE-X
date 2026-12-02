package com.escapex.engine;

import com.escapex.contract.GameEventListener;
import com.escapex.services.ScoreService;

import java.util.Objects;

/** Keeps the live score for the current session, using Member 5's scoring rules. */
public class ScoreKeeper implements GameEventListener {
    private static final int SECONDS_PER_BONUS_POINT = 10;   // 1 bonus point per 10 seconds left

    private final ScoreService scoreService;
    private final TimerEngine timer;
    private final EventBus events;
    private int score;

    public ScoreKeeper(ScoreService scoreService, TimerEngine timer, EventBus events) {
        this.scoreService = Objects.requireNonNull(scoreService);
        this.timer = Objects.requireNonNull(timer);
        this.events = Objects.requireNonNull(events);
    }

    @Override
    public void onEvent(GameEvent event) {
        int newScore;
        synchronized (this) {
            int before = score;
            switch (event) {
                case GameEvent.PuzzleSolved solved  -> score = scoreService.awardPuzzlePoints(score);
                case GameEvent.WrongAnswer wrong    -> score = scoreService.applyWrongAttemptPenalty(score);
                case GameEvent.HintUsed hint        -> score = scoreService.applyHintPenalty(score);
                case GameEvent.RoomCompleted done   -> score = scoreService.addBonusPoints(
                        score, timer.getRemainingSeconds() / SECONDS_PER_BONUS_POINT);
                default -> { }
            }
            if (score == before) return;   // nothing changed: don't announce
            newScore = score;
        }
        events.publish(new GameEvent.ScoreChanged(newScore));   // outside the lock, like TimerEngine
    }

    public synchronized int getScore() {
        return score;
    }

    /** Used when resuming a saved game. */
    public synchronized void setScore(int score) {
        if (score < 0) throw new IllegalArgumentException("Score cannot be negative");
        this.score = score;
    }
}