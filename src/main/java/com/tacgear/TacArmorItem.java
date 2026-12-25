package com.tacgear;

import com.tacgear.client.MeshArmorModel;
import com.tacgear.core.ArmorSet;
import com.tacgear.core.Designs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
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
    public final ArmorSet set;

    public TacArmorItem(ArmorSet set, ArmorItem.Type type) {
        super(new TacMaterial(set), type, new Properties());
        this.set = set;
    }

    /** Присесть и нажать ПКМ со шлемом в руке: надеть или снять очки. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && getType() == ArmorItem.Type.HELMET && Designs.hasGoggles(set)) {
            stack.getOrCreateTag().putBoolean("NoGoggles", !stack.getOrCreateTag().getBoolean("NoGoggles"));
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return TacGear.ID + ":textures/armor/" + set.id() + ".png";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        if (getType() == ArmorItem.Type.HELMET && Designs.hasGoggles(set))
            lines.add(Component.literal("Shift + ПКМ: надеть или снять очки"));
        lines.add(Component.literal("Полный комплект: " + Abilities.describe(set.ability)));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private MeshArmorModel model;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (model == null) model = MeshArmorModel.create(set, slot);
                model.goggles = !stack.hasTag() || !stack.getTag().getBoolean("NoGoggles");
                return model;
            }
        });
    }
}
