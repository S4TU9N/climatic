package com.example.climatic;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ClimaticTags {

    public static final TagKey<Block> INSULATION_POOR = create(
        "insulation/poor"
    );

    public static final TagKey<Block> INSULATION_AVERAGE = create(
        "insulation/average"
    );

    public static final TagKey<Block> INSULATION_GOOD = create(
        "insulation/good"
    );

    public static final TagKey<Block> INSULATION_EXCELLENT = create(
        "insulation/excellent"
    );

    public static final TagKey<Block> SHELTER_EXCLUDED = create(
        "shelter_excluded"
    );

    public static final TagKey<Block> VERY_HOT_HEAT_SOURCES = create(
        "heat_sources/very_hot"
    );

    public static final TagKey<Block> HOT_HEAT_SOURCES = create(
        "heat_sources/hot"
    );

    public static final TagKey<Block> WARM_HEAT_SOURCES = create(
        "heat_sources/warm"
    );

    public static final TagKey<Block> AMBIENT_HEAT_SOURCES = create(
        "heat_sources/ambient"
    );

    public static final TagKey<Block> MILD_COLD_SOURCES = create(
        "cold_sources/mild"
    );

    public static final TagKey<Block> COLD_SOURCES = create(
        "cold_sources/cold"
    );

    public static final TagKey<Block> VERY_COLD_SOURCES = create(
        "cold_sources/very_cold"
    );

    public static final TagKey<Block> EXTREME_COLD_SOURCES = create(
        "cold_sources/extreme"
    );

    private static TagKey<Block> create(String name) {
        return TagKey.create(
            Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(Climatic.MOD_ID, name)
        );
    }
}
