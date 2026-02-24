package dev.logging4j.currymod.util;

import java.util.ArrayDeque;
import java.util.Deque;

public class FrameCounter {

    private final Deque<Long> frameTimestamps;

    public FrameCounter() {
        frameTimestamps = new ArrayDeque<>();
    }

    public synchronized void recordFrame() {
        long currentTime = System.nanoTime();
        frameTimestamps.addLast(currentTime);

        while (!frameTimestamps.isEmpty() && frameTimestamps.getFirst() < currentTime - 1000000000L) {
            frameTimestamps.removeFirst();
        }
    }

    public synchronized int getFps() {
        return frameTimestamps.size();
    }
}
