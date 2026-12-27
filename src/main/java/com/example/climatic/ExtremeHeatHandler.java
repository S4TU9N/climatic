package com.example.climatic;

import net.minecraft.server.level.ServerPlayer;

public class ExtremeHeatHandler {

    private static final float EXTREME_HEAT_THRESHOLD = 90.0f;

    public static void apply(ServerPlayer player, float temperature) {
        if (temperature >= EXTREME_HEAT_THRESHOLD && !player.isOnFire()) {
            player.setSecondsOnFire(2);
        }
    }
}
