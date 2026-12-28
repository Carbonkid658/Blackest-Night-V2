package com.carbon;

import com.carbon.blacklantern.BlackLanternBlocks;
import com.carbon.blacklantern.BlackLanternConfig;
import com.carbon.blacklantern.BlackPath;
import com.carbon.blacklantern.BlackSouls;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlackestNightV2 implements ModInitializer {
	public static final String MOD_ID = "blacklantern";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		BlackLanternConfig.load();
		BlackLanternBlocks.init();
		BlackSouls.init();
		BlackPath.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
