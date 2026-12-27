package com.tacgear;

import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/** Щит спецназа: блокирует как обычный, но прочнее; чинится железом. */
public class PoliceShieldItem extends ShieldItem {
    public PoliceShieldItem() {
        super(new Properties().durability(900));
    }

    @Override
    public boolean isValidRepairItem(ItemStack shield, ItemStack material) {
        return material.is(Items.IRON_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.tacgear.police_shield"));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(com.tacgear.client.PoliceRender.item(true));
    }
}
