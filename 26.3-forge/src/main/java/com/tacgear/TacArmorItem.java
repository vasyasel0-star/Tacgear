package com.tacgear;

import com.tacgear.core.ArmorSet;
import com.tacgear.core.Designs;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraftforge.common.ForgeMod;

import java.util.function.Consumer;

public class TacArmorItem extends Item {
    /** NBT шлема: очки/тепловизор опущены. */
    public static final String GOGGLES_TAG = "GogglesDown";
    /** NBT шлема: фонарь включён. */
    public static final String LAMP_TAG = "LampOn";
    public final ArmorSet set;
    public final ArmorType type;

    public ArmorType getType() {
        return type;
    }

    private static ItemAttributeModifiers buildAttributes(ArmorSet set, ArmorType type) {
        ItemAttributeModifiers base = TacMaterial.of(set).createAttributes(type);
        EquipmentSlot slot = type.getSlot();
        if (slot == EquipmentSlot.FEET && set == ArmorSet.DIVER) {
            return base.withModifierAdded(ForgeMod.SWIM_SPEED.getHolder().get(), new AttributeModifier(
                    Identifier.fromNamespaceAndPath(TacGear.ID, "fins"), 0.5,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.FEET);
        }
        if (set != ArmorSet.JUGGERNAUT && set != ArmorSet.EOD) return base;
        return base.withModifierAdded(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                Identifier.fromNamespaceAndPath(TacGear.ID, "weight_" + slot.getName()), -0.06,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.bySlot(slot));
    }

    public static boolean lampOn(ItemStack stack) {
        return stack.getItem() instanceof TacArmorItem item && item.type == ArmorType.HELMET
                && Designs.hasLamp(item.set) && Tags.has(stack) && Tags.get(stack).getBooleanOr(LAMP_TAG, false);
    }

    public TacArmorItem(ArmorSet set, ArmorType type, ResourceKey<Item> key) {
        super(new Properties().setId(key).humanoidArmor(TacMaterial.of(set), type).attributes(buildAttributes(set, type)));
        this.set = set;
        this.type = type;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> lines, TooltipFlag flag) {
        if (type == ArmorType.HELMET && Designs.hasThermal(set))
            lines.accept(Component.translatable("tooltip.tacgear.thermal", Component.keybind("key.tacgear.goggles")));
        if (type == ArmorType.HELMET && Designs.hasLamp(set))
            lines.accept(Component.translatable("tooltip.tacgear.lamp", Component.keybind("key.tacgear.lamp")));
        switch (set) {
            case FIREFIGHTER, JUGGERNAUT, EOD, TANKER, CHEM_LAB, RAD_SUIT, PILOT, DIVER, PARATROOPER, VDV, COSMONAUT ->
                    lines.accept(Component.translatable("tooltip.tacgear.set." + set.id(), Component.keybind("key.tacgear.chute")));
            default -> { }
        }
        if (Abilities.isHeavy(set))
            lines.accept(Component.translatable("tooltip.tacgear.heavy"));
    }
}
