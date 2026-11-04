package industries.angelic.mobbackportone.mixins.early.minecraft.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface AccessorMinecraft {

    @Accessor("defaultResourcePacks")
    List<IResourcePack> mobbackportone$getDefaultResourcePacks();
}
