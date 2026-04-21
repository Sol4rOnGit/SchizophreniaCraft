package me.hiresh.schizophreniacraft.client.effects;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.Random;

public class FakeAudio {
    private static final Random random = new Random();
    private static final int RADIUS = 7;

    private static final SoundEvent[] SCARY_SOUNDS = {
            SoundEvents.ENTITY_CREEPER_PRIMED,
            SoundEvents.ENTITY_PLAYER_LEVELUP,
            SoundEvents.ENTITY_PLAYER_BURP,
            SoundEvents.AMBIENT_CAVE.value(),
            SoundEvents.AMBIENT_NETHER_WASTES_LOOP.value(),
            SoundEvents.ENTITY_ENDERMAN_STARE,
            SoundEvents.ENTITY_GHAST_SCREAM,
            SoundEvents.ENTITY_SKELETON_AMBIENT,
            SoundEvents.ENTITY_ZOMBIE_AMBIENT,
            SoundEvents.ENTITY_SPIDER_AMBIENT,
            SoundEvents.ENTITY_ZOMBIE_ATTACK_IRON_DOOR,
            SoundEvents.ENTITY_ALLAY_DEATH,
            SoundEvents.ENTITY_BAT_AMBIENT,
            SoundEvents.ENTITY_WARDEN_AMBIENT,
            SoundEvents.ENTITY_WARDEN_ANGRY,
            SoundEvents.ENTITY_ENDER_DRAGON_GROWL
    };

    public static void playFakeAudio(){
        MinecraftClient client = MinecraftClient.getInstance();
        if(client == null || client.player == null || client.world == null) return;

        SoundEvent sound = SCARY_SOUNDS[random.nextInt(SCARY_SOUNDS.length)];

        //Generate random offset
        double angle = random.nextDouble() * 2 * Math.PI;
        double verticalAngle = (random.nextDouble() - 0.5) * Math.PI;
        double distance = 3 + random.nextDouble() * (RADIUS - 3);

        double offsetX = distance * Math.cos(verticalAngle) * Math.cos(angle);
        double offsetY = distance * Math.sin(verticalAngle);
        double offsetZ = distance * Math.cos(verticalAngle) * Math.sin(angle);

        // Final pos x y z
        float x = (float) (client.player.getX() + offsetX);
        float y = (float) (client.player.getY() + offsetY);
        float z = (float) (client.player.getZ() + offsetZ);

        client.getSoundManager().play(
                new PositionedSoundInstance(
                        sound.id(),
                        SoundCategory.AMBIENT,
                        1.0f, //Volume
                        1.0f + (random.nextFloat() - 0.5f) * 0.2f, //Pitch variation
                        net.minecraft.util.math.random.Random.create(),
                        false,
                        0,
                        SoundInstance.AttenuationType.LINEAR,
                        x, y, z,
                        false
                )
        );
    }
}
