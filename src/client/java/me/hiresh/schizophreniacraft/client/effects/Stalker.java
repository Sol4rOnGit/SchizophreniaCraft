package me.hiresh.schizophreniacraft.client.effects;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Stalker {
    private static final Random RANDOM = new Random();

    private static OtherClientPlayerEntity stalkerEntity;

    //Stalking variables
    private static boolean isRushing = false;
    private static int jumpscareCounter = 10;
    private static int jumpscareThreshold = getNewJumpscareThreshold();

    private static int MAX_VISIBILITY_TICK = 10; //0.5s visibility
    private static int visibilityTick = MAX_VISIBILITY_TICK;
    private static boolean isDecreasing = false;

    private static int stalkDistance = 22; //How far the stalker will spawn when stalking

    public static void spawn() {
        if (isRushing || stalkerEntity != null) return; // Don't spawn if one already exists

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null || client.player == null) {return;}

        //Steal a player texture and use it for the new entity
        GameProfile stolenProfile = stealProfile(client);
        if (stolenProfile == null) return;
        GameProfile gameProfile = new GameProfile(
                java.util.UUID.randomUUID(),
                stolenProfile.name(),
                stolenProfile.properties()
        );


        stalkerEntity = new OtherClientPlayerEntity(client.world, gameProfile);

        //Get Spawning Location Above Ground
        double angle = RANDOM.nextDouble() * Math.PI * 2;
        double offsetX = Math.cos(angle) * stalkDistance;
        double offsetZ = Math.sin(angle) * stalkDistance;

        double targetX = client.player.getX() + offsetX;
        double targetZ = client.player.getZ() + offsetZ;

        int targetY = client.world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) targetX, (int) targetZ);

        //Spawn entity, add it to tje world and make it visible
        stalkerEntity.refreshPositionAndAngles(targetX, targetY, targetZ, 0, 0);
        stalkerEntity.setInvulnerable(false);
        client.world.addEntity(stalkerEntity);

        //Debug
        System.out.println("[Stalker Debug] Spawned at: " + targetX + ", " + targetY + ", " + targetZ);
        System.out.println("[Stalker Debug] Counter: " + jumpscareCounter + " / Threshold: " + jumpscareThreshold);

        //Increment as successful spawn & reset variables
        jumpscareCounter++;
        visibilityTick = MAX_VISIBILITY_TICK;
        isDecreasing = false;
        isRushing = false;
    }

    public static void tick(MinecraftClient client) {
        if (stalkerEntity == null || client.player == null) return;

        lookAtPlayer(client);

        if (isDecreasing) {
            visibilityTick--; //Decrement visibilityTick as required
            if (visibilityTick % 5 == 0) { //DEBUGGG
                System.out.println("[Stalker Debug] Vanishing in: " + visibilityTick + " ticks");
            }
        }

        if (isRushing) { //Jumpscare and return
            jumpscareTick(client);
            return;
        }

        //Look At Logic -> Handle trigger jumpscare & starting the timer
        if (isBeingLookedAt(client)) {
            isDecreasing = true;

            //Jumpscare
            if (jumpscareCounter >= jumpscareThreshold) {
                Jumpscare(client);
                System.out.println("[Stalker Debug] JUMPSCARE TRIGGERED! Rushing player...");
                return;
            }
        }

        //Vanish after 1 second once viewed
        if (visibilityTick <= 0) {
            //Reset
            visibilityTick = MAX_VISIBILITY_TICK;
            isDecreasing = false;
            removeStalker(client);
        }
    }

    private static void jumpscareTick(MinecraftClient client){
        //Dir to player
        Vec3d dir = client.player.getEntityPos()
                .subtract(stalkerEntity.getEntityPos()).normalize();
        Vec3d dirHorizontal = new Vec3d(dir.x, 0, dir.z).normalize();

        double speed = 2.2;

        double newX = stalkerEntity.getEntityPos().getX() + (dirHorizontal.x * speed);
        double newZ = stalkerEntity.getEntityPos().getZ() + (dirHorizontal.z * speed);
        //Snap y to ground
        //int newY = client.world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) newX, (int) newZ);
        double newY = stalkerEntity.getY() + (client.player.getY() - stalkerEntity.getY()) * 0.3;
        //Not snapping because its kinda bad tbf

        stalkerEntity.setPosition(newX, newY, newZ);
        stalkerEntity.updateTrackedPosition(newX, newY, newZ);
        lookAtPlayer(client);

        client.player.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 0.3f, 0.5f);

        if (stalkerEntity.getEntityPos().distanceTo(client.player.getEntityPos()) < 2.0) {
            //Remove stalker/screamer once 2 blocks away from them
            isRushing = false;
            client.player.playSound(SoundEvents.ENTITY_ENDERMAN_HURT, 1.0f, 1.5f);
            removeStalker(client);
        }

        return;
    }

    private static boolean isBeingLookedAt(MinecraftClient client) {
        Vec3d playerLook = client.player.getRotationVec(1.0F).normalize();
        Vec3d toStalker = stalkerEntity.getEntityPos().subtract(client.player.getEntityPos()).normalize();

        double dotProduct =  playerLook.dotProduct(toStalker);

        if (dotProduct > 0.85){
            System.out.println("[Stalker Debug] Player is looking at stalker! (Dot: " + dotProduct + ")");
        }

        return dotProduct > 0.95; //Threshold
    }

    private static void lookAtPlayer(MinecraftClient client) {
        double dx = client.player.getX() - stalkerEntity.getEntityPos().getX();
        double dz = client.player.getZ() - stalkerEntity.getEntityPos().getZ();
        float yawToPlayer = (float)(Math.atan2(dz, dx) * (180 / Math.PI)) - 90f;

        stalkerEntity.setYaw(yawToPlayer);
        stalkerEntity.setHeadYaw(yawToPlayer);
        stalkerEntity.setBodyYaw(yawToPlayer);
    }

    public static GameProfile stealProfile(MinecraftClient client) {
        if (client.getNetworkHandler() == null) return null;

        List<PlayerListEntry> playerList = new ArrayList<>(client.getNetworkHandler().getPlayerList());

        if (playerList.isEmpty()) return null; //Fallback

        PlayerListEntry target = playerList.get(RANDOM.nextInt(playerList.size()));

        return target.getProfile();
    }

    private static void Jumpscare(MinecraftClient client) {
        //Edit jumpscare counter
        jumpscareCounter = 0;
        jumpscareThreshold = getNewJumpscareThreshold();

        //Charge the entity at the player location
        isRushing = true;
        isDecreasing = false;
        visibilityTick = MAX_VISIBILITY_TICK;

        //In tick()
        //Make the entity run across the ground super fast so that it goes from its position to the player in 0.3 seconds.

        client.player.playSound(SoundEvents.ENTITY_ENDERMAN_STARE, 1.0F, 0.5F);
    }

    private static void removeStalker(MinecraftClient client) {
        if (stalkerEntity == null || client.world == null || client.player == null) return;

        //Smoke particles
        for (int i = 0; i < 20; i++){
            double x = stalkerEntity.getEntityPos().x + (RANDOM.nextDouble() - 0.5) * 0.5;
            double y = stalkerEntity.getEntityPos().y + RANDOM.nextDouble() * 2.0;
            double z = stalkerEntity.getEntityPos().z + (RANDOM.nextDouble() - 0.5) * 0.5;

            client.world.addParticleClient(ParticleTypes.LARGE_SMOKE, x, y, z, 0, 0, 0);
        }

        //Sound
        client.player.playSound(SoundEvents.BLOCK_CANDLE_EXTINGUISH, 0.8f, 1.0f);

        //Remove entity
        client.world.removeEntity(stalkerEntity.getId(), Entity.RemovalReason.DISCARDED);
        stalkerEntity = null;
    }

    private static int getNewJumpscareThreshold(){
        return 10 + RANDOM.nextInt(10);
    }
}
