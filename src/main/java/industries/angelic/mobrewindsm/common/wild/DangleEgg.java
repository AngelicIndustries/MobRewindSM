package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;

final class DangleEgg extends ItemMobSpawnEgg {

    private final BambooKind kind;

    static void register(BambooKind kind) {
        String id = kind == null ? "dangle" : "dangle_" + kind.id;
        DangleEgg egg = new DangleEgg(kind);
        egg.setUnlocalizedName("spawn_egg_" + id);
        WildMobs.egg(id, egg);
    }

    private DangleEgg(BambooKind kind) {
        super(
            MobRewindSM.MODID,
            "dangle",
            kind == null ? -10838965 : kind.color,
            -3672696,
            Dangle::new,
            () -> Config.spawnEggs && Config.dangles);
        this.kind = kind;
    }

    @Override
    protected void onSpawn(EntityLiving entity) {
        ((Dangle) entity).variant(kind);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx,
        float hy, float hz) {
        if (!super.onItemUse(stack, player, world, x, y, z, side, hx, hy, hz)) return false;
        if (!world.isRemote && world.getBlock(x, y, z) == Blocks.mob_spawner
            && world.getTileEntity(x, y, z) instanceof TileEntityMobSpawner tile) {
            // All variants share an entity ID. A spawner also needs the species in its spawn data.
            NBTTagCompound tag = new NBTTagCompound();
            tile.writeToNBT(tag);
            tag.setString("EntityId", entityName);
            tag.removeTag("SpawnPotentials");
            if (kind == null) tag.removeTag("SpawnData");
            else {
                NBTTagCompound data = new NBTTagCompound();
                data.setString("BambooSpecies", kind.id);
                tag.setTag("SpawnData", data);
            }
            tile.readFromNBT(tag);
            tile.markDirty();
            world.markBlockForUpdate(x, y, z);
        }
        return true;
    }
}
