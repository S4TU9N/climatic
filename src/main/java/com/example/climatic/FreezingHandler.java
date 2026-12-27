package com.example.climatic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

public class FreezingHandler {

    private static final float FREEZING_START = 30.0f;
    private static final float FREEZING_DAMAGE_THRESHOLD = 10.0f;
    private static final float FREEZING_CURVE_POWER = 1.22f;

    private static final float VANILLA_DECAY = 2.0f;
    private static final int DAMAGE_INTERVAL = 40;
    private static final float FREEZE_DAMAGE = 1.0f;
    private static final String PROGRESS_REMAINDER =
        "climatic_freezing_remainder";

    public static void apply(ServerPlayer player, float temperature) {
        if (!player.canFreeze()) return;

        boolean inPowderSnow = player
            .level()
            .getBlockState(player.blockPosition())
            .is(Blocks.POWDER_SNOW);

        if (inPowderSnow) return;

        int frozenTicks = player.getTicksFrozen();
        int maximum = player.getTicksRequiredToFreeze();

        if (temperature >= FREEZING_START) {
            player.getPersistentData().putFloat(PROGRESS_REMAINDER, 0.0f);
        } else {
            float coldness = Math.max(
                0.0f,
                Math.min(1.0f, (FREEZING_START - temperature) / 20.0f)
            );

            int temperatureLimit = Math.round(
                maximum * (float) Math.pow(coldness, FREEZING_CURVE_POWER)
            );

            if (frozenTicks < temperatureLimit) {
                float progressRate =
                    0.2f + 0.8f * (float) Math.pow(coldness, 1.5f);

                float remainder = player
                    .getPersistentData()
                    .getFloat(PROGRESS_REMAINDER);
                float accumulated = remainder + VANILLA_DECAY + progressRate;

                int increase = (int) accumulated;

                player
                    .getPersistentData()
                    .putFloat(PROGRESS_REMAINDER, accumulated - increase);

                player.setTicksFrozen(
                    Math.min(temperatureLimit, frozenTicks + increase)
                );
            } else {
                player.getPersistentData().putFloat(PROGRESS_REMAINDER, 0.0f);
            }
        }

        if (
            temperature < FREEZING_DAMAGE_THRESHOLD &&
            player.getTicksFrozen() >= maximum &&
            player.tickCount % DAMAGE_INTERVAL == 0
        ) {
            player.hurt(player.damageSources().freeze(), FREEZE_DAMAGE);
        }
    }
}
