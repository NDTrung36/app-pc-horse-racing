package com.trung.task;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class CrawlExecutionGate {
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition stateChanged = lock.newCondition();
    private volatile CrawlState state = CrawlState.RUNNING;

    public boolean pause() {
        lock.lock();
        try {
            if (state != CrawlState.RUNNING) {
                return false;
            }
            state = CrawlState.PAUSED;
            stateChanged.signalAll();
            return true;
        } finally {
            lock.unlock();
        }
    }

    public boolean resume() {
        lock.lock();
        try {
            if (state != CrawlState.PAUSED) {
                return false;
            }
            state = CrawlState.RUNNING;
            stateChanged.signalAll();
            return true;
        } finally {
            lock.unlock();
        }
    }

    public boolean stop() {
        lock.lock();
        try {
            if (isTerminal(state)) {
                return false;
            }
            state = CrawlState.STOPPED;
            stateChanged.signalAll();
            return true;
        } finally {
            lock.unlock();
        }
    }

    public boolean awaitIfPausedOrStopped() {
        lock.lock();
        try {
            while (state == CrawlState.PAUSED) {
                try {
                    stateChanged.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            return state != CrawlState.STOPPED;
        } finally {
            lock.unlock();
        }
    }

    public boolean isStopRequested() {
        return state == CrawlState.STOPPED;
    }

    public CrawlState getState() {
        return state;
    }

    public void markCompleted() {
        lock.lock();
        try {
            if (state != CrawlState.STOPPED) {
                state = CrawlState.COMPLETED;
            }
            stateChanged.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public void markError() {
        lock.lock();
        try {
            if (state != CrawlState.STOPPED) {
                state = CrawlState.ERROR;
            }
            stateChanged.signalAll();
        } finally {
            lock.unlock();
        }
    }

    private boolean isTerminal(CrawlState value) {
        return value == CrawlState.STOPPED
                || value == CrawlState.COMPLETED
                || value == CrawlState.ERROR;
    }
}
