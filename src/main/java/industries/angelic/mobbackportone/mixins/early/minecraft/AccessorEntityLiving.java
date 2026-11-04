package industries.angelic.mobbackportone.mixins.early.minecraft;

import net.minecraft.entity.EntityLiving;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLiving.class)
public interface AccessorEntityLiving {

    @Accessor("experienceValue")
    int mobbackportone$getExperienceValue();

    @Accessor("experienceValue")
    void mobbackportone$setExperienceValue(int value);
}
