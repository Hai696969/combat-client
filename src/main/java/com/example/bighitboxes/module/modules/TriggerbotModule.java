package com.example.bighitboxes.module.modules;

import com.example.bighitboxes.module.Module;
import com.example.bighitboxes.module.Setting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public class TriggerbotModule extends Module {
	public final Setting playersOnly = add(Setting.bool("Players only", true));
	public final Setting waitForCooldown = add(Setting.bool("Wait for attack cooldown", true));

	public TriggerbotModule() {
		super("Triggerbot", "Attacks automatically when your crosshair is on a target.");
	}

	@Override
	public void onTick() {
		if (mc.player == null || mc.gameMode == null) return;
		if (!(mc.hitResult instanceof EntityHitResult hit)) return;

		Entity target = hit.getEntity();
		if (!(target instanceof LivingEntity living) || target == mc.player || !living.isAlive()) return;
		if (playersOnly.getBool() && !(target instanceof Player)) return;
		if (waitForCooldown.getBool() && mc.player.getAttackStrengthScale(0.5f) < 1.0f) return;

		mc.gameMode.attack(mc.player, target);
		mc.player.swing(InteractionHand.MAIN_HAND);
	}
}
