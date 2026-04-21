package me.hiresh.schizophreniacraft.client.director;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import me.hiresh.schizophreniacraft.client.effects.ControlLoss;
import me.hiresh.schizophreniacraft.client.effects.FakeAudio;
import me.hiresh.schizophreniacraft.client.effects.FakeMessages;
import me.hiresh.schizophreniacraft.client.effects.Stalker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EventDirector {
    private static final Random RANDOM = new Random();
    private static List<WeightedOption> currentPool = new ArrayList<>();
    private static final Logger LOGGER = LoggerFactory.getLogger("Schizophreniacraft");

    public static void setPhase(int phase){
        currentPool.clear();
        switch(phase){
            case 1 -> currentPool.add(new WeightedOption(FakeAudio::playFakeAudio, 100));

            case 2 -> {
                currentPool.add(new WeightedOption(FakeAudio::playFakeAudio, 70));
                currentPool.add(new WeightedOption(FakeMessages::sendFakeWhisper, 30));
            }

            case 3 -> {
                currentPool.add(new WeightedOption(FakeAudio::playFakeAudio, 65));
                currentPool.add(new WeightedOption(FakeMessages::sendFakeWhisper, 25));
                currentPool.add(new WeightedOption(FakeMessages::sendFakePlayerJoinMessage, 5));
                currentPool.add(new WeightedOption(FakeMessages::sendFakePlayerLeaveMessage, 5));
            }

            case 4 -> {
                currentPool.add(new WeightedOption(FakeAudio::playFakeAudio, 15));
                currentPool.add(new WeightedOption(FakeMessages::sendFakeWhisper, 15));
                currentPool.add(new WeightedOption(FakeMessages::sendFakePlayerJoinMessage, 2));
                currentPool.add(new WeightedOption(FakeMessages::sendFakePlayerLeaveMessage, 2));
                currentPool.add(new WeightedOption(ControlLoss::trigger, 25));
                currentPool.add(new WeightedOption(Stalker::spawn, 41));
            }
            case 5 -> { //More severe 4
                currentPool.add(new WeightedOption(FakeAudio::playFakeAudio, 2));
                currentPool.add(new WeightedOption(FakeMessages::sendFakeWhisper, 3));
                currentPool.add(new WeightedOption(FakeMessages::sendFakePlayerJoinMessage, 2));
                currentPool.add(new WeightedOption(FakeMessages::sendFakePlayerLeaveMessage, 3));
                currentPool.add(new WeightedOption(ControlLoss::trigger, 30));
                currentPool.add(new WeightedOption(Stalker::spawn, 60));
            }

            //More as required
        }
    }

    public static void triggerRandomEvent(){
        if (currentPool.isEmpty()) {
            //Guard if phase not set
            LOGGER.warn("EventDirector attempted to trigger an attempt, but the pool is empty. Did you forget to set the phase?");
            return;
        }

        int totalWeight = 0;
        for(WeightedOption weightedOption : currentPool){
            totalWeight += weightedOption.getWeight();
        }

        int roll = RANDOM.nextInt(totalWeight);

        int cursor = 0;
        for (WeightedOption currentOption : currentPool) {
            cursor += currentOption.getWeight();
            if (roll < cursor){
                currentOption.execute();
                return;
            }
        }
    }
}
