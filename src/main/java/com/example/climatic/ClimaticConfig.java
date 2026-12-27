package com.example.climatic;

import net.minecraftforge.common.ForgeConfigSpec;

public class ClimaticConfig {

    public static final ForgeConfigSpec.DoubleValue OVERWORLD_TEMPERATURE_MODIFIER;
    public static final ForgeConfigSpec.DoubleValue NETHER_TEMPERATURE_MODIFIER;
    public static final ForgeConfigSpec.DoubleValue END_TEMPERATURE_MODIFIER;

    private static final ForgeConfigSpec.Builder BUILDER =
        new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue CLIMATE_SAMPLE_INTERVAL;

    static {
        BUILDER.push("general");

        CLIMATE_SAMPLE_INTERVAL = BUILDER.comment(
            "Ticks between environmental samples per player."
        ).defineInRange("climateSampleInterval", 20, 1, 1200);

        OVERWORLD_TEMPERATURE_MODIFIER = BUILDER.defineInRange(
            "overworldTemperatureModifier",
            0.0,
            -100.0,
            100.0
        );

        NETHER_TEMPERATURE_MODIFIER = BUILDER.defineInRange(
            "netherTemperatureModifier",
            10.0,
            -100.0,
            100.0
        );

        END_TEMPERATURE_MODIFIER = BUILDER.defineInRange(
            "endTemperatureModifier",
            0.0,
            -100.0,
            100.0
        );

        BUILDER.pop();
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();
}
