package industries.angelic.mobrewindsm.common.trawler;

import net.minecraft.entity.boss.EntityWither;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.endorah.Endorah;

public final class TrawlerWorld extends WorldSavedData {

    private static final String KEY = "mobrewindsm_progress";
    private boolean defeated, constructDefeated, endorahDefeated;

    public static void defeatConstruct(World world) {
        TrawlerWorld data = progress(world);
        if (!data.constructDefeated) {
            data.constructDefeated = true;
            data.markDirty();
        }
    }

    public TrawlerWorld(String name) {
        super(name);
    }

    private static TrawlerWorld progress(World world) {
        TrawlerWorld data = (TrawlerWorld) world.perWorldStorage.loadData(TrawlerWorld.class, KEY);
        if (data == null) {
            data = new TrawlerWorld(KEY);
            world.perWorldStorage.setData(KEY, data);
        }
        return data;
    }

    public static boolean unlocked(World world) {
        return progress(world).defeated;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        endorahDefeated = tag.getBoolean("EndorahDefeated");
        constructDefeated = tag.getBoolean("GraveConstructDefeated");
        defeated = tag.getBoolean("WitherDefeated");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setBoolean("EndorahDefeated", endorahDefeated);
        tag.setBoolean("GraveConstructDefeated", constructDefeated);
        tag.setBoolean("WitherDefeated", defeated);
    }

    public static final class Events {

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void death(LivingDeathEvent event) {
            World world = event.entityLiving.worldObj;
            if (world.isRemote) return;
            if (event.entityLiving instanceof Endorah.Main || event.entityLiving instanceof Endorah.FlyingMain) {
                TrawlerWorld save = progress(world);
                if (!save.endorahDefeated) {
                    save.endorahDefeated = true;
                    save.markDirty();
                    MinecraftServer.getServer()
                        .getConfigurationManager()
                        .sendChatMsg(new ChatComponentTranslation("mobrewindsm.endorah.defeated"));
                }
                return;
            }
            if (!(event.entityLiving instanceof EntityWither)) return;
            TrawlerWorld data = progress(world);
            if (data.defeated) return;
            data.defeated = true;
            data.markDirty();
            if (Config.trawlers) MinecraftServer.getServer()
                .getConfigurationManager()
                .sendChatMsg(new ChatComponentTranslation("mobrewindsm.trawlers.unlocked"));
        }

        @SubscribeEvent
        public void shell(LivingHurtEvent event) {
            if (!(event.entityLiving instanceof Trawler mob) || !(mob.worldObj instanceof WorldServer world)) return;
            boolean armored = mob.phase() != Trawler.Phase.WINDUP && mob.phase() != Trawler.Phase.CHARGE;
            if (armored) {
                event.ammount *= .5F;
                mob.playSound(ModernSound.SHIELD_BLOCK.id, 1, .6F);
            }
            world.func_147487_a(
                armored ? "instantSpell" : "crit",
                mob.posX,
                mob.posY + 1.75,
                mob.posZ,
                (armored ? 3 : 1) + world.rand.nextInt(3),
                .8,
                .8,
                .8,
                .01);
        }
    }
}
