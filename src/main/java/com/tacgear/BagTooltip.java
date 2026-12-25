package com.tacgear;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public record BagTooltip(NonNullList<ItemStack> items) implements TooltipComponent {}
