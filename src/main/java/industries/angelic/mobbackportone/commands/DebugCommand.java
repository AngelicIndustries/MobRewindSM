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
        return "/mb1debug summon <name> [count] [1.20 biome] | list | kill | items | bait [x y z] | why | eat <item>";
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
        } else if ((args.length == 1 || args.length == 4) && "bait".equals(args[0])) {
            // A stand-in survival player, near spawn or at the given position, for testing targeting on a dedicated
            // server
            ChunkCoordinates spawn = world.getSpawnPoint();
            net.minecraftforge.common.util.FakePlayer bait = new net.minecraftforge.common.util.FakePlayer(
                (net.minecraft.world.WorldServer) world,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "mb1bait")) {

                // Forge's fake players are invulnerable, which 1.20's targeting rules skip
                @Override
                public boolean isEntityInvulnerable() {
                    return false;
                }
            };
            if (args.length == 4) {
                bait.setPositionAndRotation(
                    parseDouble(sender, args[1]),
                    parseDouble(sender, args[2]),
                    parseDouble(sender, args[3]),
                    0,
                    0);
            } else {
                bait.setPositionAndRotation(
                    spawn.posX + 6.5,
                    world.getTopSolidOrLiquidBlock(spawn.posX + 6, spawn.posZ) + 1,
                    spawn.posZ + 0.5,
                    0,
                    0);
            }
            // Load the chunks around it, as a player would. Entities only update with every chunk within 32 blocks
            // loaded.
            int chunkX = (int) Math.floor(bait.posX) >> 4;
            int chunkZ = (int) Math.floor(bait.posZ) >> 4;
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) world.getChunkProvider()
                    .loadChunk(chunkX + dx, chunkZ + dz);
            }
            // Only in its chunk's entity list: area searches find it, but the tracker, which needs a connection,
            // doesn't
            world.getChunkFromBlockCoords((int) Math.floor(bait.posX), (int) Math.floor(bait.posZ))
                .addEntity(bait);
            reply(sender, String.format("Bait at %.1f %.1f %.1f", bait.posX, bait.posY, bait.posZ));
        } else if (args.length == 1 && "why".equals(args[0])) {
            // What targeting sees for each converted mob and the nearest player
            for (Object object : (List<?>) world.loadedEntityList) {
                if (object instanceof ModernMonster) reply(sender, explainTargeting((ModernMonster) object));
            }
        } else if (args.length == 2 && "eat".equals(args[0])) {
            // A stand-in player finishes eating the item: what it leaves, the food it gives and the effects
            net.minecraft.item.Item item = (net.minecraft.item.Item) net.minecraft.item.Item.itemRegistry
                .getObject(MobBackportOne.MODID + ":" + args[1]);
            if (item == null) throw new WrongUsageException("Unknown item " + args[1]);
            net.minecraftforge.common.util.FakePlayer eater = new net.minecraftforge.common.util.FakePlayer(
                (net.minecraft.world.WorldServer) world,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "mb1eater")) {

                // Without a connection there's no one to tell about effects
                @Override
                protected void onNewPotionEffect(net.minecraft.potion.PotionEffect effect) {}

                @Override
                protected void onChangedPotionEffect(net.minecraft.potion.PotionEffect effect, boolean update) {}
            };
            // setFoodLevel is client-only
            eater.getFoodStats()
                .addStats(-10, 0.0F);
            net.minecraft.item.ItemStack stack = new net.minecraft.item.ItemStack(item, 2);
            net.minecraft.item.ItemStack left = stack.onFoodEaten(world, eater);
            StringBuilder effects = new StringBuilder();
            for (Object effect : eater.getActivePotionEffects()) effects.append(' ')
                .append(effect);
            reply(
                sender,
                "Ate " + args[1]
                    + ": left "
                    + (left == null ? "nothing" : left.stackSize + " " + left.getDisplayName())
                    + ", food 10 -> "
                    + eater.getFoodStats()
                        .getFoodLevel()
                    + ", effects"
                    + (effects.length() == 0 ? " none" : effects));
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

    private static String explainTargeting(ModernMonster mob) {
        net.minecraft.entity.ai.attributes.IAttributeInstance range = mob
            .getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.followRange);
        double distance = range == null ? 16 : range.getAttributeValue();
        List<?> players = mob.worldObj.getEntitiesWithinAABB(
            net.minecraft.entity.player.EntityPlayer.class,
            mob.boundingBox.expand(distance, 4, distance));
        net.minecraft.entity.player.EntityPlayer nearest = null;
        for (Object player : players) {
            net.minecraft.entity.player.EntityPlayer candidate = (net.minecraft.entity.player.EntityPlayer) player;
            if (nearest == null || mob.getDistanceSqToEntity(candidate) < mob.getDistanceSqToEntity(nearest))
                nearest = candidate;
        }
        StringBuilder text = new StringBuilder(describe(mob)).append(String.format(" range %.0f", distance));
        if (nearest == null) return text.append(" no player in range")
            .toString();
        text.append(String.format(" player %.1f away", Math.sqrt(mob.getDistanceSqToEntity(nearest))))
            .append(" sees ")
            .append(mob.canEntityBeSeen(nearest))
            .append(" conditions ")
            .append(
                industries.angelic.mobbackportone.bridge.mc.world.entity.ai.targeting.TargetingConditions.m_148352_()
                    .m_26883_(distance)
                    .m_26885_(mob, nearest))
            .append(
                String
                    .format(" eye %.2f bb %.2f..%.2f", mob.getEyeHeight(), mob.boundingBox.minY, mob.boundingBox.maxY));
        net.minecraft.pathfinding.PathEntity path = mob.getNavigator()
            .getPathToEntityLiving(nearest);
        if (path == null) return text.append(" path none")
            .toString();
        net.minecraft.pathfinding.PathPoint end = path.getFinalPathPoint();
        int dx = end.xCoord - (int) Math.floor(nearest.posX);
        int dz = end.zCoord - (int) Math.floor(nearest.posZ);
        return text.append(" path ")
            .append(path.getCurrentPathLength())
            .append(" points, ends ")
            .append(end.xCoord)
            .append(' ')
            .append(end.yCoord)
            .append(' ')
            .append(end.zCoord)
            .append(" reach ")
            .append(dx * dx + dz * dz <= 2.25)
            .toString();
    }

    private static void reply(ICommandSender sender, String message) {
        sender.addChatMessage(new ChatComponentText(message));
        MobBackportOne.LOG.info(message);
    }
}
