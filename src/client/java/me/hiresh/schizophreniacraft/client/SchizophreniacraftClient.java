package me.hiresh.schizophreniacraft.client;

import me.hiresh.schizophreniacraft.client.director.EventDirector;
import me.hiresh.schizophreniacraft.client.effects.Stalker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

import java.util.Random;

public class SchizophreniacraftClient implements ClientModInitializer {
    private static final Random RANDOM = new Random();

    //Time delays between each showing

    // TESTING HERE!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
    private static final int MIN_TICKS = 20 * 10;
    private static final int MAX_TICKS = 20 * 16;
    /*
    private static final int MIN_TICKS = 20 * 120; //2 minutes
    private static final int MAX_TICKS = 20 * 500; //5 minutes*/

    private int ticksUntilNextMessage = randomInterval();

    private int dayCheckDelay = 100;
    private int dayCheckTimer = 0;
    private long lastProcessedHalfDay = -1;

    @Override
    public void onInitializeClient() {
        SchizophreniacraftCommands.register(); //Client side only!!! [for testing]
        ClientTickEvents.END_CLIENT_TICK.register(this::runGame);
    }

    private void runGame(MinecraftClient client) {
        if(client.player == null || client.world == null) return;

        updatePhase(client); //Phase
        Stalker.tick(client); //Stalker tick functions

        //Event Trigger
        ticksUntilNextMessage--; //Decrement
        if(ticksUntilNextMessage <= 0){
            EventDirector.triggerRandomEvent();
            ticksUntilNextMessage = randomInterval();
        }
    }

    private void updatePhase(MinecraftClient client) {
        dayCheckTimer--;

        //If needs to be checked (every {dayCheckDelay} ticks)
        if (dayCheckTimer <= 0) {
            dayCheckTimer = dayCheckDelay; //Reset day check

            long currentHalfDay = (client.world.getTime() / 12000) + 1; //Half a day

            if (currentHalfDay != lastProcessedHalfDay) {
                setPhase(currentHalfDay);
                lastProcessedHalfDay = currentHalfDay;
            }
        }
    }

    private void setPhase(long halfDay){
        int targetPhase = 1;
        if (halfDay >= 6) targetPhase = 5; //3rd night
        else if (halfDay >= 5) targetPhase = 4; //3rd day
        else if (halfDay >= 4) targetPhase = 3; //2nd night
        else if (halfDay >= 2) targetPhase = 2; //first night
        //Else 1

        EventDirector.setPhase(targetPhase);
    }

    private static int  randomInterval() {
        return MIN_TICKS + RANDOM.nextInt(MAX_TICKS - MIN_TICKS);
    }
}
