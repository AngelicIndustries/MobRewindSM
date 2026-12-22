package industries.angelic.mobrewindsm.common.flore;

import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.common.ModernSound;

public final class Zombiflore extends FloreHost {

    public Zombiflore(World world) {
        super(world);
        setSize(.6F, 1.8F);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.DROWNED_AMBIENT.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.DROWNED_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.DROWNED_DEATH.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound(ModernSound.DROWNED_STEP.id, .15F, 1);
    }
}
