package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.BinocularItem;
import com.tacgear.TacGear;
import com.tacgear.core.Gear;
import com.tacgear.core.GearAnim;
import com.tacgear.core.Geometry;
import com.tacgear.core.Mesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Consumer;

@Mod.EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class GearClient {
    private GearClient() {}

    private static final ResourceLocation TEXTURE = new ResourceLocation(TacGear.ID, "textures/misc/gear.png");
    private static final float RAISE_TICKS = 6;
    private static int combo;
    private static float lastSwing;

    private static final class Renderer extends BlockEntityWithoutLevelRenderer {
        private final boolean knife;

        Renderer(boolean knife) {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
            this.knife = knife;
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(1, -1, -1);
            if (knife) pose.translate(0, -2 / 16f, 0);
            else pose.mulPose(Axis.XP.rotationDegrees(-90));
            Consumer<Mesh> design = knife ? Gear::knife : Gear::binoculars;
            MeshRender.emit(Geometry.get(knife ? "knife" : "binoculars", false, design), pose,
                    buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay, 1, 1, 1, 1);
            pose.popPose();
        }
    }

    private static void apply(PoseStack pose, float[] a, int side) {
        pose.translate(side * a[0], a[1], a[2]);
        pose.mulPose(Axis.YP.rotationDegrees(side * a[4]));
        pose.mulPose(Axis.XP.rotationDegrees(a[3]));
        pose.mulPose(Axis.ZP.rotationDegrees(side * a[5]));
    }

    public static IClientItemExtensions knife() {
        return new IClientItemExtensions() {
            private Renderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Renderer(true);
                return renderer;
            }

            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                                   float partialTick, float equip, float swing) {
                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                if (arm == player.getMainArm()) {
                    // каждый новый удар берёт следующее движение из серии
                    if (swing > 0 && (lastSwing == 0 || swing < lastSwing - 0.3f)) combo++;
                    lastSwing = swing;
                }
                pose.translate(side * 0.56f, -0.52f - equip * 0.6f, -0.72f);
                apply(pose, GearAnim.knife(combo, swing), side);
                pose.mulPose(Axis.XP.rotationDegrees(equip * 180));
                return true;
            }
        };
    }

    public static IClientItemExtensions binoculars() {
        return new IClientItemExtensions() {
            private Renderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Renderer(false);
                return renderer;
            }

            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                                   float partialTick, float equip, float swing) {
                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                float t = player.getUseItem() == stack ? raise(player, partialTick) : 0;
                pose.translate(0, -equip * 0.6f, 0);
                apply(pose, GearAnim.binoculars(t), side);
                return true;
            }
        };
    }

    private static float raise(LocalPlayer p, float partial) {
        if (!p.isUsingItem() || !(p.getUseItem().getItem() instanceof BinocularItem)) return 0;
        return Math.min(1, (p.getTicksUsingItem() + partial) / RAISE_TICKS);
    }

    private static boolean looking() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.options.getCameraType().isFirstPerson() && raise(mc.player, 0) >= 1;
    }

    @SubscribeEvent
    public static void fov(ComputeFovModifierEvent event) {
        if (looking()) event.setNewFovModifier(0.15f);
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) {
        if (looking()) event.setCanceled(true);
    }

    /** Два круглых окуляра, прицельная сетка и дальность. */
    static void overlay(GuiGraphics g, int w, int h, float partial) {
        if (!looking()) return;
        float r = h * 0.44f, off = r * 0.62f, cx = w / 2f, cy = h / 2f;
        g.drawManaged(() -> {
            for (int y = 0; y < h; y += 2) {
                float dy = y + 1 - cy;
                if (Math.abs(dy) >= r) {
                    g.fill(0, y, w, y + 2, 0xFF000000);
                    continue;
                }
                int half = (int) (off + Math.sqrt(r * r - dy * dy));
                g.fill(0, y, (int) cx - half, y + 2, 0xFF000000);
                g.fill((int) cx + half, y, w, y + 2, 0xFF000000);
            }
            int x = (int) cx, y = (int) cy;
            g.fill(x - 40, y, x + 40, y + 1, 0xA0000000);
            g.fill(x, y - 6, x + 1, y + 7, 0xA0000000);
            for (int i = -40; i <= 40; i += 10) g.fill(x + i, y - 3, x + i + 1, y + 4, 0xA0000000);
        });
        Minecraft mc = Minecraft.getInstance();
        var hit = mc.player.pick(256, partial, false);
        String range = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? "---"
                : (int) hit.getLocation().distanceTo(mc.player.getEyePosition(partial)) + " m";
        g.drawCenteredString(mc.font, range, (int) cx, (int) (cy + r * 0.55f), 0xFF9CFF9C);
    }
}
