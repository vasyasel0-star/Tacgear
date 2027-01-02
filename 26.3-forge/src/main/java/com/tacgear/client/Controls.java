package com.tacgear.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.tacgear.Abilities;
import com.tacgear.Back;
import com.tacgear.BackpackItem;
import com.tacgear.Network;
import com.tacgear.ParachuteItem;
import com.tacgear.TacArmorItem;
import com.tacgear.TacGear;
import com.tacgear.core.Designs;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;

/** Клавиши парашюта и фонаря, слот спины в инвентаре. */
final class Controls {
    private Controls() {}

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(TacGear.ID, "tacgear"));
    private static final KeyMapping LAMP = new KeyMapping("key.tacgear.lamp", InputConstants.KEY_H, CATEGORY);
    private static final KeyMapping CHUTE = new KeyMapping("key.tacgear.chute", InputConstants.KEY_R, CATEGORY);
    private static final KeyMapping GOGGLES = new KeyMapping("key.tacgear.goggles", InputConstants.KEY_G, CATEGORY);
    private static final KeyMapping WRIST = new KeyMapping("key.tacgear.wrist", InputConstants.KEY_V, CATEGORY);
    static final KeyMapping THROW = new KeyMapping("key.tacgear.throw", InputConstants.KEY_R, CATEGORY);
    private static boolean swallowRelease;

    static void init() {
        RegisterKeyMappingsEvent.BUS.addListener(e -> {
            e.register(LAMP);
            e.register(CHUTE);
            e.register(GOGGLES);
            e.register(WRIST);
            e.register(THROW);
        });
        InputEvent.Key.BUS.addListener(Controls::key);
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> tick());
        ScreenEvent.Render.Post.BUS.addListener(Controls::render);
        ScreenEvent.MouseButtonPressed.Pre.BUS.addListener(Controls::click);
        ScreenEvent.MouseButtonReleased.Pre.BUS.addListener(e -> {
            boolean swallow = swallowRelease;
            swallowRelease = false;
            return swallow;
        });
    }

    private static void key(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.screen() != null || event.getAction() != 1 || !CHUTE.matches(event.getInfo())) return;
        if (Abilities.deploy(mc.player)) Network.openChute();
    }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        while (GOGGLES.consumeClick()) {
            if (mc.player == null) continue;
            if (GoggleState.hasThermalHelmet(mc.player)) Network.toggleGoggles();
            else if (mc.player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof TacArmorItem)
                mc.player.sendOverlayMessage(Component.translatable("message.tacgear.no_goggles"));
        }
        while (WRIST.consumeClick()) {
            if (mc.player != null) WristDevice.toggle(mc);
        }
        while (LAMP.consumeClick()) {
            if (mc.player == null) continue;
            if (!(mc.player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof TacArmorItem item)) continue;
            if (Designs.hasLamp(item.set)) Network.toggleLamp();
            else mc.player.sendOverlayMessage(Component.translatable("message.tacgear.no_lamp"));
        }
    }

    static void receiveBack(int id, ItemStack bag) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(id) instanceof Player player) Back.set(player, bag);
    }

    static void receiveChute(int id, boolean open) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(id) instanceof Player player) Abilities.setChute(player, open);
    }

    /** {x, y} слота или null, если на экране его быть не должно. */
    private static int[] layout(Screen screen) {
        var player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) return null;
        if (screen instanceof InventoryScreen s) return new int[]{s.getGuiLeft() + 76, s.getGuiTop() + 43};
        if (screen instanceof CreativeModeInventoryScreen s && s.isInventoryOpen())
            return new int[]{s.getGuiLeft() + 126, s.getGuiTop() + 19};
        return null;
    }

    private static boolean inside(double mx, double my, int x, int y) {
        return mx >= x && mx < x + 18 && my >= y && my < y + 18;
    }

    private static void render(ScreenEvent.Render.Post event) {
        int[] p = layout(event.getScreen());
        if (p == null) return;
        GuiGraphicsExtractor g = event.getGuiGraphics();
        Minecraft mc = Minecraft.getInstance();
        int mx = event.getMouseX(), my = event.getMouseY();
        g.fill(p[0], p[1], p[0] + 18, p[1] + 18, 0xFF373737);
        g.fill(p[0] + 1, p[1] + 1, p[0] + 18, p[1] + 18, 0xFFFFFFFF);
        g.fill(p[0] + 1, p[1] + 1, p[0] + 17, p[1] + 17, inside(mx, my, p[0], p[1]) ? 0xFFC5C5C5 : 0xFF8B8B8B);
        ItemStack bag = Back.get(mc.player);
        g.item(bag, p[0] + 1, p[1] + 1);
        boolean empty = ((AbstractContainerScreen<?>) event.getScreen()).getMenu().getCarried().isEmpty();
        if (empty && inside(mx, my, p[0], p[1])) {
            if (bag.isEmpty()) g.setTooltipForNextFrame(Component.translatable("gui.tacgear.back_slot"), mx, my);
            else g.setTooltipForNextFrame(mc.font, bag, mx, my);
        }
    }

    /** true отменяет обычную обработку клика. */
    private static boolean click(ScreenEvent.MouseButtonPressed.Pre event) {
        int[] p = layout(event.getScreen());
        if (p == null || !inside(event.getMouseX(), event.getMouseY(), p[0], p[1])) return false;
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) event.getScreen();
        Player player = Minecraft.getInstance().player;
        ItemStack carried = screen.getMenu().getCarried();
        swallowRelease = true;
        if (carried.isEmpty() || carried.getItem() instanceof BackpackItem || carried.getItem() instanceof ParachuteItem) {
            Network.clickBack(carried.copy());
            // в креативе курсор существует только на клиенте
            if (screen instanceof CreativeModeInventoryScreen) screen.getMenu().setCarried(Back.get(player));
        }
        return true;
    }
}
