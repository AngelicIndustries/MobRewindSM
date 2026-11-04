package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/entity/ai/goal/Goal$Flag")
public enum GoalFlag {

    MOVE(1),
    LOOK(2),
    JUMP(4),
    TARGET(1);

    /** The 1.7.10 mutex bit for tasks that can't run together. */
    public final int mutexBit;

    GoalFlag(int mutexBit) {
        this.mutexBit = mutexBit;
    }
}
