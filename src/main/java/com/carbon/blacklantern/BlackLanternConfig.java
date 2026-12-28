package com.carbon.blacklantern;

import com.carbon.BlackestNightV2;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.fixes.ScoreboardDisplayNameFix;
import org.apache.logging.log4j.core.pattern.AbstractStyleNameConverter;
import org.jspecify.annotations.NonNull;


public class BlackLanternConfig extends Config {

    public static BlackLanternConfig instance;

    public BlackLanternConfig() {
        super(BlackestNightV2.id("server"), "", BlackestNightV2.MOD_ID, "server");
    }

    public ConfigGroup blackLantern = new ConfigGroup("blackLantern");
    @ValidatedInt.Restrict(min = 1, max = 5000)
    public int chargePerPlayer = 200;
    @ValidatedInt.Restrict(min = 1, max = 5000)
    public int chargePerMob = 100;
    @ValidatedInt.Restrict(min = 1, max = 100)
    public int soulsPerKill = 10;
    @ValidatedInt.Restrict(min = 1, max = 100)
    public int heartRipHealthPercent = 30;
    @ValidatedInt.Restrict(min = 1, max = 100)
    public int heartRipBonusPercent = 10;

    public static BlackLanternConfig get() {
        return instance;
    }

    public static void load() {
        instance= ConfigApiJava.registerAndLoadConfig(BlackLanternConfig::new, RegisterType.BOTH);
    }

}
