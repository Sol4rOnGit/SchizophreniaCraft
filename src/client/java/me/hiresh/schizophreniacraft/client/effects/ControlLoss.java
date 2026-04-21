package me.hiresh.schizophreniacraft.client.effects;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.util.PlayerInput;

import java.util.Random;

public class ControlLoss {
    private static final Random RANDOM = new Random();

    private static final int MIN_TICKS = 10;
    private static final int MAX_TICKS = 50;

    private static boolean active = false;
    private static int ticksRemaining = 0;

    public static void trigger(){
        active = true;
        ticksRemaining = MIN_TICKS + RANDOM.nextInt(MAX_TICKS - MIN_TICKS);
    }

    public static boolean isActive() {
        return active;
    }

    public static void applyInputOverride(Input input){
        if (!active) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) {
            active = false;
            return;
        }

        //Block all kbd input and force it into fwd and sneaking
        input.playerInput = new PlayerInput(
                true,
                false,
                false,
                false,
                false,
                true,
                false
        );

        // Directly move the player in the direction they're facing
        float yaw = client.player.getYaw();
        double radians = Math.toRadians(yaw);
        double dx = -Math.sin(radians) * 0.15;
        double dz = Math.cos(radians) * 0.15;
        client.player.setVelocity(dx, client.player.getVelocity().y, dz);

        // Subtle mouse shake
        float shakeX = (RANDOM.nextFloat() - 0.5f) * 2.0f;
        float shakeY = (RANDOM.nextFloat() - 0.5f);
        client.player.setYaw(client.player.getYaw() + shakeX);
        client.player.setPitch(client.player.getPitch() + shakeY);

        ticksRemaining--;
        if (ticksRemaining <= 0) {
            active = false;
        }
    }
}
