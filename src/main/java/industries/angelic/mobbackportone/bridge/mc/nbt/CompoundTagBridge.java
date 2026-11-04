package industries.angelic.mobbackportone.bridge.mc.nbt;

import net.minecraft.nbt.NBTTagCompound;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

@BridgeFor(value = "net/minecraft/nbt/CompoundTag", target = "net/minecraft/nbt/NBTTagCompound")
public final class CompoundTagBridge {

    private CompoundTagBridge() {}

    public static NBTTagCompound new$() {
        return new NBTTagCompound();
    }

    /** putDouble */
    public static void m_128347_(NBTTagCompound tag, String key, double value) {
        tag.setDouble(key, value);
    }

    /** putString */
    public static void m_128359_(NBTTagCompound tag, String key, String value) {
        tag.setString(key, value);
    }

    /** putBoolean */
    public static void m_128379_(NBTTagCompound tag, String key, boolean value) {
        tag.setBoolean(key, value);
    }

    /** putInt */
    public static void m_128405_(NBTTagCompound tag, String key, int value) {
        tag.setInteger(key, value);
    }

    /** contains(String) */
    public static boolean m_128441_(NBTTagCompound tag, String key) {
        return tag.hasKey(key);
    }

    /** getInt */
    public static int m_128451_(NBTTagCompound tag, String key) {
        return tag.getInteger(key);
    }

    /** getDouble */
    public static double m_128459_(NBTTagCompound tag, String key) {
        return tag.getDouble(key);
    }

    /** getString */
    public static String m_128461_(NBTTagCompound tag, String key) {
        return tag.getString(key);
    }

    /** getBoolean */
    public static boolean m_128471_(NBTTagCompound tag, String key) {
        return tag.getBoolean(key);
    }
}
