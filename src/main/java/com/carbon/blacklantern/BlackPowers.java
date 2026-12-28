package com.carbon.blacklantern;

import dev.amble.core.ringpowers.LanternCorps;
import dev.amble.core.ringpowers.RedBlood;
import dev.amble.core.ringpowers.RingPower;
import dev.amble.core.ringpowers.RingPowerRegistry;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class BlackPowers {
    public static List<RingPower<?>> of(Player player) {
        List<RingPower<?>> powers = new ArrayList<>();
        for (RingPower<?> power : RingPowerRegistry.forCorps(LanternCorps.RED)) {
            if (!redOnly(power)) powers.add(power);
        }

        powers.add(HeartRip.POWER);

        if (BlackSouls.flowing(player)) {
            for (RingPower<?> power : RedBlood.borrowed()) if (!powers.contains(power)) powers.add(power);
        }

        return List.copyOf(powers);
    }

    private static boolean redOnly(RingPower<?> power) {
        return Arrays.stream(LanternCorps.values())
                .filter(corps -> corps != LanternCorps.RED && corps != LanternCorps.WHITE)
                .noneMatch(power::isAvailableTo);
    }

    private BlackPowers() {}
}
