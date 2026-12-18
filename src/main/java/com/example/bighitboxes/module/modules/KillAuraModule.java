package com.example.bighitboxes.module.modules;

import com.example.bighitboxes.module.Module;
import com.example.bighitboxes.module.Setting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class KillAuraModule extends Module {
	public final Setting range = add(Setting.num("Range", 3.0, 0.5, 6.0));
	public final Setting playersOnly = add(Setting.bool("Players only", true));
	public final Setting waitForCooldown = add(Setting.bool("Wait for attack cooldown", true));
	public final Setting rotate = add(Setting.bool("Face target", false));

	public KillAuraModule() {
		super("Kill Aura", "Attacks the closest valid target within range.");
	}

	@Override
	public void onTick() {
		if (mc.player == null || mc.level == null || mc.gameMode == null) return;
		if (!mc.player.isAlive()) return;
		if (waitForCooldown.getBool() && mc.player.getAttackStrengthScale(0.5f) < 1.0f) return;

		Entity best = null;
		double bestDist = range.getNum();
		for (Entity e : mc.level.entitiesForRendering()) {
			if (e == mc.player || !(e instanceof LivingEntity le) || !le.isAlive() || e.isSpectator()) continue;
			if (playersOnly.getBool() && !(e instanceof Player)) continue;
			double d = mc.player.distanceTo(e);
			if (d <= bestDist) {
				bestDist = d;
				best = e;
			}
		}
		if (best == null) return;

		if (rotate.getBool()) {
			Vec3 eye = mc.player.getEyePosition();
			Vec3 to = best.getBoundingBox().getCenter();
			double dx = to.x - eye.x;
			double dy = to.y - eye.y;
			double dz = to.z - eye.z;
			double flat = Math.sqrt(dx * dx + dz * dz);
			mc.player.setYRot((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
			mc.player.setXRot((float) -Math.toDegrees(Math.atan2(dy, flat)));
		}

		mc.gameMode.attack(mc.player, best);
		mc.player.swing(InteractionHand.MAIN_HAND);
	}
}
