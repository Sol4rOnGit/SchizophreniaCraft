package me.hiresh.schizophreniacraft.client.director;

public class WeightedOption {
    private final Runnable action;
    private final int weight;

    public WeightedOption(Runnable action, int weight) {
        this.action = action;
        this.weight = weight;
    }

    public void execute() {
        action.run();
    }
    public int getWeight() {
        return weight;
    }
}
