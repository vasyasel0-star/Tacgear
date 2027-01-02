package com.tacgear;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;

/** Свои данные предмета: в 1.21 вместо NBT стака компонент CUSTOM_DATA. */
public final class Tags {
    private Tags() {}

    public static boolean has(ItemStack stack) { return stack.has(DataComponents.CUSTOM_DATA); }

    /** Копия: изменения в ней не сохраняются. */
    public static CompoundTag get(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void edit(ItemStack stack, Consumer<CompoundTag> change) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, change);
    }
}
