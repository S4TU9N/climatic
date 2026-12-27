package com.example.climatic.api;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class ClimateEquipmentRegistry {

    private static final Map<Item, ClimateProperties> PROPERTIES =
        new HashMap<>();

    public static void register(Item item, ClimateProperties properties) {
        PROPERTIES.put(item, properties);
    }

    public static ClimateProperties get(Item item) {
        return PROPERTIES.getOrDefault(
            item,
            new ClimateProperties(0.0f, 0.0f, false)
        );
    }

    static {
        ClimateProperties leather = new ClimateProperties(0.1f, 0.0f, false);
        ClimateProperties netherite = new ClimateProperties(0.0f, 0.25f, false);

        register(Items.LEATHER_HELMET, leather);
        register(Items.LEATHER_CHESTPLATE, leather);
        register(Items.LEATHER_BOOTS, leather);
        register(Items.LEATHER_LEGGINGS, leather);

        register(Items.NETHERITE_HELMET, netherite);
        register(Items.NETHERITE_CHESTPLATE, netherite);
        register(Items.NETHERITE_BOOTS, netherite);
        register(Items.NETHERITE_LEGGINGS, netherite);
    }
}
