package com.tacgear;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Предмет палатки и котелка с 3D-моделью. */
public class CampBlockItem extends BlockItem {
    private final String model;

    public CampBlockItem(Block block, String model) {
        super(block, new Properties().stacksTo(1));
        this.model = model;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        // вызывается из конструктора Item, когда поле model ещё не задано, поэтому имя берём при отрисовке
        consumer.accept(com.tacgear.client.CampRender.blockItem());
    }

    public String model() {
        return model;
    }
}
