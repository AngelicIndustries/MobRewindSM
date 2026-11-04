package industries.angelic.mobbackportone.mixins.early.minecraft;

import net.minecraft.entity.DataWatcher;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(DataWatcher.class)
public interface AccessorDataWatcher {

    @Invoker("getWatchedObject")
    DataWatcher.WatchableObject mobbackportone$getWatchedObject(int id);
}
