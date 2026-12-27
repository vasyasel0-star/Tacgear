package com.tacgear.client;

import com.tacgear.Network;
import com.tacgear.RadioItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Меню рации: канал, отправка координат, список своих. */
public final class RadioScreen extends Screen {
    private final InteractionHand hand;
    private String shown = "";

    private RadioScreen(InteractionHand hand) {
        super(Component.translatable("item.tacgear.radio"));
        this.hand = hand;
    }

    public static void open(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new RadioScreen(hand));
    }

    private ItemStack radio() {
        return minecraft.player.getItemInHand(hand);
    }

    private void send(int action, String id) {
        Network.radio(hand == InteractionHand.OFF_HAND, action, id);
    }

    @Override
    protected void init() {
        int x = width / 2, y = height / 2 - 90;
        add("<", x - 100, y + 20, 30, () -> send(1, ""));
        add(">", x + 70, y + 20, 30, () -> send(0, ""));
        add(Component.translatable("screen.tacgear.radio.send"), x - 100, y + 45, 200, () -> send(2, ""));
        int i = 0;
        for (PlayerInfo info : minecraft.getConnection().getOnlinePlayers()) {
            String id = info.getProfile().getId().toString();
            if (info.getProfile().getId().equals(minecraft.player.getUUID()) || i >= 12) continue;
            boolean friend = RadioItem.friends(radio()).contains(StringTag.valueOf(id));
            add((friend ? "[+] " : "[  ] ") + info.getProfile().getName(), x - 122 + (i % 2) * 124, y + 92 + (i / 2) * 22, 120,
                    () -> send(3, id));
            i++;
        }
    }

    private void add(String text, int x, int y, int w, Runnable run) {
        add(Component.literal(text), x, y, w, run);
    }

    private void add(Component text, int x, int y, int w, Runnable run) {
        addRenderableWidget(new Button(x, y, w, 20, text, b -> run.run()));
    }

    @Override
    public void tick() {
        if (!(radio().getItem() instanceof RadioItem)) {
            onClose();
            return;
        }
        String now = String.valueOf(radio().getTag());
        if (!now.equals(shown)) {
            shown = now;
            rebuildWidgets();
        }
    }

    @Override
    public void render(com.mojang.blaze3d.vertex.PoseStack stack, int mouseX, int mouseY, float partial) {
        GuiGraphics g = new GuiGraphics(stack);
        renderBackground(stack);
        int x = width / 2, y = height / 2 - 90;
        g.drawCenteredString(font, title, x, y, 0xFFFFFF);
        g.drawCenteredString(font, Component.translatable("message.tacgear.radio.channel", RadioItem.channel(radio()) + 1),
                x, y + 26, 0x9CFF9C);
        g.drawCenteredString(font, Component.translatable("screen.tacgear.radio.friends"), x, y + 76, 0xAAAAAA);
        super.render(stack, mouseX, mouseY, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
