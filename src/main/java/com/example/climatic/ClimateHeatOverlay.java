package com.example.climatic;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class ClimateHeatOverlay {

    private static final ResourceLocation HEAT_OVERLAY =
        ResourceLocation.fromNamespaceAndPath(
            Climatic.MOD_ID,
            "textures/gui/heat_overlay.png"
        );

    private static float getAlpha(float temperature) {
        return Math.min(
            0.8f,
            Math.max(0.0f, ((temperature - 60.0f) / 30.0f) * 0.8f)
        );
    }

    public static final IGuiOverlay OVERLAY = (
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

        minecraft.player
            .getCapability(Climatic.CLIMATE_DATA)
            .ifPresent(data -> {
                float alpha = getAlpha(data.getBodyTemperature());

                if (alpha <= 0.0f) return;

                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);

                guiGraphics.blit(
                    HEAT_OVERLAY,
                    0,
                    0,
                    screenWidth,
                    screenHeight,
                    0,
                    0,
                    1000,
                    563,
                    1000,
                    563
                );

                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                RenderSystem.disableBlend();
            });
    };
}
