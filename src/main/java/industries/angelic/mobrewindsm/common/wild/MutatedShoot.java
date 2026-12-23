package industries.angelic.mobrewindsm.common.wild;

import java.util.function.BiPredicate;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.world.BlockEvent;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;

/** A stationary marker saves and tracks just the affected shoot with its chunk. The plant keeps its normal growth. */
public final class MutatedShoot extends Entity {

    private BambooKind kind;
    private boolean culm;

    public MutatedShoot(World world) {
        super(world);
        setSize(.1F, .1F);
        noClip = true;
        isImmuneToFire = true;
    }

    static void register() {
        EntityRegistry.registerModEntity(MutatedShoot.class, "mutated_bamboo", 80, MobRewindSM.instance, 32, 20, false);
        if (!Config.dangles || !Config.dangleMutations) return;
        MinecraftForge.EVENT_BUS.register(new Events());
        if (Loader.isModLoaded("Waila")) FMLInterModComms
            .sendMessage("Waila", "register", "industries.angelic.mobrewindsm.compat.BambooWaila.register");
        if (!Loader.isModLoaded("MutantCreatures")) return;
        try {
            // The impact hook is newer than the first Mutant Creatures builds.
            BiPredicate<EntityThrowable, MovingObjectPosition> reaction = MutatedShoot::impact;
            Class.forName("thehippomaster.MutantCreatures.ChemicalXEntity")
                .getMethod("registerBlockImpact", BiPredicate.class)
                .invoke(null, reaction);
        } catch (ClassNotFoundException | NoSuchMethodException oldVersion) {
            MobRewindSM.LOG.info("Bamboo mutation needs a Mutant Creatures version with Chemical X block reactions.");
        } catch (ReflectiveOperationException error) {
            MobRewindSM.LOG.error("Could not register Chemical X bamboo reaction", error);
        }
    }

    private static boolean impact(EntityThrowable flask, MovingObjectPosition hit) {
        World world = flask.worldObj;
        Vec3 point = hit.hitVec;
        int x = MathHelper.floor_double(point.xCoord), y = MathHelper.floor_double(point.yCoord),
            z = MathHelper.floor_double(point.zCoord);
        MutatedShoot selected = null;
        double best = 1.5 * 1.5;
        // Shoots often have no collision box. The bottle shatters on the soil beneath them.
        for (int bx = x - 1; bx <= x + 1; bx++)
            for (int bz = z - 1; bz <= z + 1; bz++) for (int by = y - 1; by <= y + 1; by++) {
                if (!world.blockExists(bx, by, bz)) continue;
                Block block = world.getBlock(bx, by, bz);
                BambooKind species = BambooKind.plant(block, world.getBlockMetadata(bx, by, bz));
                if (species == null || !species.young(world, bx, by, bz)) continue;
                double distance = point.squareDistanceTo(bx + .5, by + .25, bz + .5);
                if (distance >= best || at(world, bx, by, bz) != null) continue;
                if (flask.getThrower() instanceof EntityPlayer player && !world.canMineBlock(player, bx, by, bz))
                    continue;
                best = distance;
                if (selected == null) selected = new MutatedShoot(world);
                selected.setPosition(bx + .5, by + .25, bz + .5);
                selected.kind = species;
                selected.culm = !species.shoot.equals(BambooKind.key(block));
            }
        return selected != null && world.spawnEntityInWorld(selected);
    }

    public static MutatedShoot at(World world, int x, int y, int z) {
        for (MutatedShoot mark : world
            .getEntitiesWithinAABB(MutatedShoot.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1)))
            if (!mark.isDead) return mark;
        return null;
    }

    public static final class Events {

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void broken(BlockEvent.BreakEvent event) {
            if (BambooKind.plant(event.block, event.blockMetadata) == null) return;
            MutatedShoot mark = at(event.world, event.x, event.y, event.z);
            if (mark != null) mark.setDead();
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void fertilize(BonemealEvent event) {
            if (!(event.world instanceof WorldServer world) || event.getResult() != Event.Result.DEFAULT) return;
            int x = event.x, y = event.y, z = event.z;
            int meta = world.getBlockMetadata(x, y, z);
            BambooKind kind = BambooKind.plant(event.block, meta);
            if (kind == null) return;
            MutatedShoot mark = at(world, x, y, z);
            if (mark == null || mark.kind != kind || mark.culm) return;
            if (kind == BambooKind.BIOMES_O_PLENTY && event.block instanceof IGrowable sapling) {
                // Vanilla's sapling stage bit would switch BOP bamboo (2) to pink cherry (10).
                if (sapling.func_149852_a(world, world.rand, x, y, z)) mark.hatch(world, x, y, z, event.block, 1);
                event.setResult(Event.Result.ALLOW);
            } else if (meta == 6 && kind.shoot.startsWith("adventuraarcanacore:bamboo_shoot_")) {
                // AA bone meal can advance twice, skipping the harvestable stage and generating a tree.
                world.setBlockMetadataWithNotify(x, y, z, 7, 2);
                event.setResult(Event.Result.ALLOW);
            }
        }
    }

    @Override
    public void onUpdate() {
        if (isDead || !(worldObj instanceof WorldServer world)) return;
        if (kind == null || !Config.dangles || !Config.dangleMutations) {
            setDead();
            return;
        }
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        Block plant = world.getBlock(x, y, z);
        String key = BambooKind.key(plant);
        int height = 1;
        boolean mature;
        if (!culm && kind.shoot.equals(key)) {
            int meta = world.getBlockMetadata(x, y, z);
            if (BambooKind.plant(plant, meta) != kind) {
                setDead();
                return;
            }
            mature = kind.ready(meta);
        } else if (key.equals(kind.stalk)) {
            while (y + height < world.getHeight() && world.getBlock(x, y + height, z) == plant) height++;
            mature = !culm || height >= kind.height;
        } else {
            setDead();
            return;
        }
        if (!mature) {
            if (rand.nextInt(50) == 0) particles(world, 2);
            return;
        }
        hatch(world, x, y, z, plant, height);
    }

    private void hatch(WorldServer world, int x, int y, int z, Block plant, int height) {
        Dangle dangle = new Dangle(world);
        dangle.setLocationAndAngles(posX, y, posZ, rand.nextFloat() * 360, 0);
        dangle.onSpawnWithEgg(null);
        dangle.variant(kind);
        dangle.func_110163_bv();
        if (!world.spawnEntityInWorld(dangle)) return;
        setDead();
        for (int i = height - 1; i >= 0; i--)
            if (world.getBlock(x, y + i, z) == plant) world.setBlockToAir(x, y + i, z);
        particles(world, 16);
    }

    private void particles(WorldServer world, int count) {
        world.func_147487_a("witchMagic", posX, posY + .22, posZ, count, .15, .15, .15, .02);
    }

    @Override
    protected void entityInit() {}

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        if (kind != null) tag.setString("Species", kind.id);
        tag.setBoolean("Culm", culm);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        kind = BambooKind.byId(tag.getString("Species"));
        culm = tag.getBoolean("Culm");
    }
}
