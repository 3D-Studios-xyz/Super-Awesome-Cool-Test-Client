package com.superawesomecooltestclient;

import com.superawesomecooltestclient.gui.ClickGuiScreen;
import com.superawesomecooltestclient.module.Config;
import com.superawesomecooltestclient.module.Modules;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SuperAwesomeCoolTestClientClient implements ClientModInitializer {
	public static KeyBinding openGui;

	@Override
	public void onInitializeClient() {
		Config.load();

		openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.super-awesome-cool-test-client.open_gui",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_RIGHT_ALT,
				KeyBinding.Category.create(SuperAwesomeCoolTestClient.id("main"))));

		// Queue crystal input before vanilla handles input in this tick.
		ClientTickEvents.START_CLIENT_TICK.register(Modules.AUTO_CRYSTAL::tick);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Modules.NPC_SWING.tick(client);
			while (openGui.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new ClickGuiScreen());
				}
			}
		});
	}
}
