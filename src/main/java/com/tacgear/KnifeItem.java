package com.tacgear;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

/**
 * Legacy compatibility class.
 *
 * The knife is no longer registered or used by the mod. Keep this class
 * compilable so old source files do not break the build.
 */
@Deprecated
public class KnifeItem extends SwordItem {
    public KnifeItem() {
        super(Tiers.IRON, 2, -1.8f, new Properties());
    }
}
