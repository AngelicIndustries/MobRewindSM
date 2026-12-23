package industries.angelic.mobrewindsm.client;

import net.minecraft.entity.Entity;

import com.gtnewhorizons.angelica.api.BlockLightProvider;
import com.gtnewhorizons.angelica.dynamiclights.DynamicLights;
import com.gtnewhorizons.angelica.dynamiclights.config.EntityLightConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.dragger.Dragger;
import industries.angelic.mobrewindsm.common.endorah.Body;
import industries.angelic.mobrewindsm.common.endorah.EnderProjectile;
import industries.angelic.mobrewindsm.common.endorah.Endorah;
import industries.angelic.mobrewindsm.common.flore.FloreSpit;
import industries.angelic.mobrewindsm.common.grave.Breacher;
import industries.angelic.mobrewindsm.common.grave.GraveBullet;
import industries.angelic.mobrewindsm.common.grave.GraveConstruct;
import industries.angelic.mobrewindsm.common.grave.GraveHazard;
import industries.angelic.mobrewindsm.common.grave.GraveTotem;
import industries.angelic.mobrewindsm.common.living.HealingFlesh;
import industries.angelic.mobrewindsm.common.wild.AcidShot;
import industries.angelic.mobrewindsm.common.wild.EnderShot;
import industries.angelic.mobrewindsm.common.wild.FireBreath;
import industries.angelic.mobrewindsm.common.wild.FreezingShot;
import industries.angelic.mobrewindsm.common.wild.Glowin;
import industries.angelic.mobrewindsm.common.wild.HeavyMob;
import industries.angelic.mobrewindsm.common.wild.Hellamander;
import industries.angelic.mobrewindsm.common.wild.IceMob;
import industries.angelic.mobrewindsm.common.wild.Istukan;
import industries.angelic.mobrewindsm.common.wild.Roe;
import industries.angelic.mobrewindsm.common.wild.Serene;
import industries.angelic.mobrewindsm.common.wild.Viruleon;
import industries.angelic.mobrewindsm.common.wild.VoidArrow;
import industries.angelic.mobrewindsm.common.wild.Voidrake;
import industries.angelic.mobrewindsm.common.wild.Wretch;
import industries.angelic.mobrewindsm.common.wild.Wrought;

/** One moving light per entity. Supernova reads the three 4-bit channels, Angelica alone uses the maximum. */
@SideOnly(Side.CLIENT)
public final class MobLights {

    private MobLights() {}

    // Only the client tick reads animation state, equipment and world data. Chunk workers read the cached color.
    public static int sample(Entity entity) {
        if (!entity.isEntityAlive() || entity.isInvisible()) return 0;
        int rgb = Config.dynamicLights ? color(entity) : 0;
        int vanilla = DynamicLights.getLuminanceFromEntity(entity);
        return vanilla > level(rgb) ? BlockLightProvider.packRGB(vanilla, vanilla, vanilla) : rgb;
    }

    public static int filtered(Entity entity, int rgb) {
        // Angelica skips the tick for filtered classes, so a previous sample may still be cached.
        return rgb != 0 && !entity.isDead && EntityLightConfig.isEntityTypeEnabled(entity.getClass()) ? rgb : 0;
    }

    public static int level(int rgb) {
        return Math.max(
            BlockLightProvider.unpackR(rgb),
            Math.max(BlockLightProvider.unpackG(rgb), BlockLightProvider.unpackB(rgb)));
    }

    // Colors follow the original emissive masks. Keep small eyes dimmer than shields and active attacks.
    private static int color(Entity entity) {
        if (entity instanceof Glowin) return 0xCC6;
        if (entity instanceof Serene serene) return serene.showsAura() ? 0xFD6 : 0xB93;
        if (entity instanceof Dragger) return 0x822;
        if (entity instanceof Viruleon) return 0x811;
        if (entity instanceof Breacher mob && mob.alpha()) return 0x544;
        if (entity instanceof Wrought mob && mob.alpha()) return 0x833;
        if (entity instanceof Wretch) return 0x654;
        if (entity instanceof IceMob.Freeze) return 0x89B;
        if (entity instanceof Roe) return 0xA6A;
        if (entity instanceof Voidrake) return 0xB6B;
        if (entity instanceof Hellamander mob && mob.ignited())
            return mob.action() == HeavyMob.Action.BREATH ? 0xF92 : 0xC82;
        if (entity instanceof Istukan mob && mob.castTick() >= 110) return mob.blessing() ? 0xED8 : 0xE65;
        if (entity instanceof HealingFlesh) return 0x511;
        if (entity instanceof GraveConstruct boss) {
            if (boss.showsCharge()) return 0x8FC;
            if (boss instanceof GraveConstruct.Ranged) return 0x8DB;
            if (boss.showsShield()) return 0x6EB;
            return boss instanceof GraveConstruct.Melee ? 0x2A5 : 0x294;
        }
        if (entity instanceof GraveTotem) return entity instanceof GraveTotem.Ranged ? 0x6DA : 0x4B8;
        if (entity instanceof GraveHazard.Big) return 0x6FC;
        if (entity instanceof GraveHazard && !(entity instanceof GraveHazard.Spike)) return 0x4C9;
        if (entity instanceof GraveBullet) return 0x6A8;
        if (entity instanceof Endorah.BigJaws) return 0xFAE;
        if (entity instanceof Endorah.Jaws) return 0xD8B;
        if (entity instanceof Body) return 0xB4C;
        if (entity instanceof Endorah) return 0xA4A;
        if (entity instanceof EnderProjectile.Big) return 0xF8D;
        if (entity instanceof EnderProjectile.Bullet || entity instanceof VoidArrow) return 0x958;
        if (entity instanceof EnderProjectile || entity instanceof EnderShot.Blast) return 0xD7C;
        if (entity instanceof EnderShot) return 0xA59;
        if (entity instanceof FireBreath) return 0xE82;
        if (entity instanceof FreezingShot) return 0x69A;
        if (entity instanceof AcidShot) return 0x594;
        if (entity instanceof FloreSpit) return 0x672;
        return 0;
    }
}
