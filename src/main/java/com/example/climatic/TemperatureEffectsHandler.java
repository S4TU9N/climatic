package com.example.climatic;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class TemperatureEffectsHandler {

    private static final UUID MOVEMENT_MODIFIER_ID = UUID.fromString(
        "d15c9b2e-7a41-4f83-9e62-1c5b8a0d3f21"
    );

    private static final UUID ATTACK_SPEED_MODIFIER_ID = UUID.fromString(
        "a82e4c61-3f95-4d07-bb28-6e1f9a5c2043"
    );

    public static void apply(ServerPlayer player, float temperature) {
        TemperatureEffects.Effects effects = TemperatureEffects.calculate(
            temperature
        );

        updateModifier(
            player.getAttribute(Attributes.MOVEMENT_SPEED),
            MOVEMENT_MODIFIER_ID,
            effects.movementSpeedPenalty()
        );

        updateModifier(
            player.getAttribute(Attributes.ATTACK_SPEED),
            ATTACK_SPEED_MODIFIER_ID,
            effects.attackSpeedPenalty()
        );
    }

    private static void updateModifier(
        AttributeInstance attribute,
        UUID id,
        float penalty
    ) {
        if (attribute == null) return;

        AttributeModifier current = attribute.getModifier(id);

        if (penalty <= 0.0f) {
            if (current != null) {
                attribute.removeModifier(id);
            }
            return;
        }

        if (current != null && current.getAmount() == -penalty) return;

        if (current != null) {
            attribute.removeModifier(id);
        }

        attribute.addTransientModifier(
            new AttributeModifier(
                id,
                "climatic temperature penalty",
                -penalty,
                AttributeModifier.Operation.MULTIPLY_TOTAL
            )
        );
    }

    public static void remove(ServerPlayer player) {
        updateModifier(
            player.getAttribute(Attributes.MOVEMENT_SPEED),
            MOVEMENT_MODIFIER_ID,
            0.0f
        );

        updateModifier(
            player.getAttribute(Attributes.ATTACK_SPEED),
            ATTACK_SPEED_MODIFIER_ID,
            0.0f
        );
    }
}
