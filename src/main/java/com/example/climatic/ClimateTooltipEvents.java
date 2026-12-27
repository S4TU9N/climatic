package com.example.climatic;

import com.example.climatic.api.ClimateEquipmentRegistry;
import com.example.climatic.api.ClimateProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClimateTooltipEvents {

    private static final int COLD_COLOR = 0x65D6CF;
    private static final int HEAT_COLOR = 0xE98255;
    private static final int WATERPROOF_COLOR = 0x65A9E8;

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        ClimateProperties properties = ClimateEquipmentRegistry.get(
            event.getItemStack().getItem()
        );

        if (properties.coldProtection() > 0.0f) {
            int percentage = Math.round(properties.coldProtection() * 100);

            event
                .getToolTip()
                .add(
                    Component.literal(
                        "+" + percentage + "% Cold Protection"
                    ).withStyle(style ->
                        style.withColor(TextColor.fromRgb(COLD_COLOR))
                    )
                );
        }

        if (properties.heatProtection() > 0.0f) {
            int percentage = Math.round(properties.heatProtection() * 100);

            event
                .getToolTip()
                .add(
                    Component.literal(
                        "+" + percentage + "% Heat Protection"
                    ).withStyle(style ->
                        style.withColor(TextColor.fromRgb(HEAT_COLOR))
                    )
                );
        }

        if (properties.waterproof()) {
            event
                .getToolTip()
                .add(
                    Component.literal("Waterproof").withStyle(style ->
                        style.withColor(TextColor.fromRgb(WATERPROOF_COLOR))
                    )
                );
        }
    }
}
