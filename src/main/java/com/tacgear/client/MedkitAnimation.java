package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.MedkitItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** От первого лица: аптечка выезжает к центру, открывается и покачивается в такт перевязке. */
public final class MedkitAnimation {
    private MedkitAnimation() {}

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private MedkitRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) renderer = new MedkitRenderer();
            return renderer;
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                               float partialTick, float equip, float swing) {
            if (!player.isUsingItem() || player.getUseItem() != stack) return false;
            int side = arm == HumanoidArm.RIGHT ? 1 : -1;
            float used = MedkitItem.USE_TICKS - player.getUseItemRemainingTicks() + partialTick;
            float in = Mth.clamp(used / 10f, 0, 1);
            in = in * in * (3 - 2 * in);
            float work = Mth.clamp((used - 14) / 6f, 0, 1);
            float wave = Mth.sin(used * 0.55f) * work;
            pose.translate(side * Mth.lerp(in, 0.56f, 0.08f) + wave * 0.07f,
                    Mth.lerp(in, -0.52f, -0.34f) + Math.abs(wave) * 0.04f, -0.72f);
            pose.mulPose(Axis.XP.rotationDegrees(in * 18 + wave * 9));
            pose.mulPose(Axis.YP.rotationDegrees(side * in * -12));
            pose.mulPose(Axis.ZP.rotationDegrees(wave * 14));
            return true;
        }
    };
}
