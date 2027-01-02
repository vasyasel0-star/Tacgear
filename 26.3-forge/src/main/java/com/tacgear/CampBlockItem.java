package com.tacgear;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/** Предмет палатки и котелка с 3D-моделью. */
public class CampBlockItem extends BlockItem {
    private final String model;

    public CampBlockItem(Block block, String model) {
        super(block, new Properties().setId(TacGear.itemKey(model)).stacksTo(1));
        this.model = model;
    }

    public String model() {
        return model;
    }
}
