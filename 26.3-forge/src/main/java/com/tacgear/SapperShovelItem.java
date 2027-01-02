package com.tacgear;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/** Сапёрная лопата: копает как железная и годится в ближнем бою. */
public class SapperShovelItem extends Item {
    public SapperShovelItem() {
        super(new Properties().setId(TacGear.itemKey("sapper_shovel"))
                .shovel(ToolMaterial.IRON, 3.5f, -2.6f).durability(1500));
    }
}
