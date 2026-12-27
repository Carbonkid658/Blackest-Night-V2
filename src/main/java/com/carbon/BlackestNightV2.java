package com.carbon;

import com.carbon.blacklantern.Souls;
import com.carbon.client.SoulsHud;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlackestNightV2 implements ModInitializer {
	public static final String MOD_ID = "blackest-night-v2";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		Souls.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
