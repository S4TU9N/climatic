package com.example.climatic;

import net.minecraft.nbt.CompoundTag;

public class ClimateData {

    private EnvironmentData environmentData;

    public EnvironmentData getEnvironmentData() {
        return environmentData;
    }

    public void setEnvironmentData(EnvironmentData environmentData) {
        this.environmentData = environmentData;
    }

    private float bodyTemperature = 50.0f;
    private float moisture = 0.0f;

    public float getBodyTemperature() {
        return bodyTemperature;
    }

    public void setBodyTemperature(float temperature) {
        bodyTemperature = clamp(temperature);
    }

    public void changeBodyTemperature(float amount) {
        setBodyTemperature(bodyTemperature + amount);
    }

    public float getMoisture() {
        return moisture;
    }

    public void setMoisture(float moisture) {
        this.moisture = clamp(moisture);
    }

    public void changeMoisture(float amount) {
        setMoisture(moisture + amount);
    }

    private float clamp(float value) {
        return Math.max(0.0f, Math.min(100.0f, value));
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("BodyTemperature", bodyTemperature);
        tag.putFloat("Moisture", moisture);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        setBodyTemperature(tag.getFloat("BodyTemperature"));
        setMoisture(tag.getFloat("Moisture"));
    }
}
