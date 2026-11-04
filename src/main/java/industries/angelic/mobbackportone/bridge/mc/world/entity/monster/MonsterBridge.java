package industries.angelic.mobbackportone.bridge.mc.world.entity.monster;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;
import industries.angelic.mobbackportone.bridge.mc.world.entity.MobBridge;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.AttributeSupplier;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.Attributes;

@BridgeFor(
    value = "net/minecraft/world/entity/monster/Monster",
    target = "net/minecraft/entity/monster/EntityMob",
    parent = "net/minecraft/world/entity/PathfinderMob")
public final class MonsterBridge {

    private MonsterBridge() {}

    /** createMonsterAttributes() */
    public static AttributeSupplier.Builder m_33035_() {
        return MobBridge.m_21552_()
            .m_22266_(Attributes.f_22281_);
    }
}
