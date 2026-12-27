package com.example.climatic;

import com.example.climatic.client.ClientClimateSync;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public class SyncClimateDataPacket {

    private final int entityId;
    private final float temperature;
    private final float moisture;

    public SyncClimateDataPacket(
        int entityId,
        float temperature,
        float moisture
    ) {
        this.entityId = entityId;
        this.temperature = temperature;
        this.moisture = moisture;
    }

    public static void encode(
        SyncClimateDataPacket packet,
        FriendlyByteBuf buffer
    ) {
        buffer.writeInt(packet.entityId);
        buffer.writeFloat(packet.temperature);
        buffer.writeFloat(packet.moisture);
    }

    public static SyncClimateDataPacket decode(FriendlyByteBuf buffer) {
        return new SyncClimateDataPacket(
            buffer.readInt(),
            buffer.readFloat(),
            buffer.readFloat()
        );
    }

    public static void handle(
        SyncClimateDataPacket packet,
        Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> ClientClimateSync.apply(packet)
            )
        );

        context.setPacketHandled(true);
    }

    public int getEntityId() {
        return entityId;
    }

    public float getTemperature() {
        return temperature;
    }

    public float getMoisture() {
        return moisture;
    }
}
