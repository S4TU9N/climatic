package com.example.climatic;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class MoistureEffectsHandler {

    private static final UUID MOVEMENT_MODIFIER_ID = UUID.fromString(
        "b73e9c21-5d84-4a62-9f13-8c2d6e1a5047"
    );

    private static final String MOVEMENT_MODIFIER_NAME =
        "Climatic moisture movement penalty";

    public static void apply(ServerPlayer player, float moisture) {
        float penalty = MoistureEffects.getMovementPenalty(moisture);
        updateModifier(player, penalty);
    }

    public static void remove(ServerPlayer player) {
        updateModifier(player, 0.0f);
    }

    private static void updateModifier(ServerPlayer player, float penalty) {
        AttributeInstance attribute = player.getAttribute(
            Attributes.MOVEMENT_SPEED
        );
        if (attribute == null) return;

        AttributeModifier existing = attribute.getModifier(
            MOVEMENT_MODIFIER_ID
        );

        if (existing != null) {
            if (Math.abs(existing.getAmount() + penalty) < 0.0001f) return;
            attribute.removeModifier(MOVEMENT_MODIFIER_ID);
        }

        if (penalty <= 0.0f) return;

        attribute.addTransientModifier(
            new AttributeModifier(
                MOVEMENT_MODIFIER_ID,
                MOVEMENT_MODIFIER_NAME,
                -penalty,
                AttributeModifier.Operation.MULTIPLY_TOTAL
            )
        );
    }
}
