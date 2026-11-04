package industries.angelic.mobbackportone.bridge.mc.world;

import net.minecraft.world.World;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/DifficultyInstance")
public class DifficultyInstance {

    private final float effective;

    public DifficultyInstance(World world) {
        this.effective = world == null ? 0 : world.difficultySetting.getDifficultyId();
    }

    /** getEffectiveDifficulty() */
    public float m_19056_() {
        return effective;
    }
}
