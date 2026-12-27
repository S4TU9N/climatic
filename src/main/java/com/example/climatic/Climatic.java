package com.example.climatic;

import com.example.climatic.client.MoistureParticleHandler;
import com.example.climatic.client.MoistureParticleHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod(Climatic.MOD_ID)
public class Climatic {

    public static final String MOD_ID = "climatic";

    private static final String PROTOCOL_VERSION = "2";

    public static final SimpleChannel NETWORK =
        NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
        );

    public static final Capability<ClimateData> CLIMATE_DATA =
        CapabilityManager.get(new CapabilityToken<>() {});

    private static void registerPackets() {
        NETWORK.registerMessage(
            0,
            SyncClimateDataPacket.class,
            SyncClimateDataPacket::encode,
            SyncClimateDataPacket::decode,
            SyncClimateDataPacket::handle
        );
    }

    public static void syncPlayer(ServerPlayer player) {
        player
            .getCapability(CLIMATE_DATA)
            .ifPresent(data ->
                NETWORK.send(
                    PacketDistributor.TRACKING_ENTITY_AND_SELF.with(
                        () -> player
                    ),
                    new SyncClimateDataPacket(
                        player.getId(),
                        data.getBodyTemperature(),
                        data.getMoisture()
                    )
                )
            );
    }

    public Climatic() {
        registerPackets();

        ClimateDataEvents events = new ClimateDataEvents();

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener(events::registerCapabilities);

        ModLoadingContext.get().registerConfig(
            ModConfig.Type.COMMON,
            ClimaticConfig.SPEC // use your actual existing field name
        );

        MinecraftForge.EVENT_BUS.register(events);
        MinecraftForge.EVENT_BUS.register(new ClimateCommands());
        MinecraftForge.EVENT_BUS.register(new ClimateTooltipEvents());

        DistExecutor.unsafeRunWhenOn(
            Dist.CLIENT,
            () -> () ->
                MinecraftForge.EVENT_BUS.register(new MoistureParticleHandler())
        );
    }
}
