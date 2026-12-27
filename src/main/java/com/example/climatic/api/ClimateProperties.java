package com.example.climatic.api;

public record ClimateProperties(
    float coldProtection,
    float heatProtection,
    boolean waterproof
) {
    public ClimateProperties {
        coldProtection = clamp(coldProtection);
        heatProtection = clamp(heatProtection);
    }

    private static float clamp(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}
