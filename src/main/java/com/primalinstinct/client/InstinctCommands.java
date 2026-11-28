package com.primalinstinct.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = "primal_instinct", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class InstinctCommands {
    private static final List<String> CATEGORIES = List.of(
            "normal", "urgent", "escalation", "rare", "boss", "absurd",
            "tall", "large", "massive", "colossal", "titanic", "all"
    );

    private InstinctCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("p")
                        .then(Commands.literal("force")
                                .executes(context -> forceCategory(context.getSource(), "normal"))
                                .then(Commands.literal("text")
                                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                                .executes(context -> {
                                                    String message = StringArgumentType.getString(context, "message");
                                                    if (!ClientInstinctController.forceText(message)) {
                                                        context.getSource().sendFailure(Component.literal(
                                                                "No world is active or the phrase is empty."
                                                        ));
                                                        return 0;
                                                    }
                                                    return 1;
                                                })))
                                .then(Commands.argument("category", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(CATEGORIES, builder))
                                        .executes(context -> forceCategory(
                                                context.getSource(),
                                                StringArgumentType.getString(context, "category")
                                        )))
                        )
        );
    }

    private static int forceCategory(CommandSourceStack source, String category) {
        if (!ClientInstinctController.forceThought(category)) {
            source.sendFailure(Component.literal(
                    "No matching thought. Try normal, urgent, escalation, rare, boss, absurd, tall, large, massive, colossal, titanic or all."
            ));
            return 0;
        }
        return 1;
    }
}
