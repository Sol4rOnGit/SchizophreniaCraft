package me.hiresh.schizophreniacraft.client;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import me.hiresh.schizophreniacraft.client.director.EventDirector;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

public class SchizophreniacraftCommands {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("schizo")
                    .then(ClientCommandManager.literal("set")
                            .then(ClientCommandManager.argument("phase", IntegerArgumentType.integer(1))
                                    .executes(context -> {
                                        int phase = IntegerArgumentType.getInteger(context, "phase");
                                        EventDirector.setPhase(phase);
                                        context.getSource().sendFeedback(Text.literal("Phase set to " + phase));
                                        return 1;
                                    })
                            )
                    )
            );
        });
    }
}
