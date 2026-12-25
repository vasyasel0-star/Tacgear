package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.BinocularItem;
import com.tacgear.KnifeItem;
import com.tacgear.LighterItem;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import org.joml.Vector3f;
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
    private static final ResourceLocation KNIFE_TEXTURE = new ResourceLocation(TacGear.ID, "textures/misc/knife.png");
    private static final float RAISE_TICKS = 6;
    private static int combo;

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
                    buffers.getBuffer(RenderType.entityCutoutNoCull(knife ? KNIFE_TEXTURE : TEXTURE)), light, overlay, 1, 1, 1, 1);
            pose.popPose();
        }
    }

    public static IClientItemExtensions knife() { return extensions(true); }

    public static IClientItemExtensions binoculars() { return extensions(false); }

    /** Модель предмета в инвентаре и от третьего лица. */
    private static IClientItemExtensions extensions(boolean knife) {
        return new IClientItemExtensions() {
            private Renderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Renderer(knife);
                return renderer;
            }
        };
    }

    private static int swingAge = 100;
    private static float[] swingFrom = GearAnim.knifeRest();

    /** Текущая поза ножа. */
    private static float[] knifePose(float partial) {
        int ticks = GearAnim.knifeTicks(combo);
        if (swingAge >= ticks) return GearAnim.knifeRest();
        return GearAnim.knife(combo, (swingAge + partial) / ticks, swingFrom);
    }

    static void tick(Minecraft mc) {
        if (mc.player == null || mc.isPaused()) return;
        if (swingAge < 100) swingAge++;
        boolean knife = mc.player.getMainHandItem().getItem() instanceof KnifeItem;
        if (!knife) swingAge = 100;
        // swingTime = 0 сразу после начала нового взмаха
        if (knife && mc.player.swinging && mc.player.swingingArm == InteractionHand.MAIN_HAND
                && mc.player.swingTime <= 1 && swingAge > 3) {
            swingFrom = knifePose(0);
            combo = swingAge > 30 ? 0 : combo + 1; // после паузы серия начинается с выпада
            swingAge = 0;
        }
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

        // прибор занимает вторую руку
        if (!main && WristDevice.render(pose, buffers, light, player, right, partial)) {
            event.setCanceled(true);
            return;
        }
        if (player.getMainHandItem().getItem() instanceof BinocularItem) {
            event.setCanceled(true);
            if (main) drawBinoculars(pose, buffers, light, player, raise(player, partial), down);
        } else if (event.getItemStack().getItem() instanceof LighterItem) {
            event.setCanceled(true);
            LighterRender.firstPerson(pose, buffers, light, player, event.getHand(), main ? right : -right, partial,
                    event.getEquipProgress() * 0.7f);
        } else if (main && player.getMainHandItem().getItem() instanceof KnifeItem) {
            event.setCanceled(true);
            drawKnife(pose, buffers, light, player, right, partial, down);
        }
    }

    private static Vector3f v(float[] a, int i, int side) {
        return new Vector3f(side * a[i], a[i + 1], a[i + 2]);
    }

    private static void drawKnife(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player,
                                  int right, float partial, float down) {
        float[] a = knifePose(partial);
        float breath = Mth.sin((player.tickCount + partial) * 0.08f) * 0.006f - down; // дыхание и доставание
        Vector3f hand = v(a, 0, right);
        hand.y += breath;
        Vector3f dir = v(a, 3, right), blade = v(a, 6, right);
        Hands.arm(pose, buffers, light, player, -right, hand, dir, new Vector3f(0, -0.3f, -1), 0.6f, 1.9f, null);
        // свободная рука в стойке; во время удара уходит вниз
        if (player.getOffhandItem().isEmpty() && !WristDevice.visible())
            Hands.arm(pose, buffers, light, player, right,
                    new Vector3f(-0.33f * right, -0.38f - a[9] * 0.45f + breath, -0.78f),
                    new Vector3f(0.35f * right, 0.5f, -0.79f), new Vector3f(0, -0.3f, -1), 0.6f, 1.9f, null);
        pose.pushPose();
        pose.translate(hand.x, hand.y, hand.z);
        pose.mulPose(Hands.basis(blade.negate(), new Vector3f(0.45f * right, 0, 1)));
        pose.scale(0.55f, 0.55f, 0.55f);
        pose.translate(0, -2 / 16f, 0);
        Hands.mesh(pose, buffers, light, KNIFE_TEXTURE, "knife", Gear::knife);
        pose.popPose();
    }

    private static void drawBinoculars(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player,
                                       float raise, float down) {
        float t = GearAnim.smooth(raise);
        Vector3f c = new Vector3f(0, Mth.lerp(t, -0.34f, -0.03f) - down, Mth.lerp(t, -0.8f, -0.42f));
        for (int s = -1; s <= 1; s += 2)
            Hands.arm(pose, buffers, light, player, -s, new Vector3f(c).add(s * 0.23f, -0.07f, 0.02f),
                    new Vector3f(-s * 0.55f, 0.8f, -0.12f), new Vector3f(s * 0.6f, -0.2f, -1), 0.55f, null);
        pose.pushPose();
        pose.translate(c.x, c.y, c.z);
        pose.mulPose(Hands.basis(new Vector3f(0, Mth.lerp(t, -0.35f, 0), 1), new Vector3f(0, -1, Mth.lerp(t, -0.35f, 0))));
        pose.scale(0.55f, 0.55f, 0.55f);
        Hands.mesh(pose, buffers, light, Hands.GEAR, "binoculars", Gear::binoculars);
        pose.popPose();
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
