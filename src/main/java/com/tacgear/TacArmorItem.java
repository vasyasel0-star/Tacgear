package com.tacgear;

import com.tacgear.client.MeshArmorModel;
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
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class TacArmorItem extends ArmorItem {
    /** NBT шлема: очки/тепловизор опущены. */
    public static final String GOGGLES_TAG = "GogglesDown";
    public final ArmorSet set;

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
                if (slot == EquipmentSlot.HEAD) model.gear = com.tacgear.client.GoggleState.progress(entity);
                model.hot = com.tacgear.client.Thermal.active() && entity != net.minecraft.client.Minecraft.getInstance().player;
                return model;
            }
        });
    }
}
