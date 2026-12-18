package com.example.bighitboxes.module.modules;

import com.example.bighitboxes.module.Module;
import com.example.bighitboxes.module.Setting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class HitboxesModule extends Module {
	public final Setting size = add(Setting.num("Expand (blocks)", 0.5, 0, 64));
	public final Setting playersOnly = add(Setting.bool("Players only", true));

	public HitboxesModule() {
		super("Hitboxes", "Makes other entities easier to hit by enlarging their targeting box.");
	}

	/** Returns the pick radius to use for this entity, or -1 if vanilla should be used. */
	public float radiusFor(Entity e) {
		if (!enabled || size.getNum() <= 0) return -1;
		if (e == mc.player) return -1;
		if (playersOnly.getBool() && !(e instanceof Player)) return -1;
		return (float) size.getNum();
	}
}
