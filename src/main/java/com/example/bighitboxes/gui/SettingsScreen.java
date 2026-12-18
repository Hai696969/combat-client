package com.example.bighitboxes.gui;

import com.example.bighitboxes.module.Module;
import com.example.bighitboxes.module.ModuleManager;
import com.example.bighitboxes.module.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Generic settings page: toggles for booleans, slider + exact text box for numbers. */
public class SettingsScreen extends Screen {
	private static final int ROW = 24;

	private final Screen parent;
	private final Module module;

	public SettingsScreen(Screen parent, Module module) {
		super(Component.literal(module.name));
		this.parent = parent;
		this.module = module;
	}

	@Override
	protected void init() {
		int total = module.settings.size();
		int top = this.height / 2 - (total * ROW) / 2 - 10;
		int left = this.width / 2 - 110;

		int y = top;
		for (Setting s : module.settings) {
			if (s.isBool) {
				this.addRenderableWidget(Button.builder(boolLabel(s), b -> {
					s.setBool(!s.getBool());
					b.setMessage(boolLabel(s));
				}).bounds(left, y, 220, 20).build());
			} else {
				EditBox box = new EditBox(this.font, left + 154, y, 66, 20, Component.literal(s.name));
				box.setMaxLength(7);
				box.setFilter(t -> t.matches("\\d{0,2}(\\.\\d{0,3})?"));
				box.setValue(format(s.getNum()));

				NumberSlider slider = new NumberSlider(left, y, 150, 20, s, box);
				box.setResponder(text -> {
					if (slider.updatingBox) return;
					try {
						s.setNum(Double.parseDouble(text));
						slider.syncFromSetting();
					} catch (NumberFormatException ignored) {
						// empty or "." while typing
					}
				});
				this.addRenderableWidget(slider);
				this.addRenderableWidget(box);
			}
			y += ROW;
		}

		this.addRenderableWidget(Button.builder(Component.literal("Back"), b -> this.onClose())
				.bounds(left, y + 6, 220, 20).build());
	}

	private static Component boolLabel(Setting s) {
		return Component.literal(s.name + ": " + (s.getBool() ? "ON" : "OFF"));
	}

	private static String format(double v) {
		if (v == Math.floor(v)) return String.valueOf((long) v);
		return String.format("%.2f", v).replaceAll("0+$", "").replaceAll("\\.$", "");
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int total = module.settings.size();
		int top = this.height / 2 - (total * ROW) / 2 - 10;
		graphics.text(this.font, module.name, this.width / 2 - this.font.width(module.name) / 2, top - 28, 0xFFFFFFFF, true);
		graphics.text(this.font, module.description, this.width / 2 - this.font.width(module.description) / 2,
				top - 14, 0xFFAAAAAA, false);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(parent);
	}

	@Override
	public void removed() {
		ModuleManager.get().save();
	}

	private static class NumberSlider extends AbstractSliderButton {
		private final Setting setting;
		private final EditBox box;
		boolean updatingBox = false;

		NumberSlider(int x, int y, int w, int h, Setting setting, EditBox box) {
			super(x, y, w, h, Component.empty(), norm(setting));
			this.setting = setting;
			this.box = box;
			updateMessage();
		}

		private static double norm(Setting s) {
			return (s.getNum() - s.min) / (s.max - s.min);
		}

		void syncFromSetting() {
			this.value = norm(setting);
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(setting.name + ": " + format(setting.getNum())));
		}

		@Override
		protected void applyValue() {
			double v = setting.min + this.value * (setting.max - setting.min);
			setting.setNum(Math.round(v * 20.0) / 20.0); // 0.05 steps
			updatingBox = true;
			box.setValue(format(setting.getNum()));
			updatingBox = false;
			updateMessage();
		}
	}
}
