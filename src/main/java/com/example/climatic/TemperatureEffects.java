package com.example.climatic;

public class TemperatureEffects {

    private static final float COMFORTABLE_MIN = 40.0f;
    private static final float COMFORTABLE_MAX = 60.0f;

    private static final float FREEZING_THRESHOLD = 10.0f;
    private static final float EXTREME_HEAT_THRESHOLD = 90.0f;

    private static final float MAX_SEVERITY_DISTANCE = 30.0f;

    private static final float MAX_MOVEMENT_PENALTY = 0.60f;
    private static final float MAX_ATTACK_SPEED_PENALTY = 0.40f;

    public enum Severity {
        COMFORTABLE,
        MILD,
        MODERATE,
        SEVERE,
        FREEZING,
        EXTREME_HEAT,
    }

    public record Effects(
        Severity severity,
        float movementSpeedPenalty,
        float attackSpeedPenalty
    ) {}

    public static Effects calculate(float temperature) {
        temperature = Math.max(0.0f, Math.min(100.0f, temperature));

        if (temperature < FREEZING_THRESHOLD) {
            return new Effects(
                Severity.FREEZING,
                MAX_MOVEMENT_PENALTY,
                MAX_ATTACK_SPEED_PENALTY
            );
        }

        if (temperature >= EXTREME_HEAT_THRESHOLD) {
            return new Effects(
                Severity.EXTREME_HEAT,
                MAX_MOVEMENT_PENALTY,
                MAX_ATTACK_SPEED_PENALTY
            );
        }

        float distance = 0.0f;

        if (temperature < COMFORTABLE_MIN) {
            distance = COMFORTABLE_MIN - temperature;
        } else if (temperature > COMFORTABLE_MAX) {
            distance = temperature - COMFORTABLE_MAX;
        }

        if (distance == 0.0f) {
            return new Effects(Severity.COMFORTABLE, 0.0f, 0.0f);
        }

        Severity severity;

        if (distance <= 10.0f) {
            severity = Severity.MILD;
        } else if (distance <= 20.0f) {
            severity = Severity.MODERATE;
        } else {
            severity = Severity.SEVERE;
        }

        float intensity = Math.min(1.0f, distance / MAX_SEVERITY_DISTANCE);

        return new Effects(
            severity,
            MAX_MOVEMENT_PENALTY * intensity,
            MAX_ATTACK_SPEED_PENALTY * intensity
        );
    }
}
