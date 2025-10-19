package com.company.iotmod.client;

import com.company.iotmod.IotMod;
import com.company.iotmod.proto.MessagesProto;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MessageScreen extends Screen {
    private EditBox input;
    private Button send;

    public MessageScreen() {
        super(Component.literal("IOT Message"));
    }

    @Override
    protected void init() {
        int w = this.width;
        int h = this.height;

        input = new EditBox(this.font, w / 2 - 100, h / 2 - 20, 200, 20,
                Component.literal("Enter message"));
        input.setMaxLength(256);
        addRenderableWidget(input);

        send = Button.builder(Component.literal("Send"), (b) -> sendMessage())
                .bounds(w / 2 - 40, h / 2 + 10, 80, 20)
                .build();
        addRenderableWidget(send);

        setInitialFocus(input);
    }

    private void sendMessage() {
        String text = input.getValue().trim();
        if (text.isEmpty()) return;
        try {
            MessagesProto.Message msg = MessagesProto.Message.newBuilder().setText(text).build();
            byte[] bytes = msg.toByteArray();
            ClientPlayNetworking.send(new IotMod.MsgPayload(bytes));
            Minecraft.getInstance().setScreen(null);
        } catch (Exception ignored) {}
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
        }
    }
}
