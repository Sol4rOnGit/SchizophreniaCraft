package me.hiresh.schizophreniacraft.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import com.mojang.authlib.GameProfile;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;

public class FakeMessages {
    private static final Random RANDOM = new Random();
    private static String[] FALLBACK_SENDERS = {"Herobrine", "Entity303", "Null", "Server", "You"};
    private static String[] MESSAGES = {
            "I am here.",
            "Don't worry.",
            "Come closer.",
            "Don't trust them.",
            "Why?",
            "Don't be afraid.",
            "Behind you."};

    public static String selectRandomMessage() {
        return MESSAGES[RANDOM.nextInt(MESSAGES.length)];
    }

    public static String selectRandomPlayer(MinecraftClient client){
        List<String> otherPlayers = new ArrayList<>();
        if(client.getNetworkHandler() != null){
            for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
                GameProfile profile = entry.getProfile();
                String name = profile.name();

                if(!name.equals(client.player.getName().getString())){
                    otherPlayers.add(name);
                }
            }
        }

        //Select sender
        String sender;
        if (!otherPlayers.isEmpty()) {
            sender = otherPlayers.get(RANDOM.nextInt(otherPlayers.size()));
        } else {
            sender = FALLBACK_SENDERS[RANDOM.nextInt(FALLBACK_SENDERS.length)];
        }

        return sender;
    }

    public static void sendFakeWhisperedMessage(String senderName, String message, MinecraftClient client){
        Text whisper = Text.literal(senderName + " whispers to you: ")
                .formatted(Formatting.GRAY, Formatting.ITALIC)
                .append(Text.literal(message)
                    .formatted(Formatting.WHITE, Formatting.ITALIC));

        client.inGameHud.getChatHud().addMessage(whisper);
    }

    public static void sendFakeWhisper(){
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;

        String sender = selectRandomPlayer(client);

        //Pick a message
        String message = selectRandomMessage();

        //Send message
        sendFakeWhisperedMessage(sender, message, client);
    }

    public static void sendFakePlayerJoinMessage(){
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;

        String playerName = selectRandomPlayer(client);
        Text joinMessage = Text.literal(playerName + " joined the game.")
                .formatted(Formatting.YELLOW);

        client.inGameHud.getChatHud().addMessage(joinMessage);
    }

    public static void sendFakePlayerLeaveMessage(){
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;

        //Select closest player
        String playerName = null;
        double closestDistance = Double.MAX_VALUE;

        if(client.getNetworkHandler() != null){
            for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
                String name = entry.getProfile().name();

                //Skip self
                if (name.equals(client.player.getName().getString())) continue;

                //Find nearest player
                if (client.world == null) break;
                for (PlayerEntity worldPlayer : client.world.getPlayers()) {
                    if (worldPlayer.getName().getString().equals(name)) {
                        double distance = client.player.distanceTo(worldPlayer);
                        if(distance < closestDistance){
                            closestDistance = distance;
                            playerName = name;
                        }
                        break;
                    }
                }
            }
        }

        if(playerName == null){
            playerName = FALLBACK_SENDERS[RANDOM.nextInt(FALLBACK_SENDERS.length)];
        }

        Text leaveMessage = Text.literal(playerName + " left the game.")
                .formatted(Formatting.YELLOW);

        client.inGameHud.getChatHud().addMessage(leaveMessage);
    }
}