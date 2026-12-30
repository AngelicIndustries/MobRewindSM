package industries.angelic.mobrewindsm.client;

import java.util.Locale;

import net.coderbot.iris.gbuffer_overrides.matching.SpecialCondition;
import net.coderbot.iris.layer.GbufferPrograms;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import industries.angelic.behavioral.client.AnimationClock;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.grave.Breacher;
import industries.angelic.mobrewindsm.common.grave.GraveConstruct;
import industries.angelic.mobrewindsm.common.wild.Crimlin;
import industries.angelic.mobrewindsm.common.wild.Dangle;
import industries.angelic.mobrewindsm.common.wild.GadCloud;
import industries.angelic.mobrewindsm.common.wild.Gadlisk;
import industries.angelic.mobrewindsm.common.wild.Glowin;
import industries.angelic.mobrewindsm.common.wild.HeavyMob;
import industries.angelic.mobrewindsm.common.wild.Hellamander;
import industries.angelic.mobrewindsm.common.wild.IceMob;
import industries.angelic.mobrewindsm.common.wild.Istukan;
import industries.angelic.mobrewindsm.common.wild.Quake;
import industries.angelic.mobrewindsm.common.wild.Roe;
import industries.angelic.mobrewindsm.common.wild.Serene;
import industries.angelic.mobrewindsm.common.wild.Sorcerer;
import industries.angelic.mobrewindsm.common.wild.StoneGolem;
import industries.angelic.mobrewindsm.common.wild.TremorBomb;
import industries.angelic.mobrewindsm.common.wild.Viruleon;
import industries.angelic.mobrewindsm.common.wild.Voidrake;
import industries.angelic.mobrewindsm.common.wild.Wretch;
import industries.angelic.mobrewindsm.common.wild.Wrought;

/** Java model layers are decoded from the installed Skarrier jar on first render. */
public final class LayerRenderer extends RenderLiving {

    private static final boolean ANGELICA = Loader.isModLoaded("angelica");
    private final ResourceLocation base;

    public LayerRenderer(String name, float size) {
        super(new Model(name), size);
        base = skin(overlay(name) ? name + "_base" : name);
    }

    private static boolean overlay(String name) {
        return name.equals("grave_skull") || name.equals("grave_spike");
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partial) {
        if (entity instanceof GraveConstruct boss && !boss.isInvisible()) BossStatus.setBossStatus(boss, false);
        super.doRender(entity, x, y, z, yaw, partial);
    }

    private static ResourceLocation skin(String name) {
        return new ResourceLocation(MobRewindSM.MODID, "textures/entities/" + name + ".png");
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        if (entity instanceof Dangle mob && mob.variant() != null) return DangleSkin.texture(mob.variant(), base);
        return base;
    }

    private static final class Model extends ModelBase {

        private final String name;
        private LayerData mesh;
        private LayerClips clips;
        private LayerData.Bone look;
        private DangleFoliage foliage;
        private final ResourceLocation alpha, glow, shield;
        private static final ResourceLocation ACTION = skin("serene_action"), SERENE = skin("serene");
        private static final ResourceLocation CLAWS = skin("crimlin_phase2"), SWORD = skin("crimlin_sword");
        private static final ResourceLocation BLESSING = skin("istukan_buff"), CURSE = skin("istukan_debuff");
        private static final ResourceLocation IGNITED = skin("hellamander_ignited");
        private static final ResourceLocation[] TEETH = { skin("wretch_tooth3"), skin("wretch_tooth2"),
            skin("wretch_tooth1") };

        Model(String name) {
            this.name = name;
            alpha = skin(name + "_alpha");
            glow = skin(
                name.equals("breacher") || name.equals("wrought") ? name + "_alpha_fullbright"
                    : (overlay(name) || name.equals("healing_flesh")) ? name : name + "_fullbright");
            shield = skin(name + "_shields");
        }

        private void play(Entity entity, String clip, int frame, float age) {
            float time = AnimationClock.sample(entity, clip, frame, age - entity.ticksExisted);
            if (frame >= 0) clips.apply(clip, time, 1);
        }

        @Override
        public void render(Entity entity, float stride, float amount, float age, float yaw, float pitch, float unit) {
            if (mesh == null) {
                mesh = new LayerData(this, "Model" + name);
                look = switch (name) {
                    case "voidrake" -> mesh.bones.get("neck1");
                    case "wretch" -> mesh.bones.get("headmain1");
                    case "crimlin", "frost", "freeze", "gadlisk", "quake", "roe", "serene", "wrought", "grave_construct", "grave_construct_phase_melee", "grave_construct_phase_ranged", "grave_totem", "grave_totem_melee", "grave_totem_ranged" -> mesh.bones
                        .get("head1");
                    default -> null;
                };
                if (!name.startsWith("grave_skull") && !name.equals("healing_flesh") && !name.equals("gad_cloud"))
                    clips = new LayerClips(mesh, name + "Animation");
            }
            for (LayerData.Bone bone : mesh.bones.values()) bone.reset();
            if (entity instanceof Istukan mob) {
                clips.apply("idle", age * .5F, 1);
                clips.apply("walk", stride * 6, Math.min(1, amount * 6));
                play(mob, "effect", mob.castTick() - 2, age);
            } else if (entity instanceof Sorcerer mob) {
                play(mob, "casting", mob.castTick() - 1, age);
                if (mob.isSwingInProgress) clips.apply("attack", mob.swingProgressInt + age - mob.ticksExisted, 1);
                if (mob.ridingEntity != null) clips.apply("sitting", age, 1);
                clips.apply("walk", stride, Math.min(1, amount * 1.1F));
            } else if (entity instanceof StoneGolem mob) {
                clips.apply("idle", age, 1);
                clips.apply("walk", stride * 2, Math.min(1, amount * 2));
                if (mob.isSitting()) clips.apply("sit", age, 1);
            } else if (entity instanceof Quake mob) {
                clips.apply("idle", age * .5F, 1);
                clips.apply("walk", stride * 1.4F, Math.min(1, amount * 4));
                play(mob, "attack", mob.stompTick() - 1, age);
            } else if (entity instanceof TremorBomb.Lit mob) {
                play(mob, "explosion", mob.fuse(), age);
            } else if (entity instanceof Viruleon mob) {
                clips.apply("idle", age, 1);
                clips.apply("walk", stride, Math.min(1, amount * 2));
                if (mob.pursuing()) clips.apply("run", stride, Math.min(1, amount * 2));
                if (mob.isSwingInProgress) clips.apply("attack", mob.swingProgressInt + age - mob.ticksExisted, 1);
                if (mob.action() == HeavyMob.Action.TAILSTRIKE)
                    clips.apply("tailstrike", Math.max(0, mob.elapsed() + age - mob.ticksExisted), 1);
            } else if (entity instanceof Voidrake mob) {
                clips.apply("flying", age, 1);
                clips.apply("flying", stride * 2, Math.min(1, amount * 2));
                if (mob.action() != HeavyMob.Action.IDLE) clips.apply(
                    mob.action()
                        .name()
                        .toLowerCase(Locale.ROOT),
                    Math.max(0, mob.elapsed() + age - mob.ticksExisted),
                    1);
                if (mob.isSwingInProgress) clips.apply("bite", mob.swingProgressInt + age - mob.ticksExisted, 1);
            } else if (entity instanceof IceMob mob) {
                clips.apply("idle", age, 1);
                float speed = mob instanceof IceMob.Frost ? 1 : 2;
                clips.apply("walk", stride * speed, Math.min(1, amount * speed));
                if (mob.isSwingInProgress && mob instanceof IceMob.Freeze)
                    clips.apply("attack", mob.swingProgressInt + age - mob.ticksExisted, 1);
                if (mob.action() != HeavyMob.Action.IDLE) clips.apply(
                    mob.action()
                        .name()
                        .toLowerCase(Locale.ROOT),
                    Math.max(0, mob.elapsed() + age - mob.ticksExisted),
                    1);
            } else if (entity instanceof HeavyMob mob && (mob instanceof Wrought || mob instanceof Wretch)) {
                boolean wrought = mob instanceof Wrought;
                if (!wrought || (amount < .01F && mob.action() == HeavyMob.Action.IDLE))
                    clips.apply("idle", wrought ? age : age * .6F, 1);
                clips.apply("walk", stride * (wrought ? 2.2F : 2), Math.min(1, amount * (wrought ? 1.6F : 2)));
                if (mob.action() != HeavyMob.Action.IDLE) {
                    String clip = switch (mob.action()) {
                        case STRIKE -> "attack_base1";
                        case WINDUP -> "shield_windup";
                        case SHIELD -> "shield_stance";
                        case BASH -> "shield_bash";
                        default -> mob.action()
                            .name()
                            .toLowerCase(Locale.ROOT);
                    };
                    clips.apply(clip, Math.max(0, mob.elapsed() + age - entity.ticksExisted), 1);
                }
            } else if (clips != null) clips.apply("idle", age, 1);
            if (entity instanceof GraveConstruct boss) {
                clips.apply("walk", stride, Math.min(1, amount * 3));
                if (boss.action() != GraveConstruct.Action.IDLE) clips.apply(
                    boss.action()
                        .name()
                        .toLowerCase(Locale.ROOT),
                    Math.max(0, boss.actionTime() + age - entity.ticksExisted),
                    1);
                if (boss.showsShield()) clips.apply("shields", age, 1);
            }
            if (entity instanceof Glowin) clips.apply("walk", stride * 3, Math.min(1, amount * 3));
            if (entity instanceof Roe roe && roe.pursuing()) clips.apply("fly", age, 1);
            if (entity instanceof Gadlisk mob) {
                if (mob.pursuing()) clips.apply("fly", age, 1);
                if (mob.isSwingInProgress) clips.apply("attack", mob.swingProgressInt + age - mob.ticksExisted, 1);
            }
            if (entity instanceof Serene mob) {
                clips.apply("walk", stride * 1.2F, Math.min(1, amount * 1.4F));
                play(mob, "action", mob.actionTick() - 1, age);
            }
            if (entity instanceof Crimlin mob) {
                if (mob.claws() && mob.pursuing() && amount > .001F) clips.apply("run", age * .8F, 1);
                else clips.apply("walk", stride * (mob.claws() ? 2 : 1.5F), Math.min(1, amount * 3));
                if (mob.action() == HeavyMob.Action.STRIKE)
                    clips.apply("attack_sword", mob.elapsed() + age - mob.ticksExisted, 1);
                if (mob.claws() && mob.isSwingInProgress)
                    clips.apply("attack_claws", mob.swingProgressInt + age - mob.ticksExisted, 1);
            }
            if (entity instanceof Hellamander mob) {
                if (mob.swimming()) clips.apply("swim", age * 2, 1);
                else if (mob.pursuing()) {
                    if (amount > .001F) clips.apply("run", age * 2, 1);
                } else clips.apply("walk", stride * 4, Math.min(1, amount * 4));
                if (mob.action() == HeavyMob.Action.BREATH)
                    clips.apply("breath", mob.elapsed() + age - mob.ticksExisted, 1);
                if (mob.isSwingInProgress) clips.apply("bite", mob.swingProgressInt + age - mob.ticksExisted, 1);
            }
            if (entity instanceof Dangle mob) {
                if (foliage == null) foliage = new DangleFoliage(this, mesh);
                foliage.show(mob.variant() != null);
                clips.apply("walk", stride, Math.min(1, amount * 2));
                if (mob.isSwingInProgress) clips.apply("attack", mob.swingProgressInt + age - mob.ticksExisted, 1);
            }
            if (entity instanceof Breacher mob) {
                if (mob.isSwingInProgress) clips.apply("attack", mob.swingProgressInt + age - mob.ticksExisted, 1);
                clips.apply("walk", stride, Math.min(1, amount));
            }
            // Skarrier applies these absolute angles after the keyframes.
            if (look != null) {
                look.rotateAngleY = (float) Math.toRadians(yaw);
                look.rotateAngleX = (float) Math.toRadians(pitch);
            }
            if (entity instanceof Voidrake || entity instanceof Gadlisk || entity instanceof Serene)
                WingClearance.apply((EntityLiving) entity, mesh, age - entity.ticksExisted);
            mesh.root.render(unit);
            if (entity.isInvisible() || !GL11.glIsEnabled(GL11.GL_TEXTURE_2D)) return;
            if (entity instanceof Istukan mob) {
                if (mob.castTick() >= 110) layer(mob.blessing() ? BLESSING : CURSE, unit, true);
                return;
            }
            if (entity instanceof Serene mob) {
                if (mob.showsAura()) layer(ACTION, unit, true);
                layer(SERENE, unit, true);
                return;
            }
            if (entity instanceof Crimlin mob) {
                layer(mob.claws() ? CLAWS : SWORD, unit, false);
                return;
            }
            if (entity instanceof Hellamander mob) {
                if (mob.ignited()) layer(IGNITED, unit, true);
                return;
            }
            if (entity instanceof Wretch wretch) {
                for (int i = 0; i < wretch.teeth(); i++) layer(TEETH[i], unit, false);
            }
            if (!(entity instanceof Sorcerer || entity instanceof StoneGolem
                || entity instanceof Quake
                || entity instanceof TremorBomb.Lit
                || entity instanceof Breacher
                || entity instanceof Wrought
                || entity instanceof IceMob.Frost
                || entity instanceof Dangle
                || entity instanceof GadCloud
                || entity instanceof Gadlisk)) {
                layer(glow, unit, !name.equals("grave_spike"));
                if (entity instanceof GraveConstruct boss && boss.showsShield()) layer(shield, unit, true);
            }
            if (entity instanceof AlphaMob mob && mob.alpha()) {
                layer(alpha, unit, false);
                layer(glow, unit, true);
            }
        }

        private void layer(ResourceLocation texture, float unit, boolean bright) {
            LayerRenderer.layer(mesh, texture, unit, bright);
        }
    }

    static void layer(LayerData mesh, ResourceLocation texture, float unit, boolean bright) {
        boolean eyes = bright && ANGELICA && shaders();
        if (eyes && shadowPass()) return;
        float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_CURRENT_BIT
                | GL11.GL_TEXTURE_BIT
                | GL11.GL_DEPTH_BUFFER_BIT);
        try {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(texture);
            if (bright) {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
                GL11.glDisable(GL11.GL_ALPHA_TEST);
                GL11.glDepthMask(false);
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
            }
            GL11.glColor4f(1, 1, 1, 1);
            if (eyes) beginEyes();
            try {
                mesh.root.render(unit);
            } finally {
                if (eyes) endEyes();
            }
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
            GL11.glPopAttrib();
        }
    }

    @Optional.Method(modid = "angelica")
    private static boolean shaders() {
        return IrisApi.getInstance()
            .isShaderPackInUse();
    }

    @Optional.Method(modid = "angelica")
    private static boolean shadowPass() {
        return IrisApi.getInstance()
            .isRenderingShadowPass();
    }

    @Optional.Method(modid = "angelica")
    private static void beginEyes() {
        GbufferPrograms.setupSpecialRenderCondition(SpecialCondition.ENTITY_EYES);
    }

    @Optional.Method(modid = "angelica")
    private static void endEyes() {
        GbufferPrograms.teardownSpecialRenderCondition();
    }
}
