package industries.angelic.mobrewindsm.common.snap;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;

interface SnapBody extends GeoEntity {

    static void attributes(EntityCreature body) {
        body.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(5);
        body.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        body.getEntityAttribute(SharedMonsterAttributes.followRange)
            .setBaseValue(8);
        body.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
            .setBaseValue(1);
        if (body.getEntityAttribute(SharedMonsterAttributes.attackDamage) == null) body.getAttributeMap()
            .registerAttribute(SharedMonsterAttributes.attackDamage);
        body.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(10);
    }

    @Override
    default void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("idle");
        controllers.add(new AnimationController<SnapBody>("movement", 4, test -> test.setAndContinue(idle)));
        controllers.add(
            new AnimationController<SnapBody>("attacking", 4, test -> PlayState.STOP).triggerableAnim(
                "attack",
                RawAnimation.begin()
                    .thenPlay("attack")));
    }

    default boolean ready() {
        return true;
    }
}
