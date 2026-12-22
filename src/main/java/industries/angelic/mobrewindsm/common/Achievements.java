package industries.angelic.mobrewindsm.common;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.stats.Achievement;
import net.minecraftforge.common.AchievementPage;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.wild.OuterEnd;

public final class Achievements {

    public static final Achievement GRAB = new Achievement(
        "achievement.mobrewindsm.grab_that",
        "mobrewindsm.grab_that",
        0,
        0,
        Blocks.tnt,
        null);
    public static final Achievement FAST_FOOD = new Achievement(
        "achievement.mobrewindsm.fast_food",
        "mobrewindsm.fast_food",
        -2,
        0,
        SlitherItems.COOKED,
        null);
    public static final Achievement ROE = new Achievement(
        "achievement.mobrewindsm.its_roe",
        "mobrewindsm.its_roe",
        2,
        0,
        OuterEnd.COOKED,
        null);

    private Achievements() {}

    public static void register() {
        List<Achievement> page = new ArrayList<>();
        if (Config.trawlers) page.add(GRAB);
        if (Config.slithers && Config.slitherFood) page.add(FAST_FOOD);
        if (Config.roes) page.add(ROE);
        if (page.isEmpty()) return;
        for (Achievement achievement : page) achievement.registerStat();
        AchievementPage
            .registerAchievementPage(new AchievementPage(MobRewindSM.MODNAME, page.toArray(new Achievement[0])));
    }

    public static void award(EntityPlayer player, Achievement achievement) {
        if (!Config.achievements || !(player instanceof EntityPlayerMP server)
            || server.func_147099_x() == null
            || server.func_147099_x()
                .hasAchievementUnlocked(achievement))
            return;
        server.triggerAchievement(achievement);
        // Forge allows other mods to cancel the unlock.
        if (server.func_147099_x()
            .hasAchievementUnlocked(achievement)) server.addExperience(20);
    }
}
