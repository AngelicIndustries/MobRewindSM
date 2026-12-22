package industries.angelic.mobrewindsm.common.living;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import io.netty.buffer.ByteBuf;

/** Only the forward key edge crosses the wire. The server decides timing, equipment and velocity. */
public final class Dash implements IMessage, IMessageHandler<Dash, IMessage> {

    private static final Set<UUID> PRESSED = Collections.newSetFromMap(new ConcurrentHashMap<>());

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    @Override
    public IMessage onMessage(Dash packet, MessageContext context) {
        if (Config.semiLivingArmor) PRESSED.add(context.getServerHandler().playerEntity.getUniqueID());
        return null;
    }

    static boolean consume(EntityPlayer player) {
        return PRESSED.remove(player.getUniqueID());
    }

    @SideOnly(Side.CLIENT)
    public static final class Input {

        private boolean down;

        @SubscribeEvent
        public void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getMinecraft();
            boolean pressed = mc.thePlayer != null && mc.currentScreen == null
                && mc.gameSettings.keyBindForward.getIsKeyPressed();
            if (pressed && !down && LivingArmor.CLAWS.worn(mc.thePlayer)) LivingArmor.CHANNEL.sendToServer(new Dash());
            down = pressed;
        }
    }
}
