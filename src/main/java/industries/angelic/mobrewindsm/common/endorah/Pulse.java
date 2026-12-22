package industries.angelic.mobrewindsm.common.endorah;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.WorldServer;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;

final class Pulse extends Potion {

    private final boolean lift;

    private Pulse(int id, boolean lift) {
        super(id, lift, lift ? 0xceffff : 0xf3cfb9);
        this.lift = lift;
        setPotionName(lift ? "potion.mobrewindsm.levitation" : "potion.mobrewindsm.slow_falling");
    }

    static void register() {
        new Pulse(Config.levitationPotionId, true);
        new Pulse(Config.slowFallingPotionId, false);
    }

    private static int levitation() {
        for (Potion p : Potion.potionTypes) if (p != null && p.getClass()
            .getName()
            .equals("ganymedes01.etfuturum.potion.PotionLevitation")) return p.id;
        return Config.levitationPotionId;
    }

    @Override
    public boolean isReady(int duration, int level) {
        return true;
    }

    @Override
    public void performEffect(EntityLivingBase e, int level) {
        if (e instanceof EntityPlayer player && player.capabilities.isFlying) return;
        e.fallDistance = 0;
        if (e.isInWater() || e.handleLavaMovement()) return;
        if (lift) e.motionY += (.05 * (1 + level) - e.motionY) * .2 + .08;
        else if (e.motionY < 0 && !e.onGround) e.motionY += .07;
    }

    static void cast(Endorah mob, WorldServer world) {
        int rise = levitation();
        for (EntityLivingBase e : world.getEntitiesWithinAABB(EntityLivingBase.class, mob.area(19))) {
            if (e instanceof Endorah) continue;
            e.addPotionEffect(new PotionEffect(rise, 300));
            e.addPotionEffect(new PotionEffect(Config.slowFallingPotionId, 400));
        }
        world.setEntityState(mob, (byte) 56);
        mob.playSound(ModernSound.WITHER_SPAWN.id, 2, .5F);
    }
}
