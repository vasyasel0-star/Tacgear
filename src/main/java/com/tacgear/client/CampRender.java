package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.CampBlockItem;
import com.tacgear.KazanokBlock;
import com.tacgear.KazanokBlockEntity;
import com.tacgear.TacGear;
import com.tacgear.TentBlock;
import com.tacgear.TentBlockEntity;
import com.tacgear.core.Camp;
import com.tacgear.core.Geometry;
import com.tacgear.core.Mesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Отрисовка лопаты, рации, котелка и палатки. */
public final class CampRender {
    private CampRender() {}

    private static final ResourceLocation TOOLS = new ResourceLocation(TacGear.ID, "textures/misc/tools.png");
    private static final ResourceLocation CAMP = new ResourceLocation(TacGear.ID, "textures/misc/camp.png");

    private static void mesh(PoseStack pose, MultiBufferSource buffers, int light, int overlay, String name) {
        Consumer<Mesh> design = switch (name) {
            case "shovel" -> Camp::shovel;
            case "radio" -> Camp::radio;
            case "kazanok" -> Camp::kazanok;
            case "fire" -> Camp::fire;
            default -> Camp::tent;
        };
        ResourceLocation texture = name.equals("shovel") || name.equals("radio") ? TOOLS : CAMP;
        MeshRender.emit(Geometry.get("camp_" + name, false, design), pose,
                buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay, 1, 1, 1, 1);
    }

    private static final class Items extends BlockEntityWithoutLevelRenderer {
        private final String fixed;

        Items(String fixed) {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
            this.fixed = fixed;
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
            String name = fixed != null ? fixed : stack.getItem() instanceof CampBlockItem item ? item.model() : "tent";
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(1, -1, -1);
            // модели блоков стоят на y = 0, поднимаем их середину в центр иконки
            if (name.equals("tent")) pose.scale(0.4f, 0.4f, 0.4f);
            if (name.equals("tent") || name.equals("kazanok")) pose.translate(0, 10 / 16f, 0);
            mesh(pose, buffers, light, overlay, name);
            pose.popPose();
        }
    }

    private static IClientItemExtensions extensions(String name) {
        return new IClientItemExtensions() {
            private Items renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Items(name);
                return renderer;
            }
        };
    }

    public static IClientItemExtensions item(String name) {
        return extensions(name);
    }

    public static IClientItemExtensions blockItem() {
        return extensions(null);
    }

    static BlockEntityRenderer<KazanokBlockEntity> kazanok() {
        return (be, partial, pose, buffers, light, overlay) -> {
            pose.pushPose();
            pose.translate(0.5f, 0, 0.5f);
            pose.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(KazanokBlock.FACING).toYRot()));
            pose.pushPose();
            pose.scale(1, -1, -1);
            mesh(pose, buffers, light, overlay, "kazanok");
            if (be.getBlockState().getValue(KazanokBlock.LIT) && be.getLevel() != null) {
                float time = (be.getLevel().getGameTime() % 24000) + partial;
                pose.scale(1 + 0.06f * Mth.sin(time * 0.9f), 1 + 0.14f * Mth.sin(time * 0.55f), 1 + 0.06f * Mth.cos(time * 0.7f));
                mesh(pose, buffers, 0xF000F0, overlay, "fire");
            }
            pose.popPose();
            for (int i = 0; i < be.items.size(); i++) {
                ItemStack food = be.items.get(i);
                if (food.isEmpty()) continue;
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(i * 90 + 45));
                pose.translate(0, 0.66f, 0.13f);
                pose.mulPose(Axis.XP.rotationDegrees(90));
                pose.scale(0.22f, 0.22f, 0.22f);
                Minecraft.getInstance().getItemRenderer().renderStatic(food, ItemDisplayContext.FIXED, light,
                        OverlayTexture.NO_OVERLAY, pose, buffers, be.getLevel(), i);
                pose.popPose();
            }
            pose.popPose();
        };
    }

    static BlockEntityRenderer<TentBlockEntity> tent() {
        return (be, partial, pose, buffers, light, overlay) -> {
            pose.pushPose();
            pose.translate(0.5f, 0, 0.5f);
            pose.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(TentBlock.FACING).toYRot()));
            pose.scale(1, -1, -1);
            mesh(pose, buffers, light, overlay, "tent");
            pose.popPose();
        };
    }

    // ---------- лопата от первого лица ----------

    /** {доля цикла, кисть x y z, направление к лотку x y z, поворот лотка}: замах, удар, отрыв, бросок. */
    private static final float[][] DIG = {
            {0, 0.30f, -0.34f, -0.60f, -0.30f, -0.05f, -1, 0},
            {0.30f, 0.20f, -0.42f, -0.80f, -0.22f, -0.75f, -0.65f, 0},
            {0.50f, 0.24f, -0.46f, -0.68f, -0.28f, -0.35f, -0.90f, 0},
            {0.72f, 0.32f, -0.26f, -0.62f, -0.75f, 0.35f, -0.60f, 75},
            {1, 0.30f, -0.34f, -0.60f, -0.30f, -0.05f, -1, 0}};
    private static final float[] REST = {0, 0.40f, -0.44f, -0.70f, -0.18f, 0.75f, -0.64f, 0};

    private static float digging;
    private static long last;

    static void shovelHand(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, int right,
                           float partial, float down) {
        Minecraft mc = Minecraft.getInstance();
        boolean dig = mc.gameMode != null && mc.gameMode.isDestroying();
        long now = System.nanoTime();
        float seconds = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        digging = Mth.clamp(digging + (dig ? seconds : -seconds) * 6, 0, 1);
        // копаем по кругу; одиночный удар проходит тот же цикл за один взмах
        float swing = player.getAttackAnim(partial);
        float cycle = dig || digging > 0 ? ((player.tickCount + partial) % 18) / 18 : swing;
        float weight = Math.max(digging, swing > 0 ? Math.min(1, Mth.sin(swing * Mth.PI) * 2) : 0);

        float[] a = DIG[0], b = DIG[1];
        for (int i = 0; i + 1 < DIG.length; i++)
            if (cycle >= DIG[i][0]) {
                a = DIG[i];
                b = DIG[i + 1];
            }
        float u = Mth.clamp((cycle - a[0]) / (b[0] - a[0]), 0, 1);
        u = u * u * (3 - 2 * u);
        float[] v = new float[8];
        for (int i = 1; i < 8; i++) v[i] = Mth.lerp(weight, REST[i], Mth.lerp(u, a[i], b[i]));

        Vector3f hand = new Vector3f(right * v[1], v[2] - down, v[3]);
        Vector3f d = new Vector3f(right * v[4], v[5], v[6]).normalize();
        float scale = 0.042f;
        Hands.arm(pose, buffers, light, player, -right, hand, new Vector3f(-right * 0.35f, 0.55f, -0.75f),
                new Vector3f(right * 0.6f, -0.2f, -1), 0.6f, null);
        if (player.getOffhandItem().isEmpty() && weight > 0.01f) {
            Vector3f other = new Vector3f(d).mul(9.5f * scale).add(hand);
            Vector3f low = new Vector3f(-right * 0.45f, -0.95f, -0.6f);
            Hands.arm(pose, buffers, light, player, right, low.lerp(other, weight),
                    new Vector3f(right * 0.7f, 0.5f, -0.5f), new Vector3f(-right * 0.6f, -0.2f, -1), 0.6f, null);
        }
        Vector3f middle = new Vector3f(d).mul(10.5f * scale).add(hand);
        Quaternionf turn = Hands.basis(new Vector3f(d).negate(), new Vector3f(0, -1, -0.45f));
        pose.pushPose();
        pose.translate(middle.x, middle.y, middle.z);
        pose.mulPose(turn);
        pose.mulPose(Axis.YP.rotationDegrees(right * v[7]));
        pose.scale(scale * 16, scale * 16, scale * 16);
        mesh(pose, buffers, light, OverlayTexture.NO_OVERLAY, "shovel");
        pose.popPose();
    }
}
