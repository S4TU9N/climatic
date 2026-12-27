package com.example.climatic.client;

import com.example.climatic.Climatic;
import com.example.climatic.SyncClimateDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public class ClientClimateSync {

    public static void apply(SyncClimateDataPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) return;

        Entity entity = minecraft.level.getEntity(packet.getEntityId());

        if (entity == null) return;

        entity.getCapability(Climatic.CLIMATE_DATA).ifPresent(data -> {
            data.setBodyTemperature(packet.getTemperature());
            data.setMoisture(packet.getMoisture());
        });
    }
}
