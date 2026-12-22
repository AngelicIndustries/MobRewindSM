package industries.angelic.mobrewindsm.common;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.MobRewindSM;

public final class LeechingTouch extends Potion {

    private static final ResourceLocation ICON = new ResourceLocation(
        MobRewindSM.MODID,
        "textures/mob_effect/leeching_touch.png");

    public LeechingTouch(int id) {
        super(id, false, 0x6a0707);
        setPotionName("potion.mobrewindsm.leeching_touch");
    }

    @SubscribeEvent
    public void onHit(LivingHurtEvent event) {
        if (event.entityLiving.worldObj.isRemote || !(event.source.getEntity() instanceof EntityPlayer player)) return;
        PotionEffect effect = player.getActivePotionEffect(this);
        if (effect == null) return;
        // 1.7.10 has no attack strength meter, so use the successful hurt event.
        player.heal(1F + effect.getAmplifier());
        event.entityLiving.worldObj.playSoundAtEntity(event.entityLiving, ModernSound.SILVERFISH_HURT.id, 0.3F, 0.6F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
        mc.getTextureManager()
            .bindTexture(ICON);
        GL11.glColor4f(1, 1, 1, 1);
        Gui.func_146110_a(x + 6, y + 7, 0, 0, 18, 18, 18, 18);
    }
}
