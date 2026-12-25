package com.tacgear.client;

import com.tacgear.Back;
import com.tacgear.BackpackItem;
import com.tacgear.Network;
import com.tacgear.TacGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Кнопка возле персонажа, открывающая слот рюкзака. */
@Mod.EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class BackSlot {
    private BackSlot() {}

    private static boolean open, swallowRelease;

    public static void receive(int id, ItemStack bag) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(id) instanceof Player player) Back.set(player, bag);
    }

    /** {x кнопки, y кнопки, x слота, y слота} или null, если на экране их быть не должно. */
    private static int[] layout(Screen screen) {
        if (Minecraft.getInstance().player == null || Minecraft.getInstance().player.isSpectator()) return null;
        if (screen instanceof InventoryScreen s)
            return new int[]{s.getGuiLeft() + 79, s.getGuiTop() + 46, s.getGuiLeft() + 77, s.getGuiTop() + 25};
        if (screen instanceof CreativeModeInventoryScreen s && s.isInventoryOpen())
            return new int[]{s.getGuiLeft() + 128, s.getGuiTop() + 21, s.getGuiLeft() + 144, s.getGuiTop() + 18};
        return null;
    }

    private static boolean inside(double mx, double my, int x, int y, int size) {
        return mx >= x && mx < x + size && my >= y && my < y + size;
    }

    @SubscribeEvent
    public static void render(ScreenEvent.Render.Post event) {
        int[] p = layout(event.getScreen());
        if (p == null) return;
        GuiGraphics g = event.getGuiGraphics();
        Minecraft mc = Minecraft.getInstance();
        int mx = event.getMouseX(), my = event.getMouseY();
        g.fill(p[0], p[1], p[0] + 14, p[1] + 14, inside(mx, my, p[0], p[1], 14) ? 0xFF7A9A6A : 0xFF4A4A4A);
        g.renderItem(new ItemStack(TacGear.BACKPACK.get()), p[0] - 1, p[1] - 1);
        if (!open) return;
        g.fill(p[2], p[3], p[2] + 18, p[3] + 18, 0xFF373737);
        g.fill(p[2] + 1, p[3] + 1, p[2] + 17, p[3] + 17, inside(mx, my, p[2], p[3], 18) ? 0xFFC5C5C5 : 0xFF8B8B8B);
        ItemStack bag = Back.get(mc.player);
        g.renderItem(bag, p[2] + 1, p[3] + 1);
        boolean empty = ((AbstractContainerScreen<?>) event.getScreen()).getMenu().getCarried().isEmpty();
        if (empty && inside(mx, my, p[2], p[3], 18)) {
            if (bag.isEmpty()) g.renderTooltip(mc.font, Component.translatable("gui.tacgear.back_slot"), mx, my);
            else g.renderTooltip(mc.font, bag, mx, my);
        }
    }

    @SubscribeEvent
    public static void click(ScreenEvent.MouseButtonPressed.Pre event) {
        int[] p = layout(event.getScreen());
        if (p == null) return;
        double mx = event.getMouseX(), my = event.getMouseY();
        if (inside(mx, my, p[0], p[1], 14)) {
            open = !open;
        } else if (open && inside(mx, my, p[2], p[3], 18)) {
            swap((AbstractContainerScreen<?>) event.getScreen());
        } else {
            return;
        }
        swallowRelease = true;
        event.setCanceled(true);
    }

    private static void swap(AbstractContainerScreen<?> screen) {
        Player player = Minecraft.getInstance().player;
        ItemStack carried = screen.getMenu().getCarried();
        if (!carried.isEmpty() && !(carried.getItem() instanceof BackpackItem)) return;
        Network.clickBack(carried.copy());
        // в креативе курсор существует только на клиенте
        if (screen instanceof CreativeModeInventoryScreen) screen.getMenu().setCarried(Back.get(player));
    }

    @SubscribeEvent
    public static void release(ScreenEvent.MouseButtonReleased.Pre event) {
        if (swallowRelease) {
            swallowRelease = false;
            event.setCanceled(true);
        }
    }
}
