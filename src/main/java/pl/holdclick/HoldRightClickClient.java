package pl.holdclick;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class HoldRightClickClient implements ClientModInitializer {
	private static KeyMapping toggleKey;
	private static boolean holding = false;
	private static boolean savedPauseOnLostFocus = true;

	@Override
	public void onInitializeClient() {
		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.holdrightclick.toggle",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_P,
				"key.categories.misc"
		));

		ClientTickEvents.START_CLIENT_TICK.register(this::onTick);
	}

	private void start(Minecraft mc) {
		holding = true;
		// Zeby gra nie otwierala menu pauzy po utracie fokusu (dzieki temu dziala w tle).
		savedPauseOnLostFocus = mc.options.pauseOnLostFocus;
		mc.options.pauseOnLostFocus = false;
	}

	private void stop(Minecraft mc) {
		if (!holding) return;
		holding = false;
		mc.options.pauseOnLostFocus = savedPauseOnLostFocus;
		mc.options.keyUse.setDown(false);
	}

	private void onTick(Minecraft mc) {
		while (toggleKey.consumeClick()) {
			if (holding) {
				stop(mc);
			} else {
				start(mc);
			}
			if (mc.player != null) {
				mc.player.displayClientMessage(
						Component.literal("Hold Right Click: " + (holding ? "ON" : "OFF")), true);
			}
		}

		if (!holding) return;

		// Wylacz po wyjsciu ze swiata albo po otwarciu menu (ekwipunek, pauza itp.).
		if (mc.player == null || mc.screen != null) {
			stop(mc);
			return;
		}

		mc.options.keyUse.setDown(true);
	}
}
