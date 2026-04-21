package me.hiresh.schizophreniacraft;

/*
//Networking
import me.hiresh.schizophreniacraft.network.SchizophreniacraftPacket;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;

public class Common implements ModInitializer {
    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("schizo")
                    .then(CommandManager.literal("set")
                            .then(CommandManager.argument("phase", IntegerArgumentType.integer(1))
                                    .executes(commandContext -> {
                                        int phase = IntegerArgumentType.getInteger(commandContext, "phase");

                                        PacketByteBuf buf = PacketByteBufs.create();
                                        buf.writeInt(phase);

                                        if(commandContext.getSource().getPlayer() != null) {
                                            ServerPlayNetworking.send(commandContext.getSource().getPlayerOrThrow(), buf);
                                        }

                                        commandContext.getSource().sendFeedback(() -> Text.literal("Schizo phase set to " + phase), false);
                                        return 1;
                                    })
                            )
                    )
            )
        })
    }
}
*/