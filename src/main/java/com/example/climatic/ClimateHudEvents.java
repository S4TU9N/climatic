package com.example.climatic;

import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
    modid = Climatic.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.MOD,
    value = net.minecraftforge.api.distmarker.Dist.CLIENT
)
public class ClimateHudEvents {

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(
            net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.FOOD_LEVEL.id(),
            "thermometer",
            ClimateHudOverlay.HUD
        );
        event.registerAboveAll("heat_overlay", ClimateHeatOverlay.OVERLAY);
    }
}
