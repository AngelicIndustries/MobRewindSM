package industries.angelic.mobbackportone.commands;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

import industries.angelic.mobbackportone.MobBackportOne;
import industries.angelic.mobbackportone.bridge.mc.world.entity.monster.ModernMonster;
import industries.angelic.mobbackportone.bridge.runtime.Biomes;

/** Debug-mode helper for testing converted mobs, also from a dedicated server console. */
public class DebugCommand extends CommandBase {

    @Override
    public String getCommandName() {
        return "mb1debug";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/mb1debug summon <name> [count] [1.20 biome] | list | kill | items";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        World world = sender.getEntityWorld();
        if (args.length >= 2 && "summon".equals(args[0])) {
            int count = args.length >= 3 ? parseInt(sender, args[2]) : 1;
            ChunkCoordinates spawn = world.getSpawnPoint();
            if (args.length >= 4) {
                ChunkPosition found = world.getWorldChunkManager()
                    .findBiomePosition(spawn.posX, spawn.posZ, 2048, Biomes.forId(args[3]), world.rand);
                if (found == null) throw new WrongUsageException("No " + args[3] + " within 2048 blocks of spawn");
                spawn = new ChunkCoordinates(found.chunkPosX, 64, found.chunkPosZ);
                world.getChunkProvider()
                    .loadChunk(spawn.posX >> 4, spawn.posZ >> 4);
            }
            int y = world.getTopSolidOrLiquidBlock(spawn.posX, spawn.posZ) + 1;
            for (int i = 0; i < count; i++) {
                Entity entity = EntityList.createEntityByName(MobBackportOne.MODID + "." + args[1], world);
                if (entity == null) throw new WrongUsageException("Unknown entity " + args[1]);
                entity.setLocationAndAngles(spawn.posX + 0.5 + i, y, spawn.posZ + 0.5, 0, 0);
                if (entity instanceof EntityLiving) ((EntityLiving) entity).onSpawnWithEgg(null);
                world.spawnEntityInWorld(entity);
                reply(sender, "Spawned " + describe(entity));
            }
        } else if (args.length == 1 && "list".equals(args[0])) {
            for (Object object : (List<?>) world.loadedEntityList) {
                if (object instanceof ModernMonster) reply(sender, describe((Entity) object));
            }
        } else if (args.length == 1 && "kill".equals(args[0])) {
            for (Object object : new java.util.ArrayList<Object>(world.loadedEntityList)) {
                if (object instanceof ModernMonster) {
                    ((ModernMonster) object).attackEntityFrom(net.minecraft.util.DamageSource.generic, 1000.0F);
                    reply(sender, "Killed " + describe((Entity) object));
                }
            }
        } else if (args.length == 1 && "items".equals(args[0])) {
            for (Object object : (List<?>) world.loadedEntityList) {
                if (object instanceof net.minecraft.entity.item.EntityItem) {
                    net.minecraft.item.ItemStack stack = ((net.minecraft.entity.item.EntityItem) object)
                        .getEntityItem();
                    reply(
                        sender,
                        "Item " + net.minecraft.item.Item.itemRegistry.getNameForObject(
                            stack.getItem()) + " x" + stack.stackSize + " (" + stack.getDisplayName() + ")");
                }
            }
        } else {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static String describe(Entity entity) {
        StringBuilder text = new StringBuilder(EntityList.getEntityString(entity)).append(" #")
            .append(entity.getEntityId())
            .append(String.format(" at %.1f %.1f %.1f", entity.posX, entity.posY, entity.posZ));
        if (entity instanceof ModernMonster) {
            ModernMonster monster = (ModernMonster) entity;
            text.append(String.format(" health %.1f/%.1f", monster.getHealth(), monster.getMaxHealth()))
                .append(" size ")
                .append(monster.width)
                .append('x')
                .append(monster.height)
                .append(" aggressive ")
                .append(monster.m_5912_())
                .append(" target ")
                .append(
                    monster.getAttackTarget() == null ? "none" : EntityList.getEntityString(monster.getAttackTarget()))
                .append(" watched ")
                .append(
                    monster.getDataWatcher()
                        .getAllWatched()
                        .size());
        }
        return text.toString();
    }

    private static void reply(ICommandSender sender, String message) {
        sender.addChatMessage(new ChatComponentText(message));
        MobBackportOne.LOG.info(message);
    }
}
