package com.example.climatic;

import com.example.climatic.api.ClimateProperties;

public class ClimateCalculations {

    private static final float HEAT_TRANSFER_RATE = 0.01f;

    private static final float ALTITUDE_TEMPERATURE_RATE = 0.1f;
    private static final int SEA_LEVEL = 63;

    private static final float RAIN_MOISTURE_RATE = 0.025f;
    private static final float SNOW_MOISTURE_RATE = 0.0125f;
    private static final float WATER_MOISTURE_RATE = 0.5f;

    private static final float BASE_DRYING_RATE = 0.002f;
    private static final float SUNLIGHT_DRYING_RATE = 0.015f;
    private static final float HEAT_DRYING_RATE = 0.0125f;

    public static float getAltitudeModifier(EnvironmentData environment) {
        if (!environment.dimensionId().equals("minecraft:overworld")) {
            return 0.0f;
        }

        return (SEA_LEVEL - environment.altitude()) * ALTITUDE_TEMPERATURE_RATE;
    }

    public static float getDimensionModifier(String dimensionId) {
        return switch (dimensionId) {
            case "minecraft:overworld" -> ClimaticConfig.OVERWORLD_TEMPERATURE_MODIFIER.get().floatValue();
            case "minecraft:the_nether" -> ClimaticConfig.NETHER_TEMPERATURE_MODIFIER.get().floatValue();
            case "minecraft:the_end" -> ClimaticConfig.END_TEMPERATURE_MODIFIER.get().floatValue();
            default -> 0.0f;
        };
    }

    public static void updateMoisture(
        ClimateData data,
        EnvironmentData environment,
        ClimateProperties properties
    ) {
        float wettingRate = 0.0f;

        if (!properties.waterproof()) {
            if (environment.inWater()) {
                wettingRate = WATER_MOISTURE_RATE;
            } else if (environment.snowing()) {
                wettingRate = SNOW_MOISTURE_RATE;
            } else if (environment.raining()) {
                wettingRate = RAIN_MOISTURE_RATE;
            }
        }

        float dryingRate = 0.0f;

        if (!environment.inWater()) {
            dryingRate = BASE_DRYING_RATE;
            dryingRate += environment.canSeeSky()
                ? getSunlightModifier(environment) * SUNLIGHT_DRYING_RATE
                : 0.0f;
            dryingRate +=
                Math.max(0.0f, environment.thermalSourceModifier()) *
                HEAT_DRYING_RATE;
        }

        data.changeMoisture(wettingRate - dryingRate);
    }

    public static float getWeatherModifier(EnvironmentData environment) {
        if (environment.snowing()) {
            return -5.0f;
        }

        if (environment.thundering() && environment.raining()) {
            return -6.0f;
        }

        if (environment.raining()) {
            return -3.0f;
        }

        return 0.0f;
    }

    public static float getSunlightModifier(EnvironmentData environment) {
        if (!environment.canSeeSky()) {
            return 0.0f;
        }

        if (environment.raining() || environment.thundering()) {
            return 0.0f;
        }

        long time = environment.dayTime();

        if (time < 0 || time >= 12000) {
            return 0.0f;
        }

        float sunlight = (float) Math.sin((Math.PI * time) / 12000.0);

        return sunlight * 3.0f;
    }

    public static float getEnvironmentalTemperature(
        EnvironmentData environment
    ) {
        float biomeTemperature = environment.biomeTemperature();

        float normalizedTemperature =
            10.0f + ((biomeTemperature + 0.7f) / 2.7f) * 80.0f;

        float dimensionModifier = getDimensionModifier(
            environment.dimensionId()
        );

        float altitudeModifier = getAltitudeModifier(environment);

        float nighttimeModifier = getNighttimeModifier(environment);

        float shelterProtection =
            environment.shelter().insulation() * 0.55f +
            environment.shelter().enclosure() * 0.25f;

        shelterProtection = Math.min(1.0f, shelterProtection);

        float shelterTemperatureModifier = 10.0f * shelterProtection;

        altitudeModifier *= 1.0f - shelterProtection;

        float weatherModifier = getWeatherModifier(environment);
        float sunlightModifier = getSunlightModifier(environment);
        float thermalSourceModifier = environment.thermalSourceModifier();

        float ambientTemperature = Math.max(
            0.0f,
            normalizedTemperature +
                dimensionModifier +
                altitudeModifier +
                weatherModifier +
                sunlightModifier +
                nighttimeModifier
        );

        return clamp(
            ambientTemperature +
                thermalSourceModifier +
                shelterTemperatureModifier
        );
    }

    private static float clamp(float value) {
        return Math.max(0.0f, Math.min(100.0f, value));
    }

    public record MoistureRates(
        float wetting,
        float baseDrying,
        float sunlightDrying,
        float heatDrying
    ) {
        public float netChange() {
            return wetting - baseDrying - sunlightDrying - heatDrying;
        }
    }

    public static float getHeatTransferRate() {
        return HEAT_TRANSFER_RATE;
    }

    public static MoistureRates getMoistureRates(
        EnvironmentData environment,
        ClimateProperties properties
    ) {
        float wetting = 0.0f;

        if (!properties.waterproof()) {
            if (environment.inWater()) {
                wetting = WATER_MOISTURE_RATE;
            } else if (environment.snowing()) {
                wetting = SNOW_MOISTURE_RATE;
            } else if (environment.raining()) {
                wetting = RAIN_MOISTURE_RATE;
            }
        }
        float baseDrying = 0.0f;
        float sunlightDrying = 0.0f;
        float heatDrying = 0.0f;

        if (!environment.inWater()) {
            baseDrying = BASE_DRYING_RATE;

            if (environment.canSeeSky()) {
                sunlightDrying =
                    getSunlightModifier(environment) * SUNLIGHT_DRYING_RATE;
            }

            heatDrying =
                Math.max(0.0f, environment.thermalSourceModifier()) *
                HEAT_DRYING_RATE;
        }

        return new MoistureRates(
            wetting,
            baseDrying,
            sunlightDrying,
            heatDrying
        );
    }

    public static float applyEquipmentProtection(
        float temperature,
        ClimateProperties properties
    ) {
        if (temperature < 40.0f) {
            temperature += (40.0f - temperature) * properties.coldProtection();
        }

        if (temperature > 60.0f) {
            temperature -= (temperature - 60.0f) * properties.heatProtection();
        }

        return temperature;
    }

    public static float getColdLimit(ClimateProperties properties) {
        return 40.0f * properties.coldProtection();
    }

    public static float getHeatLimit(ClimateProperties properties) {
        return 100.0f - 40.0f * properties.heatProtection();
    }

    public static float getNighttimeModifier(EnvironmentData environment) {
        if (!environment.dimensionId().equals("minecraft:overworld")) {
            return 0.0f;
        }

        long time = environment.dayTime();

        if (time < 12000 || time >= 24000) {
            return 0.0f;
        }

        float nightProgress = (float) Math.sin(
            (Math.PI * (time - 12000)) / 12000.0
        );

        return -35.0f * nightProgress;
    }

    public static void updateBodyTemperature(
        ClimateData data,
        EnvironmentData environment,
        ClimateProperties properties
    ) {
        float environmentalTemperature = applyEquipmentProtection(
            getEnvironmentalTemperature(environment),
            properties
        );

        float difference = environmentalTemperature - data.getBodyTemperature();

        float enclosureFactor =
            1.0f - environment.shelter().enclosure() * 0.35f;

        float insulationFactor =
            1.0f - environment.shelter().insulation() * 0.35f;

        data.changeBodyTemperature(
            difference * HEAT_TRANSFER_RATE * enclosureFactor * insulationFactor
        );
    }
}
