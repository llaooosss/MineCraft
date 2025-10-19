package com.company.iotmod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class IotModClient implements ClientModInitializer {
    private static KeyMapping openScreen;

    @Override
    public void onInitializeClient() {
        openScreen = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.iotmod.open_screen",
                GLFW.GLFW_KEY_P,
                "key.categories.misc"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openScreen.consumeClick()) {
                if (client.player != null) {
                    client.setScreen(new MessageScreen());
                }
            }
        });
    }
}
