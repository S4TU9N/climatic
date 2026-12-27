package com.example.climatic;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class EnvironmentSampler {

    private record ThermalSource(float strength, float radius) {}

    private static boolean isLit(BlockState state) {
        return state
            .getProperties()
            .stream()
            .filter(property -> property.getName().equals("lit"))
            .anyMatch(property ->
                Boolean.TRUE.equals(state.getValue(property))
            );
    }

    private static ThermalSource getThermalSource(BlockState state) {
        if (state.is(ClimaticTags.VERY_HOT_HEAT_SOURCES)) {
            return new ThermalSource(40.0f, 8.0f);
        }

        if (state.is(ClimaticTags.HOT_HEAT_SOURCES)) {
            if (isLit(state)) {
                return new ThermalSource(18.0f, 6.0f);
            }
        }

        if (state.is(ClimaticTags.WARM_HEAT_SOURCES)) {
            if (!state.hasProperty(BlockStateProperties.LIT) || isLit(state)) {
                return new ThermalSource(3.0f, 4.0f);
            }
        }

        if (state.is(ClimaticTags.AMBIENT_HEAT_SOURCES)) {
            return new ThermalSource(1.0f, 4.0f);
        }

        if (state.is(ClimaticTags.MILD_COLD_SOURCES)) {
            return new ThermalSource(-2.0f, 4.0f);
        }

        if (state.is(ClimaticTags.COLD_SOURCES)) {
            return new ThermalSource(-5.0f, 5.0f);
        }

        if (state.is(ClimaticTags.VERY_COLD_SOURCES)) {
            return new ThermalSource(-10.0f, 6.0f);
        }

        if (state.is(ClimaticTags.EXTREME_COLD_SOURCES)) {
            return new ThermalSource(-15.0f, 8.0f);
        }

        return null;
    }

    public static EnvironmentData sample(ServerPlayer player) {
        Level level = player.level();
        BlockPos position = player.blockPosition();

        var biome = level.getBiome(position).value();

        float biomeTemperature = biome.getBaseTemperature();
        String dimensionId = level.dimension().location().toString();

        int altitude = position.getY();
        long dayTime = level.getDayTime() % 24000L;

        boolean raining = level.isRainingAt(position);
        boolean thundering = level.isThundering();

        boolean inWater = player.isInWater();

        ShelterData shelter = ShelterSampler.sample(player);

        boolean snowing =
            raining &&
            biome.getPrecipitationAt(position) == Biome.Precipitation.SNOW;

        boolean canSeeSky = level.canSeeSky(position);

        float thermalSourceModifier = getNearbyThermalSource(player);

        return new EnvironmentData(
            biomeTemperature,
            dimensionId,
            altitude,
            dayTime,
            raining,
            thundering,
            snowing,
            canSeeSky,
            thermalSourceModifier,
            inWater,
            shelter
        );
    }

    private static float getNearbyThermalSource(ServerPlayer player) {
        Level level = player.level();
        BlockPos origin = player.blockPosition();

        float strongestModifier = 0.0f;

        int radius = 8;

        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    double distanceSquared = x * x + y * y + z * z;

                    if (distanceSquared > radius * radius) {
                        continue;
                    }

                    mutablePos.set(
                        origin.getX() + x,
                        origin.getY() + y,
                        origin.getZ() + z
                    );

                    if (!level.hasChunkAt(mutablePos)) {
                        continue;
                    }

                    BlockState state = level.getBlockState(mutablePos);

                    ThermalSource source = getThermalSource(state);

                    if (source == null) {
                        continue;
                    }

                    double distance = Math.sqrt(distanceSquared);

                    if (distance >= source.radius()) {
                        continue;
                    }

                    float contribution =
                        source.strength() *
                        (1.0f - (float) (distance / source.radius()));

                    if (Math.abs(contribution) > Math.abs(strongestModifier)) {
                        strongestModifier = contribution;
                    }
                }
            }
        }

        return strongestModifier;
    }
}
