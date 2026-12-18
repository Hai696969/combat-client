package com.example.bighitboxes.gui;

import com.example.bighitboxes.module.Module;
import com.example.bighitboxes.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Main menu: one row per module with an on/off toggle and a settings button. */
public class ModuleScreen extends Screen {
	private static final int ROW = 24;

	public ModuleScreen() {
		super(Component.literal("Combat Client"));
	}

	@Override
	protected void init() {
		ModuleManager mm = ModuleManager.get();
		int total = mm.modules.size();
		int top = this.height / 2 - (total * ROW) / 2 - 10;
		int left = this.width / 2 - 110;

		int y = top;
		for (Module m : mm.modules) {
			this.addRenderableWidget(Button.builder(label(m), b -> {
				m.toggle();
				b.setMessage(label(m));
			}).bounds(left, y, 160, 20).build());

			if (!m.settings.isEmpty()) {
				this.addRenderableWidget(Button.builder(Component.literal("Edit"),
						b -> this.minecraft.gui.setScreen(new SettingsScreen(this, m)))
						.bounds(left + 164, y, 56, 20).build());
			}
			y += ROW;
		}

		this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
				.bounds(left, y + 6, 220, 20).build());
	}

	private static Component label(Module m) {
		return Component.literal(m.name + ": " + (m.enabled ? "ON" : "OFF"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		String title = "Combat Client";
		int total = ModuleManager.get().modules.size();
		int top = this.height / 2 - (total * ROW) / 2 - 10;
		graphics.text(this.font, title, this.width / 2 - this.font.width(title) / 2, top - 16, 0xFFFFFFFF, true);
	}

	@Override
	public void removed() {
		ModuleManager.get().save();
	}
}
