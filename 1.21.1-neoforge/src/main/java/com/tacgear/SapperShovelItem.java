package com.tacgear;

import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Сапёрная лопата: копает как железная и годится в ближнем бою. */
public class SapperShovelItem extends ShovelItem {
    public SapperShovelItem() {
        super(Tiers.IRON, 3.5f, -2.6f, new Properties().durability(1500));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(com.tacgear.client.CampRender.item("shovel"));
    }
}
