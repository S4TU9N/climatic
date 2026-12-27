package com.example.climatic;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Climatic.MOD_ID, value = Dist.CLIENT)
public class ClimateHudCommands {

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("climatic_hud")
                .then(
                    Commands.literal("set").then(
                        Commands.argument(
                            "x",
                            IntegerArgumentType.integer()
                        ).then(
                            Commands.argument(
                                "y",
                                IntegerArgumentType.integer()
                            ).executes(context -> {
                                ClimateHudOverlay.hudX =
                                    IntegerArgumentType.getInteger(
                                        context,
                                        "x"
                                    );
                                ClimateHudOverlay.hudY =
                                    IntegerArgumentType.getInteger(
                                        context,
                                        "y"
                                    );

                                return 1;
                            })
                        )
                    )
                )
                .then(
                    Commands.literal("move").then(
                        Commands.argument(
                            "x",
                            IntegerArgumentType.integer()
                        ).then(
                            Commands.argument(
                                "y",
                                IntegerArgumentType.integer()
                            ).executes(context -> {
                                ClimateHudOverlay.hudX +=
                                    IntegerArgumentType.getInteger(
                                        context,
                                        "x"
                                    );
                                ClimateHudOverlay.hudY +=
                                    IntegerArgumentType.getInteger(
                                        context,
                                        "y"
                                    );

                                return 1;
                            })
                        )
                    )
                )
                .then(
                    Commands.literal("reset").executes(context -> {
                        ClimateHudOverlay.hudX = 0;
                        ClimateHudOverlay.hudY = 0;

                        return 1;
                    })
                )
        );
    }
}
