package com.example.climatic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ShelterSampler {

    private static final int WALL_SEARCH_DISTANCE = 6;
    private static final int ROOF_SEARCH_DISTANCE = 16;

    private static final int[] HORIZONTAL_OFFSETS = { -1, 0, 1 };
    private static final int[] VERTICAL_OFFSETS = { 0, 1, 2 };

    private static final int SAMPLES_PER_DIRECTION = 9;
    private static final int ROOF_SAMPLES = 9;

    private static final float MAX_ROOF_ENCLOSURE = 0.35f;

    public static ShelterData sample(ServerPlayer player) {
        Level level = player.level();
        BlockPos origin = player.blockPosition();

        float wallEnclosure = 0.0f;
        float wallInsulation = 0.0f;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Direction perpendicular = direction.getClockWise();

            for (int horizontalOffset : HORIZONTAL_OFFSETS) {
                for (int verticalOffset : VERTICAL_OFFSETS) {
                    for (
                        int distance = 1;
                        distance <= WALL_SEARCH_DISTANCE;
                        distance++
                    ) {
                        BlockPos wallPos = origin
                            .relative(direction, distance)
                            .relative(perpendicular, horizontalOffset)
                            .above(verticalOffset);

                        if (!level.hasChunkAt(wallPos)) continue;

                        BlockState wall = level.getBlockState(wallPos);

                        if (!isShelterBlock(wall)) continue;

                        float distanceFactor = 1.0f - (distance - 1) / 6.0f;

                        float sampleWeight =
                            distanceFactor / (4.0f * SAMPLES_PER_DIRECTION);

                        wallEnclosure += sampleWeight;
                        wallInsulation += getInsulation(wall) * sampleWeight;

                        break;
                    }
                }
            }
        }

        float roofCoverage = 0.0f;
        float roofInsulation = 0.0f;
        int coveredSamples = 0;

        for (int x : HORIZONTAL_OFFSETS) {
            for (int z : HORIZONTAL_OFFSETS) {
                BlockPos samplePos = origin.offset(x, 1, z);

                if (!level.hasChunkAt(samplePos)) continue;
                if (level.canSeeSky(samplePos)) continue;

                roofCoverage += 1.0f / ROOF_SAMPLES;
                coveredSamples++;

                for (
                    int distance = 1;
                    distance <= ROOF_SEARCH_DISTANCE;
                    distance++
                ) {
                    BlockPos roofPos = samplePos.above(distance);

                    if (!level.hasChunkAt(roofPos)) break;

                    BlockState roof = level.getBlockState(roofPos);

                    if (!isShelterBlock(roof)) continue;

                    roofInsulation += getInsulation(roof);
                    break;
                }
            }
        }

        if (coveredSamples > 0) {
            roofInsulation /= coveredSamples;
        }

        float enclosure =
            1.0f -
            (1.0f - wallEnclosure) * (1.0f - roofCoverage * MAX_ROOF_ENCLOSURE);

        float insulation = wallInsulation;

        if (roofCoverage > 0.0f) {
            insulation =
                (wallInsulation + roofInsulation * roofCoverage) /
                (1.0f + roofCoverage);
        }

        return new ShelterData(
            enclosure,
            insulation,
            roofCoverage,
            roofCoverage,
            roofCoverage
        );
    }

    private static boolean isShelterBlock(BlockState state) {
        return !state.isAir() && !state.is(ClimaticTags.SHELTER_EXCLUDED);
    }

    private static float getInsulation(BlockState state) {
        if (state.is(ClimaticTags.INSULATION_EXCELLENT)) return 1.0f;
        if (state.is(ClimaticTags.INSULATION_GOOD)) return 0.8f;
        if (state.is(ClimaticTags.INSULATION_AVERAGE)) return 0.5f;
        if (state.is(ClimaticTags.INSULATION_POOR)) return 0.2f;

        return 0.0f;
    }
}
