package com.example.climatic;

import com.example.climatic.api.ClimateProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClimateDataEvents {

    public void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(ClimateData.class);
    }

    @SubscribeEvent
    public void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            System.out.println(
                "[Climatic] Attaching to " +
                    event.getObject().getClass().getSimpleName()
            );

            ClimateDataProvider provider = new ClimateDataProvider();

            event.addCapability(
                new ResourceLocation(Climatic.MOD_ID, "climate_data"),
                provider
            );

            event.addListener(() -> {
                if (
                    !(event.getObject() instanceof ServerPlayer player) ||
                    !player.isChangingDimension()
                ) {
                    provider.invalidate();
                }
            });
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        System.out.println(
            "[Climatic] Player clone event. Was death: " + event.isWasDeath()
        );
        if (event.isWasDeath()) return;

        event.getOriginal().reviveCaps();

        try {
            System.out.println(
                "[Climatic] New player capability present: " +
                    event
                        .getEntity()
                        .getCapability(Climatic.CLIMATE_DATA)
                        .isPresent()
            );
            event
                .getOriginal()
                .getCapability(Climatic.CLIMATE_DATA)
                .ifPresent(oldData ->
                    event
                        .getEntity()
                        .getCapability(Climatic.CLIMATE_DATA)
                        .ifPresent(newData ->
                            newData.deserializeNBT(oldData.serializeNBT())
                        )
                );
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Climatic.syncPlayer(player);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Climatic.syncPlayer(player);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(
        PlayerEvent.PlayerChangedDimensionEvent event
    ) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.reviveCaps();

            System.out.println(
                "[Climatic] Capability present after revival: " +
                    player.getCapability(Climatic.CLIMATE_DATA).isPresent()
            );

            Climatic.syncPlayer(player);
        }
    }

    @SubscribeEvent
    public void onPlayerTickSimulation(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        if (player.tickCount % 20 == 0) {
            Climatic.syncPlayer(player);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        int interval = ClimaticConfig.CLIMATE_SAMPLE_INTERVAL.get();

        if (player.tickCount % interval != 0) return;

        EnvironmentData environment = EnvironmentSampler.sample(player);

        player
            .getCapability(Climatic.CLIMATE_DATA)
            .ifPresent(data -> data.setEnvironmentData(environment));
    }

    @SubscribeEvent
    public void onClimateTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        player.getCapability(Climatic.CLIMATE_DATA).ifPresent(data -> {
            EnvironmentData environment = data.getEnvironmentData();

            if (environment == null) return;

            ClimateProperties properties = ClimateEquipment.getProperties(
                player
            );

            ClimateCalculations.updateBodyTemperature(
                data,
                environment,
                properties
            );
            ClimateCalculations.updateMoisture(data, environment, properties);

            if (player.isCreative() || player.isSpectator()) {
                TemperatureEffectsHandler.remove(player);
                MoistureEffectsHandler.remove(player);
                return;
            }

            TemperatureEffectsHandler.apply(player, data.getBodyTemperature());
            FreezingHandler.apply(player, data.getBodyTemperature());
            ExtremeHeatHandler.apply(player, data.getBodyTemperature());

            MoistureEffectsHandler.apply(player, data.getMoisture());
        });
    }
}
