package com.example.climatic.client;

import com.example.climatic.Climatic;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class MoistureParticleHandler {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null) return;

        for (Player player : minecraft.level.players()) {
            if (player.distanceToSqr(minecraft.player) > 32 * 32) continue;

            player.getCapability(Climatic.CLIMATE_DATA).ifPresent(data -> {
                float moisture = data.getMoisture();

                if (moisture < 25.0f) return;

                float chance = ((moisture - 25.0f) / 75.0f) * 0.15f;

                if (player.getRandom().nextFloat() >= chance) return;

                double x =
                    player.getX() +
                    (player.getRandom().nextDouble() - 0.5) *
                        player.getBbWidth();

                double y =
                    player.getY() +
                    player.getRandom().nextDouble() * player.getBbHeight();

                double z =
                    player.getZ() +
                    (player.getRandom().nextDouble() - 0.5) *
                        player.getBbWidth();

                minecraft.level.addParticle(
                    ParticleTypes.DRIPPING_WATER,
                    x,
                    y,
                    z,
                    0.0,
                    -0.35,
                    0.0
                );
            });
        }
    }
}
