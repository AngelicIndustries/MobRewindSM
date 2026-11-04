package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.control;

import net.minecraft.entity.EntityLiving;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/**
 * 1.20's movement controller. Converted mobs may install their own, but 1.7.10's move helper keeps steering, so
 * custom turning behaviour doesn't apply yet.
 */
@Mirrors("net/minecraft/world/entity/ai/control/MoveControl")
public class MoveControl {

    /** mob */
    protected final EntityLiving f_24974_;

    public MoveControl(EntityLiving mob) {
        this.f_24974_ = mob;
    }

    /** tick() */
    public void m_8126_() {}
}
