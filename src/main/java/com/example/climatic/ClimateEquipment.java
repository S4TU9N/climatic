package com.example.climatic;

import com.example.climatic.api.ClimateEquipmentRegistry;
import com.example.climatic.api.ClimateProperties;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.fml.ModList;

public class ClimateEquipment {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD,
        EquipmentSlot.CHEST,
        EquipmentSlot.LEGS,
        EquipmentSlot.FEET,
    };

    public static ClimateProperties getItemProperties(ItemStack stack) {
        ClimateProperties properties = ClimateEquipmentRegistry.get(
            stack.getItem()
        );

        int fireProtectionLevel = EnchantmentHelper.getItemEnchantmentLevel(
            Enchantments.FIRE_PROTECTION,
            stack
        );

        return new ClimateProperties(
            properties.coldProtection(),
            properties.heatProtection() + fireProtectionLevel * 0.10f,
            properties.waterproof()
        );
    }

    public static ClimateProperties getProperties(Player player) {
        float coldProtection = 0.0f;
        float heatProtection = 0.0f;
        boolean waterproof = false;

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            ClimateProperties properties = getItemProperties(stack);

            coldProtection += properties.coldProtection();
            heatProtection += properties.heatProtection();
            waterproof |= properties.waterproof();
        }

        if (ModList.get().isLoaded("curios")) {
            ClimateProperties curios = CuriosClimateIntegration.getProperties(
                player
            );

            coldProtection += curios.coldProtection();
            heatProtection += curios.heatProtection();
            waterproof |= curios.waterproof();
        }

        return new ClimateProperties(
            coldProtection,
            heatProtection,
            waterproof
        );
    }
}
