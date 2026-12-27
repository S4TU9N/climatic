package com.example.climatic;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;

public class ClimateDataProvider
    implements ICapabilitySerializable<CompoundTag>
{

    private final ClimateData data = new ClimateData();
    private final LazyOptional<ClimateData> optional = LazyOptional.of(
        () -> data
    );

    @Override
    public <T> LazyOptional<T> getCapability(
        Capability<T> capability,
        Direction side
    ) {
        return Climatic.CLIMATE_DATA.orEmpty(capability, optional);
    }

    @Override
    public CompoundTag serializeNBT() {
        return data.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        data.deserializeNBT(tag);
    }

    public void invalidate() {
        System.out.println("[Climatic] Capability invalidated");
        optional.invalidate();
    }
}
