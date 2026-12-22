package industries.angelic.mobrewindsm.common.living;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.DeferredContent;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.client.LivingModels;
import io.netty.buffer.ByteBuf;

public final class Impact implements IMessage, IMessageHandler<Impact, IMessage> {

    private int victim;

    private static final int SONIC = 32, SOUL = 40;
    private int effect;

    public static void decay(Entity source) {
        send(source, DECAY);
    }

    private static final int DECAY = 33;
    public static final int FLASH = 34, ANNIHILATE = 35, BLIGHT = 36;

    public static void affliction(Entity target, int effect) {
        send(target, effect);
    }

    public static void sonic(Entity source) {
        send(source, SONIC);
    }

    public static void soul(Entity source, int slot) {
        send(source, SOUL + slot);
    }

    public static void shockwave(Entity target) {
        send(target, 0);
    }

    static void send(Entity target) {
        send(target, 3);
    }

    public static void bleed(Entity target) {
        send(target, 12);
    }

    private static void send(Entity target, int effect) {
        Impact hit = new Impact();
        hit.effect = effect;
        hit.victim = target.getEntityId();
        LivingArmor.CHANNEL
            .sendToAllAround(hit, new TargetPoint(target.dimension, target.posX, target.posY, target.posZ, 32));
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        victim = buf.readInt();
        effect = buf.readUnsignedByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(victim);
        buf.writeByte(effect);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IMessage onMessage(Impact hit, MessageContext context) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.func_152344_a(() -> {
            if (mc.theWorld == null) return;
            Entity target = mc.theWorld.getEntityByID(hit.victim);
            if (target == null) return;
            if (hit.effect >= FLASH && hit.effect <= BLIGHT) {
                if (DeferredContent.AFFLICTIONS) FloreParticles.affliction(target, hit.effect);
            } else if (hit.effect == DECAY) {
                if (DeferredContent.DECAYERITE) FloreParticles.decay(target);
            } else if (hit.effect == SONIC) FloreParticles.sonic(target);
            else if (hit.effect >= SOUL) FloreParticles.soul(target, hit.effect - SOUL);
            else if (hit.effect == 0) FloreParticles.mace(target);
            else LivingModels.splat(target, target.height * .8, hit.effect);
        });
        return null;
    }
}
