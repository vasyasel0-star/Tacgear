package com.tacgear.client;

import com.tacgear.BackpackItem;
import com.tacgear.Network;
import com.tacgear.TacGear;
import com.tacgear.core.ArmorSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** «+» на иконке рюкзака, как в Bedrock: открывает список стилей. */
@Mod.EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class StylePicker {
    private StylePicker() {}

    private static final int COLS = 8, CELL = 18;
    private static final int ROWS = (ArmorSet.values().length + COLS - 1) / COLS;
    private static final int W = COLS * CELL + 8, H = ROWS * CELL + 26;

    /** Рюкзак, для которого открыт список, или null. */
    private static ItemStack target;
    private static int x, y;
    private static boolean swallowRelease;

    @SubscribeEvent
    public static void render(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        GuiGraphics g = event.getGuiGraphics();
        Minecraft mc = Minecraft.getInstance();
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        for (Slot slot : screen.getMenu().slots) {
            if (!slot.isActive() || !(slot.getItem().getItem() instanceof BackpackItem)) continue;
            int sx = screen.getGuiLeft() + slot.x + 9, sy = screen.getGuiTop() + slot.y - 1;
            g.fill(sx, sy, sx + 8, sy + 8, 0xE0202020);
            g.fill(sx + 1, sy + 3, sx + 7, sy + 5, 0xFFFFFFFF);
            g.fill(sx + 3, sy + 1, sx + 5, sy + 7, 0xFFFFFFFF);
        }
        if (target != null) {
            int mx = event.getMouseX(), my = event.getMouseY();
            g.pose().translate(0, 0, 100);
            g.fill(x, y, x + W, y + H, 0xF0101010);
            for (int i = 0; i < BackpackItem.SHAPES; i++) {
                int bx = x + 4 + i * 48;
                g.fill(bx, y + 4, bx + 46, y + 18, i == BackpackItem.shape(target) ? 0xFF4A7A3A : 0xFF404040);
                g.drawCenteredString(mc.font, Component.translatable("gui.tacgear.shape." + i), bx + 23, y + 7, 0xFFFFFF);
            }
            Component tip = null;
            ArmorSet[] sets = ArmorSet.values();
            for (int i = 0; i < sets.length; i++) {
                int cx = x + 4 + i % COLS * CELL, cy = y + 22 + i / COLS * CELL;
                boolean hover = mx >= cx && mx < cx + CELL && my >= cy && my < cy + CELL;
                if (hover || sets[i].id().equals(BackpackItem.camo(target))) g.fill(cx, cy, cx + CELL, cy + CELL, 0x60FFFFFF);
                ItemStack icon = new ItemStack(TacGear.BACKPACK.get());
                BackpackItem.setStyle(icon, sets[i].id(), BackpackItem.shape(target));
                g.renderItem(icon, cx + 1, cy + 1);
                if (hover) tip = Component.translatable("item.tacgear." + sets[i].id() + "_chestplate");
            }
            if (tip != null) {
                g.pose().translate(0, 0, 300);
                g.renderTooltip(mc.font, tip, mx, my);
            }
        }
        g.pose().popPose();
    }

    @SubscribeEvent
    public static void click(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        double mx = event.getMouseX(), my = event.getMouseY();
        if (target != null) {
            if (mx >= x && mx < x + W && my >= y && my < y + H) {
                int col = (int) (mx - x - 4) / CELL, row = (int) Math.floor((my - y - 22) / CELL);
                if (my >= y + 4 && my < y + 18) {
                    int shape = (int) (mx - x - 4) / 48;
                    if (shape >= 0 && shape < BackpackItem.SHAPES) apply(screen, BackpackItem.camo(target), shape, false);
                } else if (row >= 0 && col >= 0 && col < COLS && row * COLS + col < ArmorSet.values().length) {
                    apply(screen, ArmorSet.values()[row * COLS + col].id(), BackpackItem.shape(target), true);
                }
            } else {
                target = null;
            }
            swallow(event);
            return;
        }
        if (event.getButton() != 0 || !screen.getMenu().getCarried().isEmpty()) return;
        for (Slot slot : screen.getMenu().slots) {
            if (!slot.isActive() || !(slot.getItem().getItem() instanceof BackpackItem)) continue;
            int sx = screen.getGuiLeft() + slot.x + 9, sy = screen.getGuiTop() + slot.y - 1;
            if (mx >= sx && mx < sx + 8 && my >= sy && my < sy + 8) {
                target = slot.getItem();
                x = Math.max(0, Math.min(sx, screen.width - W));
                y = Math.max(0, Math.min(sy + 9, screen.height - H));
                swallow(event);
                return;
            }
        }
    }

    private static void swallow(ScreenEvent.MouseButtonPressed.Pre event) {
        swallowRelease = true;
        event.setCanceled(true);
    }

    /** Свой рюкзак меняется на сервере; рюкзак из списка креатива берётся на курсор. */
    private static void apply(AbstractContainerScreen<?> screen, String camo, int shape, boolean done) {
        Inventory inventory = Minecraft.getInstance().player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i) == target) {
                Network.setStyle(i, camo, shape);
                BackpackItem.setStyle(target, camo, shape);
                if (done) target = null;
                return;
            }
        }
        if (screen instanceof CreativeModeInventoryScreen) {
            ItemStack copy = target.copy();
            BackpackItem.setStyle(copy, camo, shape);
            if (done) {
                screen.getMenu().setCarried(copy);
                target = null;
            } else {
                target = copy;
            }
        } else {
            target = null;
        }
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
        target = null;
        swallowRelease = false;
    }
}
