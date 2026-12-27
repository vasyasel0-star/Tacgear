package com.tacgear;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.tacgear.client.MeshArmorModel;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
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
import net.neoforged.neoforge.common.ForgeMod;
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
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> base = super.getAttributeModifiers(slot, stack);
        if (slot == getEquipmentSlot() && slot == EquipmentSlot.FEET && set == ArmorSet.DIVER) { // ласты
            UUID fins = UUID.nameUUIDFromBytes("tacgear:fins".getBytes(StandardCharsets.UTF_8));
            return ImmutableMultimap.<Attribute, AttributeModifier>builder().putAll(base)
                    .put(ForgeMod.SWIM_SPEED.get(), new AttributeModifier(fins, "Fins", 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL))
                    .build();
        }
        if (slot != getEquipmentSlot() || set != ArmorSet.JUGGERNAUT && set != ArmorSet.EOD) return base;
        UUID id = UUID.nameUUIDFromBytes(("tacgear:weight:" + slot.getName()).getBytes(StandardCharsets.UTF_8));
        return ImmutableMultimap.<Attribute, AttributeModifier>builder().putAll(base)
                .put(Attributes.MOVEMENT_SPEED, new AttributeModifier(id, "Armor weight", -0.06, AttributeModifier.Operation.MULTIPLY_TOTAL))
                .build();
    }

    public static boolean lampOn(ItemStack stack) {
        return stack.getItem() instanceof TacArmorItem item && item.getType() == ArmorItem.Type.HELMET
                && Designs.hasLamp(item.set) && stack.hasTag() && stack.getTag().getBoolean(LAMP_TAG);
    }

    public TacArmorItem(ArmorSet set, ArmorItem.Type type) {
        super(new TacMaterial(set), type, new Properties());
        this.set = set;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return TacGear.ID + ":textures/armor/" + set.id() + ".png";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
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
