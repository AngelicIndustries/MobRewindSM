package industries.angelic.mobbackportone.bridge.mc.world.level.block.state;

import net.minecraft.block.Block;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** A block with its metadata, standing in for a 1.20 block state. */
@Mirrors("net/minecraft/world/level/block/state/BlockState")
public final class BlockState {

    public final Block block;
    public final int meta;

    public BlockState(Block block, int meta) {
        this.block = block;
        this.meta = meta;
    }
}
