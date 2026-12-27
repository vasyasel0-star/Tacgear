package com.tacgear;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** Содержимое рюкзака хранится прямо в NBT предмета. */
final class BagContainer extends SimpleContainer {
    private final ItemStack bag;
    private boolean loading = true;

    BagContainer(ItemStack bag) {
        super(27);
        this.bag = bag;
        NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
        if (bag.hasTag()) ContainerHelper.loadAllItems(bag.getTag(), items);
        for (int i = 0; i < 27; i++) setItem(i, items.get(i));
        loading = false;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (loading) return;
        NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
        for (int i = 0; i < 27; i++) items.set(i, getItem(i));
        ContainerHelper.saveAllItems(bag.getOrCreateTag(), items);
    }
}
