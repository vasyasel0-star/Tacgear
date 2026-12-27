package com.tacgear;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/**
 * Томагавк или метательный нож. Бьёт в ближнем бою и бросается. Как в RDR 2 это «боезапас»:
 * складывается в стак, не ломается, после броска подбирается обратно.
 */
public class ThrowingItem extends Item {
    public final boolean axe;

    public ThrowingItem(boolean axe) {
        super(new Properties().stacksTo(axe ? 4 : 8));
        this.axe = axe;
    }

    /** Урон броска в корпус; в голову втрое больше. */
    public float throwDamage() {
        return axe ? 12 : 8;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot != EquipmentSlot.MAINHAND) return super.getDefaultAttributeModifiers(slot);
        return ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier",
                        axe ? 7 : 4, AttributeModifier.Operation.ADDITION))
                .put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier",
                        axe ? -2.8 : -1.8, AttributeModifier.Operation.ADDITION))
                .build();
    }

    /** Топором рубят дерево, ножом режут паутину. */
    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (axe) return state.is(BlockTags.MINEABLE_WITH_AXE) ? 6 : 1;
        return state.is(Blocks.COBWEB) ? 15 : 1;
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return axe ? state.is(BlockTags.MINEABLE_WITH_AXE) : state.is(Blocks.COBWEB);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(com.tacgear.client.ThrowRender.item());
    }
}
