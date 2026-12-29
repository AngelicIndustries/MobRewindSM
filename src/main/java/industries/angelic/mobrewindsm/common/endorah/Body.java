package industries.angelic.mobrewindsm.common.endorah;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.common.ModernSound;

public final class Body extends Endorah {

    private final Endorah[] heads = new Endorah[3];
    private final NBTTagCompound[] pending = new NBTTagCompound[3];
    private final int[] growth = new int[3];
    private boolean collapsing;

    public Body(World world) {
        super(world, 3.6F, 5.5F);
    }

    boolean alive(int slot) {
        return heads[slot] != null && heads[slot].isEntityAlive();
    }

    void regenerate(int ticks, int amplifier) {
        addPotionEffect(new PotionEffect(Potion.regeneration.id, ticks, amplifier));
        for (Endorah head : heads) if (head != null && head.isEntityAlive())
            head.addPotionEffect(new PotionEffect(Potion.regeneration.id, ticks, amplifier));
    }

    void link() {
        double yaw = Math.toRadians(renderYawOffset);
        for (int i = 0; i < 3; i++) {
            if (heads[i] != null && !alive(i)) {
                heads[i] = null;
                if (i != 0) growth[i] = 660;
            }
            if (heads[i] != null && !present(heads[i])) {
                // Its chunk unloaded without the body's: grow the same head again.
                pending[i] = new NBTTagCompound();
                heads[i].writeToNBT(pending[i]);
                heads[i] = null;
            }
            if (growth[i] > 0 && --growth[i] > 0) continue;
            Endorah head = heads[i];
            if (head == null) head = i == 0 ? new Main(worldObj) : i == 1 ? new Melee(worldObj) : new Ranged(worldObj);
            double x = posX + Math.cos(yaw) * head.neckOffset(), y = posY + head.neckHeight(),
                z = posZ + Math.sin(yaw) * head.neckOffset();
            if (heads[i] == null) {
                head.attach(this);
                if (pending[i] != null) head.readFromNBT(pending[i]);
                else if (i != 0) head.start(Combat.Action.BIRTH);
                head.setLocationAndAngles(x, y, z, rotationYaw, 0);
                if (!worldObj.spawnEntityInWorld(head)) continue;
                if (pending[i] == null && i != 0) head.playSound(ModernSound.DRAGON_ROAR.id, 2, .75F);
                heads[i] = head;
                pending[i] = null;
            } else head.setPosition(x, y, z);
        }
    }

    void collapse(DamageSource source) {
        if (dead || collapsing) return;
        collapsing = true;
        try {
            setHealth(0);
            onDeath(source);
        } finally {
            collapsing = false;
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        if (dead) return;
        super.onDeath(source);
        if (!dead || worldObj.isRemote) return;
        for (Endorah head : heads) if (head != null && head.isEntityAlive()) {
            if (collapsing) head.setDead();
            else head.release();
        }
    }

    @Override
    public void setDead() {
        if (heads != null) for (Endorah head : heads) if (head != null) head.setDead();
        super.setDead();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        for (int i = 0; i < 3; i++) {
            if (alive(i)) {
                NBTTagCompound saved = new NBTTagCompound();
                heads[i].writeToNBT(saved);
                tag.setTag("Head" + i, saved);
            } else if (pending[i] != null) tag.setTag("Head" + i, pending[i]);
            else if (i != 0) tag.setInteger("Grow" + i, heads[i] != null ? 660 : growth[i]);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        for (int i = 0; i < 3; i++) {
            if (heads[i] != null) heads[i].setDead();
            heads[i] = null;
            pending[i] = tag.hasKey("Head" + i) ? tag.getCompoundTag("Head" + i) : null;
            growth[i] = tag.getInteger("Grow" + i);
        }
    }
}
