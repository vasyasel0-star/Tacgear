package com.tacgear.client;

import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.BinocularItem;
import com.tacgear.LighterItem;
import com.tacgear.MedkitItem;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import org.joml.Vector3f;
import com.tacgear.TacGear;
import com.tacgear.core.Gear;
import com.tacgear.core.GearAnim;
import com.tacgear.core.Geometry;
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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;


@EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class GearClient {
    private GearClient() {}

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/binoculars.png");
    private static final float RAISE_TICKS = 6;

    private static final class Renderer extends BlockEntityWithoutLevelRenderer {
        Renderer() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
            if (context == ItemDisplayContext.GUI) {
                Icons.draw(pose, buffers, "binoculars");
                return;
            }
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(1, -1, -1);
            pose.mulPose(Axis.XP.rotationDegrees(-90));
            MeshRender.emit(Geometry.get("binoculars", false, Gear::binoculars), pose,
                    buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay, 1, 1, 1, 1);
            pose.popPose();
        }
    }

    /** Модель бинокля в инвентаре и от третьего лица. */
    public static IClientItemExtensions binoculars() {
        return new IClientItemExtensions() {
            private Renderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Renderer();
                return renderer;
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

    /** Лечимся на ходу: игра оставляет 20% ввода, поднимаем до 80%. Верхом замедления нет, ничего не трогаем. */
    @SubscribeEvent
    public static void move(MovementInputUpdateEvent event) {
        var player = event.getEntity();
        if (player.isUsingItem() && !player.isPassenger() && player.getUseItem().getItem() instanceof MedkitItem) {
            event.getInput().leftImpulse *= 4;
            event.getInput().forwardImpulse *= 4;
        }
    }

    @SubscribeEvent
    public static void fov(ComputeFovModifierEvent event) {
        if (looking()) event.setNewFovModifier(ZOOM_FOV[zoom]);
    }

    private static final float[] ZOOM_FOV = {0.25f, 0.15f, 0.085f};
    private static final String[] ZOOM_NAME = {"4x", "7x", "12x"};
    private static int zoom = 1;

    /** Колёсико меняет увеличение, пока смотрим в бинокль. */
    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        if (!looking() || event.getScrollDeltaY() == 0) return;
        zoom = Mth.clamp(zoom + (event.getScrollDeltaY() > 0 ? 1 : -1), 0, ZOOM_FOV.length - 1);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isInvisible()) return;
        if (looking()) {
            event.setCanceled(true);
            return;
        }
        boolean main = event.getHand() == InteractionHand.MAIN_HAND;
        int right = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        PoseStack pose = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        int light = event.getPackedLight();
        float partial = event.getPartialTick();
        float down = main ? event.getEquipProgress() * 0.7f : 0;

        // лечение занимает обе руки и рисуется целиком один раз
        if (player.isUsingItem() && player.getUseItem().getItem() instanceof MedkitItem) {
            event.setCanceled(true);
            if (event.getHand() == player.getUsedItemHand())
                MedkitView.render(pose, buffers, light, player, right, partial);
            return;
        }

        // аптечка в руке стоит на ней сверху, а не плавает, как обычный предмет
        if (event.getItemStack().getItem() instanceof MedkitItem
                && (main || !(player.getMainHandItem().getItem() instanceof MedkitItem))) {
            event.setCanceled(true);
            MedkitView.hold(pose, buffers, light, player, right, event.getEquipProgress() * 0.7f);
            return;
        }

        // прибор занимает вторую руку
        if (!main && WristDevice.render(pose, buffers, light, player, right, partial)) {
            event.setCanceled(true);
            return;
        }
        if (event.getItemStack().getItem() instanceof com.tacgear.BatonItem && main) {
            event.setCanceled(true);
            BatonMotion.hand(pose, buffers, light, player, right, partial);
            return;
        }
        if (event.getItemStack().getItem() instanceof com.tacgear.SapperShovelItem && main) {
            event.setCanceled(true);
            CampRender.shovelHand(pose, buffers, light, player, right, partial);
            return;
        }
        if (player.getMainHandItem().getItem() instanceof BinocularItem) {
            event.setCanceled(true);
            if (main) drawBinoculars(pose, buffers, light, player, raise(player, partial), down);
        } else if (event.getItemStack().getItem() instanceof LighterItem) {
            event.setCanceled(true);
            LighterRender.firstPerson(pose, buffers, light, player, event.getHand(), main ? right : -right, partial,
                    event.getEquipProgress() * 0.7f);
        }
    }

    private static void drawBinoculars(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player,
                                       float raise, float down) {
        float t = GearAnim.smooth(raise);
        Vector3f c = new Vector3f(0, Mth.lerp(t, -0.24f, -0.03f) - down, Mth.lerp(t, -0.92f, -0.42f));
        for (int s = -1; s <= 1; s += 2)
            Hands.arm(pose, buffers, light, player, -s, new Vector3f(c).add(s * 0.23f, -0.07f, 0.02f),
                    new Vector3f(-s * 0.55f, 0.8f, -0.12f), new Vector3f(s * 0.6f, -0.2f, -1), 0.55f, null);
        pose.pushPose();
        pose.translate(c.x, c.y, c.z);
        pose.mulPose(Hands.basis(new Vector3f(0, Mth.lerp(t, -0.35f, 0), 1), new Vector3f(0, -1, Mth.lerp(t, -0.35f, 0))));
        pose.scale(0.55f, 0.55f, 0.55f);
        Hands.mesh(pose, buffers, light, TEXTURE, "binoculars", Gear::binoculars);
        pose.popPose();
    }

    private static final ResourceLocation SCOPE = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/scope.png");
    private static final int SCOPE_W = 1024, SCOPE_H = 632;

    /** Поле зрения бинокля: гладкая маска с виньеткой и сеткой, дальность, азимут и увеличение. */
    static void overlay(GuiGraphics g, int w, int h, float partial) {
        if (!looking()) return;
        int vh = (int) (h * 0.9f), vw = vh * SCOPE_W / SCOPE_H;
        if (vw > w) {
            vw = w;
            vh = vw * SCOPE_H / SCOPE_W;
        }
        int x = (w - vw) / 2, y = (h - vh) / 2;
        g.fill(0, 0, w, y, 0xFF000000);
        g.fill(0, y + vh, w, h, 0xFF000000);
        g.fill(0, y, x, y + vh, 0xFF000000);
        g.fill(x + vw, y, w, y + vh, 0xFF000000);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(SCOPE, x, y, vw, vh, 0, 0, SCOPE_W, SCOPE_H, SCOPE_W, SCOPE_H);
        RenderSystem.disableBlend();

        Minecraft mc = Minecraft.getInstance();
        var hit = mc.player.pick(512, partial, false);
        String range = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? "---"
                : (int) hit.getLocation().distanceTo(mc.player.getEyePosition(partial)) + " m";
        int bearing = Math.floorMod(Math.round(mc.player.getViewYRot(partial)) + 180, 360);
        String side = new String[]{"N", "NE", "E", "SE", "S", "SW", "W", "NW"}[(bearing + 22) / 45 % 8];
        int color = 0xFF9CFF9C, cx = w / 2, cy = h / 2;
        g.drawCenteredString(mc.font, side + " " + bearing + "\u00B0", cx, cy - (int) (vh * 0.36f), color);
        g.drawCenteredString(mc.font, range, cx, cy + (int) (vh * 0.27f), color);
        g.drawCenteredString(mc.font, ZOOM_NAME[zoom], cx, cy + (int) (vh * 0.36f), color);
    }
}
