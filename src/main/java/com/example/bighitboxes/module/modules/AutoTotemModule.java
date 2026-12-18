package com.example.bighitboxes.module.modules;

import com.example.bighitboxes.module.Module;
import com.example.bighitboxes.module.Setting;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoTotemModule extends Module {
	public final Setting delay = add(Setting.num("Delay (ticks)", 4, 0, 20));

	private int cooldown = 0;

	public AutoTotemModule() {
		super("Auto Totem", "Keeps a Totem of Undying in your off-hand.");
	}

	@Override
	public void onTick() {
		if (mc.player == null || mc.gameMode == null) return;
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		// Only act when the player's own inventory menu is the active one.
		if (mc.player.containerMenu != mc.player.inventoryMenu) return;
		if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;

		for (int i = 0; i < 36; i++) {
			ItemStack stack = mc.player.getInventory().getItem(i);
			if (!stack.is(Items.TOTEM_OF_UNDYING)) continue;

			// Inventory index -> inventory menu slot (hotbar is 36..44, main is 9..35).
			int menuSlot = i < 9 ? i + 36 : i;
			// Button 40 with SWAP swaps the clicked slot with the off-hand.
			mc.gameMode.handleInventoryMouseClick(
					mc.player.inventoryMenu.containerId, menuSlot, 40, ClickType.SWAP, mc.player);
			cooldown = (int) delay.getNum();
			return;
		}
	}
}
