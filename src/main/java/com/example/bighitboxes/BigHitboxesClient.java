package com.example.bighitboxes;

import com.example.bighitboxes.gui.ModuleScreen;
import com.example.bighitboxes.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class BigHitboxesClient implements ClientModInitializer {
	public static final String MOD_ID = "bighitboxes";

	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

	private static KeyMapping openKey;

	@Override
	public void onInitializeClient() {
		ModuleManager manager = ModuleManager.get(); // loads config

		openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.bighitboxes.open",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_RIGHT_SHIFT,
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openKey.consumeClick()) {
				if (client.player != null) {
					client.gui.setScreen(new ModuleScreen());
				}
			}
			if (client.player != null && client.level != null) {
				manager.tick();
			}
		});
	}
}
