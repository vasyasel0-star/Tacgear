package com.tacgear;

import net.minecraft.world.item.Item;
import com.tacgear.core.ArmorSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** ПКМ — открыть склад, Shift+ПКМ по блоку — поставить. */
public class BackpackItem extends BlockItem {
    public static final int SHAPES = 1;

    public BackpackItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    public static String camo(ItemStack stack) {
        String id = com.tacgear.Tags.has(stack) ? com.tacgear.Tags.get(stack).getString("Style") : "";
        return isCamo(id) ? id : "forest";
    }

    public static boolean isCamo(String id) {
        for (ArmorSet set : ArmorSet.values()) if (set.id().equals(id)) return true;
        return false;
    }

    public static int shape(ItemStack stack) {
        return com.tacgear.Tags.has(stack) ? Math.floorMod(com.tacgear.Tags.get(stack).getInt("Shape"), SHAPES) : 0;
    }

    public static void setStyle(ItemStack stack, String camo, int shape) {
        com.tacgear.Tags.edit(stack, t -> t.putString("Style", camo));
        com.tacgear.Tags.edit(stack, t -> t.putInt("Shape", shape));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        return player != null && player.isShiftKeyDown() ? super.useOn(context) : InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack bag = player.getItemInHand(hand);
        if (!level.isClientSide) {
            BagContainer container = new BagContainer(bag);
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new HeldMenu(id, inventory, container, bag, hand),
                    bag.getHoverName()));
        }
        return InteractionResultHolder.sidedSuccess(bag, level.isClientSide);
    }

    /** Открытый в руках рюкзак нельзя сдвинуть с места, иначе вещи можно было бы дублировать. */
    private static class HeldMenu extends ShulkerBoxMenu {
        private final ItemStack bag;
        private final InteractionHand hand;

        HeldMenu(int id, Inventory inventory, BagContainer container, ItemStack bag, InteractionHand hand) {
            super(id, inventory, container);
            this.bag = bag;
            this.hand = hand;
        }

        @Override
        public void clicked(int slot, int button, ClickType type, Player player) {
            if (slot >= 0 && slot < slots.size() && getSlot(slot).getItem() == bag) return;
            if (type == ClickType.SWAP && player.getInventory().getItem(button) == bag) return;
            super.clicked(slot, button, type, player);
        }

        @Override
        public boolean stillValid(Player player) {
            return player.getItemInHand(hand) == bag;
        }
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
        stack.getOrDefault(net.minecraft.core.component.DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.EMPTY).copyInto(items);
        return items.stream().allMatch(ItemStack::isEmpty) ? Optional.empty() : Optional.of(new BagTooltip(items));
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.tacgear." + camo(stack) + "_chestplate"));
        lines.add(Component.translatable("tooltip.tacgear.backpack"));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return com.tacgear.client.BackpackRender.item();
            }
        });
    }
}
