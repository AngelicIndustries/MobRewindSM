package industries.angelic.mobrewindsm.common.trawler;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.MobRewindSM;
import io.netty.buffer.ByteBuf;

/** Apply the shield cooldown to the item used to block on 1.7.10. */
public final class BlockCooldown implements IMessage, IMessageHandler<BlockCooldown, IMessage> {

    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(MobRewindSM.MODID);
    private static final String PREFIX = "mobrewindsm.blockUntil.";
    private int item;
    private int duration = 300;

    public static void register() {
        CHANNEL.registerMessage(BlockCooldown.class, BlockCooldown.class, 0, Side.CLIENT);
    }

    static void interrupt(EntityPlayer player) {
        interrupt(player, 300);
    }

    public static void interrupt(EntityPlayer player, int ticks) {
        ItemStack using = player.getHeldItem();
        if (using == null) return;
        BlockCooldown cooldown = new BlockCooldown();
        cooldown.duration = ticks;
        cooldown.item = Item.getIdFromItem(using.getItem());
        cooldown.apply(player);
        if (player instanceof EntityPlayerMP mp && mp.playerNetServerHandler != null) CHANNEL.sendTo(cooldown, mp);
    }

    public static boolean active(EntityPlayer player, ItemStack stack) {
        return player.worldObj.getTotalWorldTime() < player.getEntityData()
            .getLong(PREFIX + Item.getIdFromItem(stack.getItem()));
    }

    private void apply(EntityPlayer player) {
        player.getEntityData()
            .setLong(PREFIX + item, player.worldObj.getTotalWorldTime() + duration);
        if (player.isBlocking()) player.stopUsingItem();
    }

    @SubscribeEvent
    public void block(PlayerUseItemEvent.Start event) {
        if (event.item.getItemUseAction() != EnumAction.block) return;
        EntityPlayer player = event.entityPlayer;
        String key = PREFIX + Item.getIdFromItem(event.item.getItem());
        if (!player.getEntityData()
            .hasKey(key)) return;
        if (player.worldObj.getTotalWorldTime() < player.getEntityData()
            .getLong(key)) event.setCanceled(true);
        else player.getEntityData()
            .removeTag(key);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        item = buffer.readInt();
        if (buffer.isReadable(4)) duration = buffer.readInt();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(item);
        buffer.writeInt(duration);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IMessage onMessage(BlockCooldown packet, MessageContext context) {
        Minecraft mc = Minecraft.getMinecraft();
        // Not a lambda, whose method would stay in this class on a server without the client's classes.
        mc.func_152344_a(new Runnable() {

            @Override
            public void run() {
                if (mc.thePlayer != null) packet.apply(mc.thePlayer);
            }
        });
        return null;
    }
}
