package com.example.bighitboxes.module;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
	protected final Minecraft mc = Minecraft.getInstance();

	public final String name;
	public final String description;
	public final List<Setting> settings = new ArrayList<>();
	public boolean enabled = false;

	protected Module(String name, String description) {
		this.name = name;
		this.description = description;
	}

	protected Setting add(Setting s) {
		settings.add(s);
		return s;
	}

	/** Called every client tick while the module is enabled. */
	public void onTick() {}

	public void toggle() {
		enabled = !enabled;
	}
}
