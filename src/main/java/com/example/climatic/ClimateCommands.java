package com.example.climatic;

import com.example.climatic.api.ClimateProperties;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClimateCommands {

    private static final SimpleCommandExceptionType INVALID_STAT =
        new SimpleCommandExceptionType(
            new LiteralMessage("Invalid stat. Use temperature or moisture.")
        );

    private void validateStat(
        String stat
    ) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!stat.equals("temperature") && !stat.equals("moisture")) {
            throw INVALID_STAT.create();
        }
    }

    @SubscribeEvent
    public void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher =
            event.getDispatcher();

        dispatcher.register(
            Commands.literal("climatic")
                .requires(source -> source.hasPermission(2))

                .then(
                    Commands.literal("get").then(
                        Commands.argument("stat", StringArgumentType.word())
                            .executes(context ->
                                get(
                                    context.getSource(),
                                    StringArgumentType.getString(
                                        context,
                                        "stat"
                                    ),
                                    List.of(
                                        context
                                            .getSource()
                                            .getPlayerOrException()
                                    )
                                )
                            )
                            .then(
                                Commands.argument(
                                    "targets",
                                    EntityArgument.players()
                                ).executes(context ->
                                    get(
                                        context.getSource(),
                                        StringArgumentType.getString(
                                            context,
                                            "stat"
                                        ),
                                        EntityArgument.getPlayers(
                                            context,
                                            "targets"
                                        )
                                    )
                                )
                            )
                    )
                )

                .then(
                    Commands.literal("set").then(
                        Commands.argument(
                            "stat",
                            StringArgumentType.word()
                        ).then(
                            Commands.argument(
                                "value",
                                FloatArgumentType.floatArg()
                            )
                                .executes(context ->
                                    set(
                                        context.getSource(),
                                        StringArgumentType.getString(
                                            context,
                                            "stat"
                                        ),
                                        FloatArgumentType.getFloat(
                                            context,
                                            "value"
                                        ),
                                        List.of(
                                            context
                                                .getSource()
                                                .getPlayerOrException()
                                        )
                                    )
                                )
                                .then(
                                    Commands.argument(
                                        "targets",
                                        EntityArgument.players()
                                    ).executes(context ->
                                        set(
                                            context.getSource(),
                                            StringArgumentType.getString(
                                                context,
                                                "stat"
                                            ),
                                            FloatArgumentType.getFloat(
                                                context,
                                                "value"
                                            ),
                                            EntityArgument.getPlayers(
                                                context,
                                                "targets"
                                            )
                                        )
                                    )
                                )
                        )
                    )
                )

                .then(
                    Commands.literal("add").then(
                        Commands.argument(
                            "stat",
                            StringArgumentType.word()
                        ).then(
                            Commands.argument(
                                "value",
                                FloatArgumentType.floatArg()
                            )
                                .executes(context ->
                                    add(
                                        context.getSource(),
                                        StringArgumentType.getString(
                                            context,
                                            "stat"
                                        ),
                                        FloatArgumentType.getFloat(
                                            context,
                                            "value"
                                        ),
                                        List.of(
                                            context
                                                .getSource()
                                                .getPlayerOrException()
                                        )
                                    )
                                )
                                .then(
                                    Commands.argument(
                                        "targets",
                                        EntityArgument.players()
                                    ).executes(context ->
                                        add(
                                            context.getSource(),
                                            StringArgumentType.getString(
                                                context,
                                                "stat"
                                            ),
                                            FloatArgumentType.getFloat(
                                                context,
                                                "value"
                                            ),
                                            EntityArgument.getPlayers(
                                                context,
                                                "targets"
                                            )
                                        )
                                    )
                                )
                        )
                    )
                )

                .then(
                    Commands.literal("reset")
                        .executes(context ->
                            reset(
                                context.getSource(),
                                List.of(
                                    context.getSource().getPlayerOrException()
                                )
                            )
                        )
                        .then(
                            Commands.argument(
                                "targets",
                                EntityArgument.players()
                            ).executes(context ->
                                reset(
                                    context.getSource(),
                                    EntityArgument.getPlayers(
                                        context,
                                        "targets"
                                    )
                                )
                            )
                        )
                )

                .then(
                    Commands.literal("environment")
                        .executes(context ->
                            showEnvironment(
                                context.getSource(),
                                List.of(
                                    context.getSource().getPlayerOrException()
                                )
                            )
                        )
                        .then(
                            Commands.argument(
                                "targets",
                                EntityArgument.players()
                            ).executes(context ->
                                showEnvironment(
                                    context.getSource(),
                                    EntityArgument.getPlayers(
                                        context,
                                        "targets"
                                    )
                                )
                            )
                        )
                )
        );
    }

    private int get(
        CommandSourceStack source,
        String stat,
        Collection<ServerPlayer> targets
    ) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        validateStat(stat);
        for (ServerPlayer player : targets) {
            var capability = player.getCapability(Climatic.CLIMATE_DATA);

            if (capability.isPresent()) {
                capability.ifPresent(data -> {
                    float value = stat.equals("temperature")
                        ? data.getBodyTemperature()
                        : data.getMoisture();

                    source.sendSuccess(
                        () ->
                            Component.literal(
                                player.getName().getString() +
                                    "'s " +
                                    stat +
                                    ": " +
                                    value
                            ),
                        false
                    );
                });
            } else {
                source.sendFailure(
                    Component.literal(
                        "Could not access climate data for " +
                            player.getName().getString()
                    )
                );
            }
        }

        return targets.size();
    }

    private int set(
        CommandSourceStack source,
        String stat,
        float value,
        Collection<ServerPlayer> targets
    ) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        validateStat(stat);
        for (ServerPlayer player : targets) {
            player.getCapability(Climatic.CLIMATE_DATA).ifPresent(data -> {
                switch (stat) {
                    case "temperature" -> data.setBodyTemperature(value);
                    case "moisture" -> data.setMoisture(value);
                }

                Climatic.syncPlayer(player);

                source.sendSuccess(
                    () ->
                        Component.literal(
                            "Set " +
                                player.getName().getString() +
                                "'s " +
                                stat +
                                " to " +
                                value
                        ),
                    false
                );
            });
        }

        return targets.size();
    }

    private int add(
        CommandSourceStack source,
        String stat,
        float value,
        Collection<ServerPlayer> targets
    ) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        validateStat(stat);
        for (ServerPlayer player : targets) {
            player.getCapability(Climatic.CLIMATE_DATA).ifPresent(data -> {
                switch (stat) {
                    case "temperature" -> data.changeBodyTemperature(value);
                    case "moisture" -> data.changeMoisture(value);
                }

                Climatic.syncPlayer(player);

                source.sendSuccess(
                    () ->
                        Component.literal(
                            "Added " +
                                value +
                                " to " +
                                player.getName().getString() +
                                "'s " +
                                stat
                        ),
                    false
                );
            });
        }

        return targets.size();
    }

    private int reset(
        CommandSourceStack source,
        Collection<ServerPlayer> targets
    ) {
        for (ServerPlayer player : targets) {
            player.getCapability(Climatic.CLIMATE_DATA).ifPresent(data -> {
                data.setBodyTemperature(50.0f);
                data.setMoisture(0.0f);

                source.sendSuccess(
                    () ->
                        Component.literal(
                            "Reset climate data for " +
                                player.getName().getString()
                        ),
                    false
                );
            });
        }

        return targets.size();
    }

    private int showEnvironment(
        CommandSourceStack source,
        Collection<ServerPlayer> targets
    ) {
        for (ServerPlayer player : targets) {
            player.getCapability(Climatic.CLIMATE_DATA).ifPresent(data -> {
                EnvironmentData environment = data.getEnvironmentData();

                if (environment == null) {
                    source.sendFailure(
                        Component.literal(
                            player.getName().getString() +
                                " has no environment sample yet."
                        )
                    );
                    return;
                }

                float dimensionModifier =
                    ClimateCalculations.getDimensionModifier(
                        environment.dimensionId()
                    );

                float altitudeModifier =
                    ClimateCalculations.getAltitudeModifier(environment);

                float weatherModifier = ClimateCalculations.getWeatherModifier(
                    environment
                );

                float sunlightModifier =
                    ClimateCalculations.getSunlightModifier(environment);

                float environmentalTemperature =
                    ClimateCalculations.getEnvironmentalTemperature(
                        environment
                    );

                ShelterData shelter = environment.shelter();

                float enclosureFactor = 1.0f - shelter.enclosure() * 0.35f;

                float insulationFactor = 1.0f - shelter.insulation() * 0.35f;
                ClimateProperties properties = ClimateEquipment.getProperties(
                    player
                );

                ClimateCalculations.MoistureRates moisture =
                    ClimateCalculations.getMoistureRates(
                        environment,
                        properties
                    );

                float coldLimit = ClimateCalculations.getColdLimit(properties);
                float heatLimit = ClimateCalculations.getHeatLimit(properties);

                float protectedTemperature =
                    ClimateCalculations.applyEquipmentProtection(
                        environmentalTemperature,
                        properties
                    );

                String output =
                    "========== CLIMATIC ENVIRONMENT ==========\n" +
                    "PLAYER\n" +
                    "  Dimension: " +
                    environment.dimensionId() +
                    "\n" +
                    "  Position: " +
                    player.blockPosition() +
                    "\n" +
                    "  Time: " +
                    environment.dayTime() +
                    "\n" +
                    "\nENVIRONMENT\n" +
                    "  Biome temperature: " +
                    environment.biomeTemperature() +
                    "\n" +
                    "  Dimension modifier: " +
                    dimensionModifier +
                    "\n" +
                    "  Altitude modifier: " +
                    altitudeModifier +
                    "\n" +
                    "  Weather modifier: " +
                    weatherModifier +
                    "\n" +
                    "  Sunlight modifier: " +
                    sunlightModifier +
                    "\n" +
                    "  Heat source modifier: " +
                    environment.thermalSourceModifier() +
                    "\n" +
                    "  ----------------------------------------\n" +
                    "  Environmental temperature: " +
                    environmentalTemperature +
                    "\n" +
                    "\nWEATHER AND EXPOSURE\n" +
                    "  Raining: " +
                    environment.raining() +
                    "\n" +
                    "  Thundering: " +
                    environment.thundering() +
                    "\n" +
                    "  Snowing: " +
                    environment.snowing() +
                    "\n" +
                    "  Can see sky: " +
                    environment.canSeeSky() +
                    "\n" +
                    "  In water: " +
                    environment.inWater() +
                    "\n" +
                    "\nSHELTER\n" +
                    "  Enclosure: " +
                    shelter.enclosure() +
                    "\n" +
                    "  Insulation: " +
                    shelter.insulation() +
                    "\n" +
                    "  Enclosure factor: " +
                    enclosureFactor +
                    "\n" +
                    "  Insulation factor: " +
                    insulationFactor +
                    "\n" +
                    "\nTEMPERATURE\n" +
                    "  Body temperature: " +
                    data.getBodyTemperature() +
                    "\n" +
                    "  Environmental temperature: " +
                    environmentalTemperature +
                    "\n" +
                    "  Temperature difference: " +
                    (environmentalTemperature - data.getBodyTemperature()) +
                    "\n" +
                    "  Transfer rate: " +
                    ClimateCalculations.getHeatTransferRate() +
                    "\n" +
                    "  Actual transfer multiplier: " +
                    ClimateCalculations.getHeatTransferRate() *
                        enclosureFactor *
                        insulationFactor +
                    "\n" +
                    "\nMOISTURE\n" +
                    "  Current moisture: " +
                    data.getMoisture() +
                    "\n" +
                    "  Wetting rate: +" +
                    moisture.wetting() +
                    "/tick\n" +
                    "  Base drying: -" +
                    moisture.baseDrying() +
                    "/tick\n" +
                    "  Sunlight drying: -" +
                    moisture.sunlightDrying() +
                    "/tick\n" +
                    "  Heat drying: -" +
                    moisture.heatDrying() +
                    "/tick\n\n" +
                    "\nEQUIPMENT\n" +
                    "  Cold protection: " +
                    properties.coldProtection() +
                    "\n" +
                    "  Heat protection: " +
                    properties.heatProtection() +
                    "\n" +
                    "  Waterproof: " +
                    properties.waterproof() +
                    "\n" +
                    "  Cold limit: " +
                    coldLimit +
                    "\n" +
                    "  Heat limit: " +
                    heatLimit +
                    "\n" +
                    "  Protected environmental temperature: " +
                    protectedTemperature +
                    "\n" +
                    "  ----------------------------------------\n" +
                    "  Net change: " +
                    moisture.netChange() +
                    "/tick\n" +
                    "\nSAMPLING\n" +
                    "  Sample interval: " +
                    ClimaticConfig.CLIMATE_SAMPLE_INTERVAL.get() +
                    " ticks\n" +
                    "==========================================";

                source.sendSuccess(
                    () ->
                        Component.literal(
                            player.getName().getString() + "\n" + output
                        ),
                    false
                );
            });
        }

        return targets.size();
    }
}
