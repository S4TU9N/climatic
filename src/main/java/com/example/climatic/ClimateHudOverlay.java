package com.example.climatic;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class ClimateHudOverlay {

    public static int hudX = 418;
    public static int hudY = 408;

    private static final float REFERENCE_WIDTH = 854.0f;
    private static final float REFERENCE_HEIGHT = 480.0f;

    private static final ResourceLocation THERMOMETER =
        ResourceLocation.fromNamespaceAndPath(
            Climatic.MOD_ID,
            "textures/gui/thermometer_spritesheet.png"
        );

    private static int getFrame(float temperature) {
        if (temperature < 10.0f) return 1;
        if (temperature > 90.0f) return 19;

        return 2 + Math.round((temperature - 10.0f) / 5.0f);
    }

    public static final IGuiOverlay HUD = (
        forgeGui,
        guiGraphics,
        partialTick,
        screenWidth,
        screenHeight
    ) -> {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) return;
        if (
            minecraft.player.isCreative() || minecraft.player.isSpectator()
        ) return;

        if (minecraft.player == null) return;

        int x = (screenWidth - 18) / 2;
        int y = screenHeight - 72;

        minecraft.player
            .getCapability(Climatic.CLIMATE_DATA)
            .ifPresent(data -> {
                int frame = getFrame(data.getBodyTemperature());
                int frameX = (frame - 1) * 18;

                guiGraphics.blit(THERMOMETER, x, y, frameX, 0, 18, 36, 342, 36);
            });
    };
}
