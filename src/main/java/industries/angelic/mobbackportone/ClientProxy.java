package industries.angelic.mobbackportone;

import net.minecraft.client.Minecraft;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobbackportone.bridge.runtime.ModernRuntime;
import industries.angelic.mobbackportone.client.ConvertedResourcePack;
import industries.angelic.mobbackportone.core.SourceBootstrap;
import industries.angelic.mobbackportone.mixins.early.minecraft.client.AccessorMinecraft;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        if (SourceBootstrap.getStatus() == SourceBootstrap.Status.READY) {
            // Before the first resource reload, which comes after pre-init
            ((AccessorMinecraft) Minecraft.getMinecraft()).mobbackportone$getDefaultResourcePacks()
                .add(new ConvertedResourcePack(SourceBootstrap.getCacheJar()));
            ModernRuntime.bootClient();
        }
    }
}
