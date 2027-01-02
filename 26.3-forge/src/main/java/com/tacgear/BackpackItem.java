package com.tacgear;

import com.tacgear.core.ArmorSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.Optional;
import java.util.function.Consumer;

/** ПКМ — открыть склад, Shift+ПКМ по блоку — поставить. */
public class BackpackItem extends BlockItem {
    public static final int SHAPES = 1;

    public BackpackItem(Block block) {
        super(block, new Properties().setId(TacGear.itemKey("backpack")).stacksTo(1));
    }

    public static String camo(ItemStack stack) {
        String id = Tags.has(stack) ? Tags.get(stack).getStringOr("Style", "") : "";
        return isCamo(id) ? id : "forest";
    }

    public static boolean isCamo(String id) {
        for (ArmorSet set : ArmorSet.values()) if (set.id().equals(id)) return true;
        return false;
    }

    public static int shape(ItemStack stack) {
        return Tags.has(stack) ? Math.floorMod(Tags.get(stack).getIntOr("Shape", 0), SHAPES) : 0;
    }

    public static void setStyle(ItemStack stack, String camo, int shape) {
        Tags.edit(stack, t -> t.putString("Style", camo));
        Tags.edit(stack, t -> t.putInt("Shape", shape));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        return player != null && player.isShiftKeyDown() ? super.useOn(context) : InteractionResult.PASS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack bag = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            BagContainer container = new BagContainer(bag);
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new HeldMenu(id, inventory, container, bag, hand),
                    bag.getHoverName()));
        }
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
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
        public void clicked(int slot, int button, ContainerInput type, Player player) {
            if (slot >= 0 && slot < slots.size() && getSlot(slot).getItem() == bag) return;
            if (type == ContainerInput.SWAP && player.getInventory().getItem(button) == bag) return;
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
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        return items.stream().allMatch(ItemStack::isEmpty) ? Optional.empty() : Optional.of(new BagTooltip(items));
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("item.tacgear." + camo(stack) + "_chestplate"));
        lines.accept(Component.translatable("tooltip.tacgear.backpack"));
    }
}
