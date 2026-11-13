package com.nitan.agenticai.util;

import java.util.Random;

public class ExecutionGap {
    public void executeWithGap() {
        Random random = new Random();
        int gapMillis = random.nextInt(1000, 3000);
        try {
            Thread.sleep(gapMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Execution was interrupted", e);
        }
    }
}
