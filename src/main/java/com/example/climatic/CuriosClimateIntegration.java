package com.example.climatic;

import com.example.climatic.api.ClimateEquipmentRegistry;
import com.example.climatic.api.ClimateProperties;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

public class CuriosClimateIntegration {

    public static ClimateProperties getProperties(Player player) {
        float[] protection = { 0.0f, 0.0f };
        boolean[] waterproof = { false };

        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            for (var slotHandler : inventory.getCurios().values()) {
                for (int i = 0; i < slotHandler.getSlots(); i++) {
                    ItemStack stack = slotHandler.getStacks().getStackInSlot(i);
                    if (stack.isEmpty()) continue;

                    ClimateProperties properties =
                        ClimateEquipment.getItemProperties(stack);

                    protection[0] += properties.coldProtection();
                    protection[1] += properties.heatProtection();
                    waterproof[0] |= properties.waterproof();
                }
            }
        });

        return new ClimateProperties(
            protection[0],
            protection[1],
            waterproof[0]
        );
    }
}
