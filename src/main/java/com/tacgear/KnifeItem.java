package com.tacgear;

import com.tacgear.client.GearClient;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Боевой нож: чуть слабее железного меча, но заметно быстрее. */
public class KnifeItem extends SwordItem {
    public KnifeItem() {
        super(Tiers.IRON, 2, -1.8f, new Properties());
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(GearClient.knife());
    }
}
