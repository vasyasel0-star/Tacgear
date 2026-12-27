package com.tacgear.client;

import com.tacgear.Settings;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

/** Меню настроек: Моды -> Tactical Gear -> «Настройки». */
final class SettingsScreen extends Screen {
    private final Screen parent;

    SettingsScreen(Screen parent) {
        super(Component.translatable("gui.tacgear.settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        hints.clear();
        int x = width / 2 - 110, y = height / 6 + 10;
        hint(addRenderableWidget(new Percent(x, y, 196, "gui.tacgear.breath_volume", Settings.BREATH_VOLUME)), "breath_volume");
        // кнопка проверки: проигрывает вдох с выбранной громкостью
        hint(addRenderableWidget(new Button(x + 200, y, 20, 20, Component.literal("\u266a"), button -> minecraft.getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(com.tacgear.ModSounds.BREATH_IN.get(),
                        1, Settings.BREATH_VOLUME.get() / 100f)))), "test_sound");
        hint(addRenderableWidget(toggle(x, y + 24, "gui.tacgear.mask_fog", Settings.MASK_FOG)), "mask_fog");
        hint(addRenderableWidget(new Percent(x, y + 48, 220, "gui.tacgear.camera_shake", Settings.CAMERA_SHAKE)), "camera_shake");
        hint(addRenderableWidget(toggle(x, y + 72, "gui.tacgear.chute_view", Settings.CHUTE_FIRST_PERSON)), "chute_view");
        addRenderableWidget(new Button(x, y + 112, 108, 20, Component.translatable("gui.tacgear.reset"), button -> {
            Settings.BREATH_VOLUME.set(100);
            Settings.CAMERA_SHAKE.set(100);
            Settings.MASK_FOG.set(true);
            Settings.CHUTE_FIRST_PERSON.set(true);
            rebuildWidgets();
        }));
        addRenderableWidget(new Button(x + 112, y + 112, 108, 20, CommonComponents.GUI_DONE, button -> onClose()));
    }

    /** Подсказки к настройкам: в 1.19.2 их рисует сам экран. */
    private final java.util.Map<net.minecraft.client.gui.components.AbstractWidget, String> hints = new java.util.LinkedHashMap<>();

    private void hint(net.minecraft.client.gui.components.AbstractWidget widget, String key) {
        hints.put(widget, key);
    }

    private static CycleButton<Boolean> toggle(int x, int y, String key, ForgeConfigSpec.BooleanValue value) {
        return CycleButton.onOffBuilder(value.get())
                .create(x, y, 220, 20, Component.translatable(key), (button, on) -> value.set(on));
    }

    @Override
    public void render(com.mojang.blaze3d.vertex.PoseStack stack, int mouseX, int mouseY, float partial) {
        GuiGraphics g = new GuiGraphics(stack);
        renderBackground(stack);
        g.drawCenteredString(font, title, width / 2, height / 6 - 12, 0xFFFFFF);
        g.drawCenteredString(font, Component.translatable("gui.tacgear.hint"), width / 2, height / 6 + 2, 0xA0A0A0);
        super.render(stack, mouseX, mouseY, partial);
        for (var entry : hints.entrySet())
            if (entry.getKey().isMouseOver(mouseX, mouseY))
                renderTooltip(stack, font.split(Component.translatable("gui.tacgear.hint." + entry.getValue()), 200), mouseX, mouseY);
    }

    @Override
    public void onClose() {
        Settings.SPEC.save();
        minecraft.setScreen(parent);
    }

    /** Ползунок 0..100 %. */
    private static final class Percent extends AbstractSliderButton {
        private final String key;
        private final ForgeConfigSpec.IntValue setting;

        Percent(int x, int y, int width, String key, ForgeConfigSpec.IntValue setting) {
            super(x, y, width, 20, Component.empty(), setting.get() / 100.0);
            this.key = key;
            this.setting = setting;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int percent = (int) Math.round(value * 100);
            setMessage(Component.translatable(key).append(": ")
                    .append(percent == 0 ? CommonComponents.OPTION_OFF : Component.literal(percent + "%")));
        }

        @Override
        protected void applyValue() {
            setting.set((int) Math.round(value * 100));
        }
    }
}
