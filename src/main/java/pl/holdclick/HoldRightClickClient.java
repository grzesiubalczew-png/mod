package pl.holdclick;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class HoldRightClickClient implements ClientModInitializer {
	private enum Mode { OFF, HOLD, APPLE }

	private static KeyMapping holdKey;
	private static KeyMapping appleKey;
	private static Mode mode = Mode.OFF;
	private static boolean savedPauseOnLostFocus = true;

	@Override
	public void onInitializeClient() {
		holdKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.holdrightclick.toggle",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_P,
				"key.categories.misc"
		));
		appleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"Auto eat golden apple",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_O,
				"key.categories.misc"
		));

		ClientTickEvents.START_CLIENT_TICK.register(this::onTick);
	}

	private void setMode(Minecraft mc, Mode newMode) {
		if (mode == Mode.OFF && newMode != Mode.OFF) {
			// Zeby gra nie pauzowala sie po utracie fokusu (dzieki temu dziala w tle).
			savedPauseOnLostFocus = mc.options.pauseOnLostFocus;
			mc.options.pauseOnLostFocus = false;
		}
		if (mode != Mode.OFF && newMode == Mode.OFF) {
			mc.options.pauseOnLostFocus = savedPauseOnLostFocus;
			mc.options.keyUse.setDown(false);
		}
		mode = newMode;
	}

	private void message(Minecraft mc, String text) {
		if (mc.player != null) {
			mc.player.displayClientMessage(Component.literal(text), true);
		}
	}

	private static boolean isGoldenApple(ItemStack stack) {
		return stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE);
	}

	/** Zwraca numer slotu (0-8) ze zlotym jablkiem na pasku, albo -1. */
	private static int findAppleSlot(Inventory inv) {
		// Jesli juz trzymamy jablko, zostajemy przy tym slocie.
		int current = inv.getSelectedSlot();
		if (isGoldenApple(inv.getItem(current))) {
			return current;
		}
		for (int i = 0; i < 9; i++) {
			if (isGoldenApple(inv.getItem(i))) {
				return i;
			}
		}
		return -1;
	}

	private void onTick(Minecraft mc) {
		while (holdKey.consumeClick()) {
			if (mode == Mode.HOLD) {
				setMode(mc, Mode.OFF);
			} else {
				setMode(mc, Mode.HOLD);
			}
			message(mc, "Hold Right Click: " + (mode == Mode.HOLD ? "ON" : "OFF"));
		}

		while (appleKey.consumeClick()) {
			if (mode == Mode.APPLE) {
				setMode(mc, Mode.OFF);
			} else {
				setMode(mc, Mode.APPLE);
			}
			message(mc, "Auto golden apple: " + (mode == Mode.APPLE ? "ON" : "OFF"));
		}

		if (mode == Mode.OFF) return;

		// Wylacz po wyjsciu ze swiata albo po otwarciu menu (ekwipunek, pauza itp.).
		if (mc.player == null || mc.screen != null) {
			setMode(mc, Mode.OFF);
			return;
		}

		if (mode == Mode.APPLE) {
			Inventory inv = mc.player.getInventory();
			int slot = findAppleSlot(inv);
			if (slot < 0) {
				setMode(mc, Mode.OFF);
				message(mc, "Auto golden apple: brak zlotych jablek, OFF");
				return;
			}
			if (inv.getSelectedSlot() != slot) {
				inv.setSelectedSlot(slot);
			}
		}

		mc.options.keyUse.setDown(true);
	}
}
