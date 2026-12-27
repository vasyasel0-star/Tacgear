package com.tacgear.client;

import net.neoforged.fml.common.EventBusSubscriber;
import com.tacgear.BackpackItem;
import com.tacgear.TacGear;
import com.tacgear.core.ArmorSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

/** «+» на рюкзаке в списке креатива: выбранный стиль берётся на курсор. */
@EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class StylePicker {
    private StylePicker() {}

    private static final int COLS = 8, CELL = 18;
    /** Наша подсказка: остальные, пока меню открыто, не рисуются. */
    private static boolean ownTip;
    private static int w, h;

    private static boolean open;
    /** Открыт выбор для парашюта, а не для рюкзака. */
    private static boolean chute;
    private static int x, y;
    private static boolean swallowRelease;

    /** Только предмет из списка креатива, не из инвентаря игрока. */
    private static boolean hasPlus(Slot slot) {
        return slot.isActive() && !(slot.container instanceof Inventory) && (slot.getItem().getItem() instanceof BackpackItem
                || slot.getItem().getItem() instanceof com.tacgear.ParachuteItem);
    }

    @SubscribeEvent
    public static void render(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen screen)) return;
        GuiGraphics g = event.getGuiGraphics();
        Minecraft mc = Minecraft.getInstance();
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        if (!open) {
            for (Slot slot : screen.getMenu().slots) {
                if (!hasPlus(slot)) continue;
                int sx = screen.getGuiLeft() + slot.x + 9, sy = screen.getGuiTop() + slot.y - 1;
                g.fill(sx, sy, sx + 8, sy + 8, 0xE0202020);
                g.fill(sx + 1, sy + 3, sx + 7, sy + 5, 0xFFFFFFFF);
                g.fill(sx + 3, sy + 1, sx + 5, sy + 7, 0xFFFFFFFF);
            }
        } else {
            int mx = event.getMouseX(), my = event.getMouseY();
            java.util.List<String> styles = styles();
            Component title = Component.translatable(chute ? "gui.tacgear.pick_chute" : "gui.tacgear.pick_style");
            w = Math.max(Math.min(COLS, styles.size()) * CELL + 8, mc.font.width(title) + 12);
            h = (styles.size() + COLS - 1) / COLS * CELL + 24;
            x = (screen.width - w) / 2;
            y = (screen.height - h) / 2;
            g.pose().translate(0, 0, 100);
            g.fill(0, 0, screen.width, screen.height, 0x90000000);
            g.fill(x, y, x + w, y + h, 0xF0101010);
            g.drawCenteredString(mc.font, title, x + w / 2, y + 7, 0xFFFFFF);
            Component tip = null;
            for (int i = 0; i < styles.size(); i++) {
                int cx = x + 4 + i % COLS * CELL, cy = y + 20 + i / COLS * CELL;
                boolean hover = mx >= cx && mx < cx + CELL && my >= cy && my < cy + CELL;
                if (hover) g.fill(cx, cy, cx + CELL, cy + CELL, 0x60FFFFFF);
                g.renderItem(styled(styles.get(i)), cx + 1, cy + 1);
                if (hover) tip = Component.translatable(styles.get(i).equals(com.tacgear.ParachuteItem.GREY)
                        ? "gui.tacgear.chute_grey" : "item.tacgear." + styles.get(i) + "_chestplate");
            }
            if (tip != null) {
                g.pose().translate(0, 0, 300);
                ownTip = true;
                g.renderTooltip(mc.font, tip, mx, my);
                ownTip = false;
            }
        }
        g.pose().popPose();
    }

    /** Подсказки предметов под меню не должны вылезать поверх него. */
    @SubscribeEvent
    public static void tooltip(net.neoforged.neoforge.client.event.RenderTooltipEvent.Pre event) {
        if (open && !ownTip) event.setCanceled(true);
    }

    private static java.util.List<String> styles() {
        java.util.List<String> list = new java.util.ArrayList<>();
        if (chute) return com.tacgear.ParachuteItem.STYLES;
        for (ArmorSet set : ArmorSet.values()) list.add(set.id());
        return list;
    }

    private static ItemStack styled(String style) {
        if (chute) return com.tacgear.ParachuteItem.styled(TacGear.PARACHUTE.get(), style);
        ItemStack stack = new ItemStack(TacGear.BACKPACK.get());
        BackpackItem.setStyle(stack, style, 0);
        return stack;
    }

    @SubscribeEvent
    public static void click(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen screen)) return;
        double mx = event.getMouseX(), my = event.getMouseY();
        if (open) {
            int col = (int) Math.floor((mx - x - 4) / CELL), row = (int) Math.floor((my - y - 20) / CELL);
            int i = row * COLS + col;
            if (row >= 0 && col >= 0 && col < COLS && i < styles().size()) {
                screen.getMenu().setCarried(styled(styles().get(i)));
                open = false;
            } else if (mx < x || mx >= x + w || my < y || my >= y + h) {
                open = false;
            }
            swallow(event);
            return;
        }
        if (event.getButton() != 0 || !screen.getMenu().getCarried().isEmpty()) return;
        for (Slot slot : screen.getMenu().slots) {
            if (!hasPlus(slot)) continue;
            int sx = screen.getGuiLeft() + slot.x + 9, sy = screen.getGuiTop() + slot.y - 1;
            if (mx >= sx && mx < sx + 8 && my >= sy && my < sy + 8) {
                open = true;
                chute = slot.getItem().getItem() instanceof com.tacgear.ParachuteItem;
                swallow(event);
                return;
            }
        }
    }

    private static void swallow(ScreenEvent.MouseButtonPressed.Pre event) {
        swallowRelease = true;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void release(ScreenEvent.MouseButtonReleased.Pre event) {
        if (swallowRelease) {
            swallowRelease = false;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void close(ScreenEvent.Closing event) {
        open = false;
        swallowRelease = false;
    }
}
