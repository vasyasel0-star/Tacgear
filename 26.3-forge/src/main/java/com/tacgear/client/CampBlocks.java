package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.BackpackBlock;
import com.tacgear.BackpackBlockEntity;
import com.tacgear.BackpackItem;
import com.tacgear.KazanokBlock;
import com.tacgear.KazanokBlockEntity;
import com.tacgear.TacGear;
import com.tacgear.TentBlock;
import com.tacgear.TentBlockEntity;
import com.tacgear.core.Camp;
import com.tacgear.core.Designs;
import com.tacgear.core.Geometry;
import com.tacgear.core.Mesh;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/** Поставленные палатка, котелок и рюкзак. */
final class CampBlocks {
    private CampBlocks() {}

    private static final Identifier CAMP = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/misc/camp.png");
    private static final Identifier FIRE = Identifier.withDefaultNamespace("textures/block/campfire_fire.png");

    private static void mesh(PoseStack pose, SubmitNodeCollector out, int light, String name, float[] data, Identifier texture) {
        out.submitCustomGeometry(pose, RenderTypes.entityCutout(texture), (p, buffer) ->
                MeshRender.emit(data, p, buffer, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1));
    }

    private static void camp(PoseStack pose, SubmitNodeCollector out, int light, String name, Consumer<Mesh> design) {
        mesh(pose, out, light, name, Geometry.get("camp_" + name, false, design), CAMP);
    }

    static final class TentState extends BlockEntityRenderState {
        float yaw;
    }

    static final class Tent implements BlockEntityRenderer<TentBlockEntity, TentState> {
        @Override
        public TentState createRenderState() {
            return new TentState();
        }

        @Override
        public void extractRenderState(TentBlockEntity be, TentState state, float partial, Vec3 camera,
                                       ModelFeatureRenderer.CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(be, state, partial, camera, breaking);
            state.yaw = 180 - be.getBlockState().getValue(TentBlock.FACING).toYRot();
        }

        @Override
        public void submit(TentState state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
            pose.pushPose();
            pose.translate(0.5f, 0, 0.5f);
            pose.rotateDegrees(Axis.YP, state.yaw);
            pose.scale(1, -1, -1);
            camp(pose, out, state.lightCoords, "tent", Camp::tent);
            pose.popPose();
        }
    }

    static final class KazanokState extends BlockEntityRenderState {
        float yaw;
        boolean lit;
        int frame;
        final ItemStackRenderState[] food = new ItemStackRenderState[4];
    }

    static final class Kazanok implements BlockEntityRenderer<KazanokBlockEntity, KazanokState> {
        private final ItemModelResolver items;

        Kazanok(BlockEntityRendererProvider.Context context) {
            items = context.itemModelResolver();
        }

        @Override
        public KazanokState createRenderState() {
            return new KazanokState();
        }

        @Override
        public void extractRenderState(KazanokBlockEntity be, KazanokState state, float partial, Vec3 camera,
                                       ModelFeatureRenderer.CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(be, state, partial, camera, breaking);
            state.yaw = -be.getBlockState().getValue(KazanokBlock.FACING).toYRot();
            state.lit = be.getBlockState().getValue(KazanokBlock.LIT);
            state.frame = be.getLevel() == null ? 0 : (int) (be.getLevel().getGameTime() / 2);
            for (int i = 0; i < state.food.length; i++) {
                state.food[i] = new ItemStackRenderState();
                items.updateForTopItem(state.food[i], be.items.get(i), ItemDisplayContext.FIXED, be.getLevel(), null, i);
            }
        }

        @Override
        public void submit(KazanokState state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
            pose.pushPose();
            pose.translate(0.5f, 0, 0.5f);
            pose.rotateDegrees(Axis.YP, state.yaw);
            pose.pushPose();
            pose.scale(1, -1, -1);
            camp(pose, out, state.lightCoords, "kazanok", Camp::kazanok);
            pose.popPose();
            if (state.lit) fire(pose, out, state.frame);
            for (int i = 0; i < state.food.length; i++) {
                if (state.food[i].isEmpty()) continue;
                pose.pushPose();
                pose.rotateDegrees(Axis.YP, i * 90 + 45);
                pose.translate(0, 0.66f, 0.13f);
                pose.rotateDegrees(Axis.XP, 90);
                pose.scale(0.22f, 0.22f, 0.22f);
                state.food[i].submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
            pose.popPose();
        }

        /** Огонь костра: два скрещённых квадрата, кадр берём прямо из ленты текстуры. */
        private static void fire(PoseStack pose, SubmitNodeCollector out, int frame) {
            int frames = FRAMES;
            float v0 = (frame % frames) / (float) frames, v1 = v0 + 1f / frames;
            for (int turn = 0; turn < 2; turn++) {
                pose.pushPose();
                pose.rotateDegrees(Axis.YP, 45 + turn * 90);
                out.submitCustomGeometry(pose, RenderTypes.entityCutout(FIRE), (p, buffer) -> {
                    float w = 0.34f, low = 0.03f, high = 0.54f;
                    float[][] q = {{-w, high, 0, v0}, {-w, low, 0, v1}, {w, low, 1, v1}, {w, high, 1, v0}};
                    for (float[] c : q)
                        buffer.addVertex(p.pose(), c[0], c[1], 0).setColor(255, 255, 255, 255).setUv(c[2], c[3])
                                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
                });
                pose.popPose();
            }
        }

        private static final int FRAMES = 8;
    }

    static final class BagState extends BlockEntityRenderState {
        float yaw;
        int shape;
        String camo = "forest";
    }

    static final class Bag implements BlockEntityRenderer<BackpackBlockEntity, BagState> {
        @Override
        public BagState createRenderState() {
            return new BagState();
        }

        @Override
        public void extractRenderState(BackpackBlockEntity be, BagState state, float partial, Vec3 camera,
                                       ModelFeatureRenderer.CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(be, state, partial, camera, breaking);
            ItemStack bag = be.bag();
            state.yaw = 180 - be.getBlockState().getValue(BackpackBlock.FACING).toYRot();
            state.shape = BackpackItem.shape(bag);
            state.camo = BackpackItem.camo(bag);
        }

        @Override
        public void submit(BagState state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
            pose.pushPose();
            pose.translate(0.5f, 0, 0.5f);
            pose.rotateDegrees(Axis.YP, state.yaw);
            pose.translate(0, 13 / 16f, 2.7f / 16f);
            pose.rotateDegrees(Axis.XP, 180);
            int shape = state.shape;
            mesh(pose, out, state.lightCoords, "pack",
                    Geometry.get("pack:2.0:" + shape, false, m -> Designs.pack(m, 2, shape)),
                    Identifier.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + state.camo + ".png"));
            pose.popPose();
        }
    }
}
