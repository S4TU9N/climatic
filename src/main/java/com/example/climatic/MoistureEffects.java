package com.example.climatic;

public class MoistureEffects {

    private static final float PENALTY_START = 25.0f;
    private static final float MAX_MOISTURE = 100.0f;
    private static final float MAX_MOVEMENT_PENALTY = 0.20f;

    public static float getMovementPenalty(float moisture) {
        float wetness = Math.max(
            0.0f,
            Math.min(
                1.0f,
                (moisture - PENALTY_START) / (MAX_MOISTURE - PENALTY_START)
            )
        );

        return wetness * MAX_MOVEMENT_PENALTY;
    }
}
