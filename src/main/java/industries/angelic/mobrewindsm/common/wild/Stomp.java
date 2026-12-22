package industries.angelic.mobrewindsm.common.wild;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

public final class Stomp implements IMessage, IMessageHandler<Stomp, IMessage> {

    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("mrsm_quake");
    private static final Set<UUID> REQUESTS = ConcurrentHashMap.newKeySet();

    static void register() {
        CHANNEL.registerMessage(Stomp.class, Stomp.class, 0, Side.SERVER);
        FMLCommonHandler.instance()
            .bus()
            .register(new Stomp());
    }

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    @Override
    public IMessage onMessage(Stomp message, MessageContext context) {
        REQUESTS.add(context.getServerHandler().playerEntity.getUniqueID());
        return null;
    }

    @SubscribeEvent
    public void update(TickEvent.PlayerTickEvent event) {
        if (event.side == Side.SERVER && event.phase == TickEvent.Phase.START
            && REQUESTS.remove(event.player.getUniqueID())
            && event.player.ridingEntity instanceof Quake quake) quake.requestStomp(event.player);
    }

    @SideOnly(Side.CLIENT)
    public static final class Input {

        private boolean down;

        @SubscribeEvent
        public void update(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getMinecraft();
            boolean pressed = mc.thePlayer != null && mc.currentScreen == null
                && mc.gameSettings.keyBindAttack.getIsKeyPressed();
            if (pressed && !down
                && mc.thePlayer.ridingEntity instanceof Quake
                && (mc.objectMouseOver == null
                    || mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.MISS))
                CHANNEL.sendToServer(new Stomp());
            down = pressed;
        }
    }
}
