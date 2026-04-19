package me.hiresh.schizophreniacraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.util.Random;

public class SchizophreniacraftClient implements ClientModInitializer {
    private static final Random RANDOM = new Random();

    //Time delays between each showing

    // TESTING HERE!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
    private static final int MIN_TICKS = 20 * 10;
    private static final int MAX_TICKS = 20 * 16;
    /*
    private static final int MIN_TICKS = 20 * 120; //2 minutes
    private static final int MAX_TICKS = 20 * 600; //10 minutes*/

    private int ticksUntilNextMessage = randomInterval();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(client.player == null) return;

            ticksUntilNextMessage--; //Decrement
            if(ticksUntilNextMessage <= 0){
                randomFunction();
                ticksUntilNextMessage = randomInterval();
            }
        });
    }

    private static int  randomInterval() {
        return MIN_TICKS + RANDOM.nextInt(MAX_TICKS - MIN_TICKS);
    }

    private static void randomFunction(){
        int choice = RANDOM.nextInt(5);
        switch(choice){
            case 0 -> FakeMessages.sendFakeWhisper();
            case 1 -> FakeMessages.sendFakePlayerJoinMessage();
            case 2 -> FakeMessages.sendFakePlayerLeaveMessage();
            case 3 -> FakeAudio.playFakeAudio();
            case 4 -> ControlLoss.trigger();
        }
    }
}
