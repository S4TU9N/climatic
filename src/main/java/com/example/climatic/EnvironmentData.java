package com.example.climatic;

public record EnvironmentData(
    float biomeTemperature,
    String dimensionId,
    int altitude,
    long dayTime,
    boolean raining,
    boolean thundering,
    boolean snowing,
    boolean canSeeSky,
    float thermalSourceModifier,
    boolean inWater,
    ShelterData shelter
) {}
