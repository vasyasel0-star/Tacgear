package com.tacgear;

import net.minecraft.world.item.Item;
import com.tacgear.client.MeshArmorModel;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.tacgear.core.ArmorSet;
import com.tacgear.core.Designs;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class TacArmorItem extends ArmorItem {
    /** NBT шлема: очки/тепловизор опущены. */
    public static final String GOGGLES_TAG = "GogglesDown";
    /** NBT шлема: фонарь включён. */
    public static final String LAMP_TAG = "LampOn";
    public final ArmorSet set;

    /** Каждая часть костюма джаггернаута и сапёра замедляет на 6%. */
    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        ItemAttributeModifiers base = super.getDefaultAttributeModifiers(stack);
        EquipmentSlot slot = getEquipmentSlot();
        if (slot == EquipmentSlot.FEET && set == ArmorSet.DIVER) // ласты
            return base.withModifierAdded(NeoForgeMod.SWIM_SPEED, new AttributeModifier(
                    ResourceLocation.fromNamespaceAndPath(TacGear.ID, "fins"), 0.5,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.FEET);
        if (set != ArmorSet.JUGGERNAUT && set != ArmorSet.EOD) return base;
        return base.withModifierAdded(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(TacGear.ID, "weight_" + slot.getName()), -0.06,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.bySlot(slot));
    }

    public static boolean lampOn(ItemStack stack) {
        return stack.getItem() instanceof TacArmorItem item && item.getType() == ArmorItem.Type.HELMET
                && Designs.hasLamp(item.set) && com.tacgear.Tags.has(stack) && com.tacgear.Tags.get(stack).getBoolean(LAMP_TAG);
    }

    public TacArmorItem(ArmorSet set, ArmorItem.Type type) {
        super(TacMaterial.of(set), type, new Properties().durability(type.getDurability(15 + set.tier * 8)));
        this.set = set;
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
            net.minecraft.world.item.ArmorMaterial.Layer layer, boolean innerModel) {
        return ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + set.id() + ".png");
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (getType() == ArmorItem.Type.HELMET && Designs.hasThermal(set))
            lines.add(Component.translatable("tooltip.tacgear.thermal", Component.keybind("key.tacgear.goggles")));
        if (getType() == ArmorItem.Type.HELMET && Designs.hasLamp(set))
            lines.add(Component.translatable("tooltip.tacgear.lamp", Component.keybind("key.tacgear.lamp")));
        switch (set) {
            case FIREFIGHTER, JUGGERNAUT, EOD, TANKER, CHEM_LAB, RAD_SUIT, PILOT, DIVER, PARATROOPER, VDV, COSMONAUT ->
                    lines.add(Component.translatable("tooltip.tacgear.set." + set.id(), Component.keybind("key.tacgear.chute")));
            default -> { }
        }
        if (Abilities.isHeavy(set))
            lines.add(Component.translatable("tooltip.tacgear.heavy"));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private MeshArmorModel model;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (model == null) model = MeshArmorModel.create(set, slot);
                if (slot == EquipmentSlot.HEAD) model.lamp = lampOn(stack);
                if (slot == EquipmentSlot.HEAD) model.gear = com.tacgear.client.GoggleState.progress(entity);
                if (slot == EquipmentSlot.CHEST) model.backpack = entity instanceof net.minecraft.world.entity.player.Player wearer
                        && !Back.get(wearer).isEmpty();
                if (slot == EquipmentSlot.CHEST)
                    model.masked = entity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof TacArmorItem helmet && helmet.set == set;
                model.far = entity.distanceToSqr(net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) > 576;
                model.hot = com.tacgear.client.Thermal.active() && entity != net.minecraft.client.Minecraft.getInstance().player;
                return model;
            }
        });
    }
}
