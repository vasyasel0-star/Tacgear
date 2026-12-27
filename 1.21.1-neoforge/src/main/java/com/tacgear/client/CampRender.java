package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import com.tacgear.core.ShovelAnim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Отрисовка лопаты, рации, котелка и палатки. */
public final class CampRender {
    private CampRender() {}

    private static final ResourceLocation TOOLS = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/tools.png");
    private static final ResourceLocation CAMP = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/camp.png");

    private static void mesh(PoseStack pose, MultiBufferSource buffers, int light, int overlay, String name) {
        Consumer<Mesh> design = switch (name) {
            case "shovel" -> Camp::shovel;
            case "radio" -> Camp::radio;
            case "kazanok" -> Camp::kazanok;
            default -> Camp::tent;
        };
        ResourceLocation texture = name.equals("shovel") || name.equals("radio") ? TOOLS : CAMP;
        MeshRender.emit(Geometry.get("camp_" + name, false, design), pose,
                buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay, 1, 1, 1, 1);
    }

    /** Где на черенке лежит кулак (пиксели модели). */
    private static final float GRIP = 11;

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
            if (context == ItemDisplayContext.GUI) {
                Icons.draw(pose, buffers, name.equals("shovel") ? "sapper_shovel" : name);
                return;
            }
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(1, -1, -1);
            // модели блоков стоят на y = 0, поднимаем их середину в центр иконки
            if (name.equals("tent")) pose.scale(0.4f, 0.4f, 0.4f);
            if (name.equals("tent") || name.equals("kazanok")) pose.translate(0, 10 / 16f, 0);
            if (name.equals("shovel") && ShovelMotion.wrist != 0 && (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                    || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
                // поворачиваем вокруг точки хвата, а не вокруг середины лопаты
                pose.translate(0, GRIP / 16f, 0);
                pose.mulPose(Axis.ZP.rotationDegrees(-ShovelMotion.wrist));
                pose.translate(0, -GRIP / 16f, 0);
            }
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
            pose.popPose();
            if (be.getBlockState().getValue(KazanokBlock.LIT)) campfire(pose, buffers);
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
        return new BlockEntityRenderer<TentBlockEntity>() {
            @Override
            public void render(TentBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers,
                               int light, int overlay) {
                pose.pushPose();
                pose.translate(0.5f, 0, 0.5f);
                pose.mulPose(Axis.YP.rotationDegrees(180 - be.getBlockState().getValue(TentBlock.FACING).toYRot()));
                pose.scale(1, -1, -1);
                mesh(pose, buffers, light, overlay, "tent");
                pose.popPose();
            }

            /** Палатка больше одного блока. */
            @Override
            public net.minecraft.world.phys.AABB getRenderBoundingBox(TentBlockEntity be) {
                return new net.minecraft.world.phys.AABB(be.getBlockPos()).inflate(2);
            }
        };
    }

    // ---------- лопата от первого лица ----------

    private static float digging;
    private static long last;

    static void shovelHand(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, int right,
                           float partial) {
        boolean dig = ShovelMotion.digs(player);
        long now = System.nanoTime();
        float seconds = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        digging = Mth.clamp(digging + (dig ? seconds : -seconds) * 5, 0, 1);

        float strike = ShovelMotion.strike(player, partial);
        float[] v;
        float support = 0; // насколько вторая рука взялась за черенок
        if (strike >= 0) {
            v = ShovelAnim.strike(ShovelMotion.variant(player), strike);
            support = ShovelAnim.support(ShovelMotion.variant(player), strike);
            digging = 0;
        } else {
            support = digging;
            float[] d = ShovelAnim.dig(ShovelMotion.digCycle(player, partial));
            v = new float[7];
            for (int i = 0; i < 7; i++) v[i] = Mth.lerp(support, ShovelAnim.REST[i], d[i]);
        }

        float breath = Mth.sin((player.tickCount + partial) * 0.08f) * 0.004f;
        float down = (1 - ShovelMotion.ready(player, partial)) * 0.6f;
        Vector3f hand = new Vector3f(right * v[0], v[1] + breath - down, v[2]);
        Vector3f d = new Vector3f(right * v[3], v[4], v[5]).normalize();
        float scale = 0.044f;
        // пока бьём двумя руками, локти прижаты: руки идут от тела, а не из углов экрана
        float tuck = strike >= 0 && player.getOffhandItem().isEmpty() ? support : 0;
        Vector3f reach = new Vector3f(-right * 0.35f, 0.55f, -0.75f)
                .lerp(new Vector3f(-right * 0.12f, 0.5f, -0.86f), tuck);
        Hands.arm(pose, buffers, light, player, -right, hand, reach,
                new Vector3f(right * 0.6f, -0.2f, -1), 0.6f, 1.5f + 0.7f * tuck, null);
        if (player.getOffhandItem().isEmpty() && support > 0.01f) {
            Vector3f other = new Vector3f(d).mul(9.5f * scale).add(hand);
            Vector3f low = new Vector3f(-right * 0.45f, -0.95f, -0.6f);
            Vector3f grasp = strike < 0 ? new Vector3f(right * 0.7f, 0.5f, -0.5f)
                    : ShovelMotion.variant(player) == 0 ? new Vector3f(right * 0.25f, 0.5f, -0.83f)
                    : new Vector3f(right * 0.15f, 0.75f, -0.65f);
            // черенок проходит через конец кулака, а не сквозь предплечье
            other.sub(new Vector3f(grasp).normalize().mul(0.03f));
            Hands.arm(pose, buffers, light, player, right, low.lerp(other, support), grasp,
                    new Vector3f(-right * 0.6f, -0.2f, -1), 0.6f, 2.2f, null);
        }
        Vector3f middle = new Vector3f(d).mul(16.5f * scale).add(hand);
        Quaternionf turn = Hands.basis(new Vector3f(d).negate(), new Vector3f(0, -0.45f, 1));
        pose.pushPose();
        pose.translate(middle.x, middle.y, middle.z);
        pose.mulPose(turn);
        pose.mulPose(Axis.YP.rotationDegrees(right * v[6]));
        pose.scale(scale * 16, scale * 16, scale * 16);
        mesh(pose, buffers, light, OverlayTexture.NO_OVERLAY, "shovel");
        pose.popPose();
    }

    // ---------- огонь под котелком ----------

    /** Огонь ванильного костра: два скрещённых квадрата с анимированной текстурой из атласа блоков. */
    private static void campfire(PoseStack pose, MultiBufferSource buffers) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ResourceLocation.withDefaultNamespace("block/campfire_fire"));
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        for (int turn = 0; turn < 2; turn++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(45 + turn * 90));
            Matrix4f m = pose.last().pose();
            PoseStack.Pose last = pose.last();
            float w = 0.34f, low = 0.03f, high = 0.54f;
            vertex(out, m, last, -w, high, sprite.getU0(), sprite.getV0());
            vertex(out, m, last, -w, low, sprite.getU0(), sprite.getV1());
            vertex(out, m, last, w, low, sprite.getU1(), sprite.getV1());
            vertex(out, m, last, w, high, sprite.getU1(), sprite.getV0());
            pose.popPose();
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f m, PoseStack.Pose last, float x, float y, float u, float v) {
        out.addVertex(m, x, y, 0).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0).setNormal(last, 0, 1, 0);
    }
}
