package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tacgear.BackpackItem;
import com.tacgear.BatonItem;
import com.tacgear.ParachuteItem;
import com.tacgear.SapperShovelItem;
import com.tacgear.TacGear;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/** 3D-модели предметов: тип tacgear:item внутри minecraft:special. kind — что рисовать, variant — как. */
final class ItemRenderers {
    private ItemRenderers() {}

    /** Всё, что берётся из стака; входит в ключ кэша значков, поэтому record. */
    record Arg(String style, int shape, float wrist) {}

    private record Renderer(String kind, String variant) implements SpecialModelRenderer<Arg> {
        @Override
        public Arg extractArgument(ItemStack stack) {
            boolean hand = variant.equals("hand") || variant.equals("lit");
            if (stack.getItem() instanceof BackpackItem)
                return new Arg(BackpackItem.camo(stack), BackpackItem.shape(stack), 0);
            if (stack.getItem() instanceof ParachuteItem) return new Arg(ParachuteItem.style(stack), 0, 0);
            float wrist = !hand ? 0 : stack.getItem() instanceof SapperShovelItem ? ShovelMotion.wrist(stack)
                    : stack.getItem() instanceof BatonItem ? BatonMotion.wrist(stack) : 0;
            return new Arg("", 0, wrist);
        }

        @Override
        public void submit(Arg arg, PoseStack pose, SubmitNodeCollector out, int light, int overlay, boolean foil, int outline) {
            Buffers buffers = new Buffers(out);
            float wrist = arg == null ? 0 : arg.wrist();
            if (variant.equals("icon")) {
                if (arg != null) icon(pose, out, kind + "_" + arg.style());
                return;
            }
            switch (kind) {
                case "binoculars" -> GearClient.item(pose, buffers, light);
                case "lighter" -> LighterRender.item(pose, buffers, light, variant.equals("lit"));
                case "police_shield" -> PoliceRender.item(pose, buffers, light, true, 0);
                case "police_baton" -> PoliceRender.item(pose, buffers, light, false, wrist);
                case "sapper_shovel" -> CampRender.item(pose, buffers, light, "shovel", wrist);
                case "radio", "tent", "kazanok" -> CampRender.item(pose, buffers, light, kind, 0);
                case "tomahawk", "throwing_knife" -> ThrowRender.item(pose, buffers, light, kind.equals("tomahawk"),
                        variant.equals("side"), variant.equals("far"));
                case "parachute" -> ParachuteRender.item(pose, buffers, light, arg == null ? ParachuteItem.GREY : arg.style());
                case "backpack" -> ParachuteRender.backpack(pose, buffers, light,
                        arg == null ? "forest" : arg.style(), arg == null ? 0 : arg.shape());
                case "medkit" -> {
                    pose.pushPose();
                    pose.translate(0.5f, 0.5f, 0.5f);
                    pose.scale(1, -1, -1);
                    MedkitView.bag(pose, buffers, light, 0, 0, overlay);
                    pose.popPose();
                }
                case "syringe_cap" -> {
                    pose.pushPose();
                    pose.translate(0.5f, 0.5f, 0.5f);
                    MedkitView.cap(pose, buffers, light);
                    pose.popPose();
                }
                default -> { }
            }
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            for (int i = 0; i < 8; i++) output.accept(new Vector3f(i & 1, i >> 1 & 1, i >> 2 & 1));
        }
    }

    /** Плоский значок, зависящий от стиля предмета. */
    private static void icon(PoseStack pose, SubmitNodeCollector out, String name) {
        Identifier texture = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/item/" + name + ".png");
        out.submitCustomGeometry(pose, RenderTypes.text(texture), (p, buffer) -> {
            float[][] corners = {{0, 1, 0, 0}, {0, 0, 0, 1}, {1, 0, 1, 1}, {1, 1, 1, 0}};
            for (float[] c : corners)
                buffer.addVertex(p.pose(), c[0], c[1], 0.5f).setColor(255, 255, 255, 255).setUv(c[2], c[3]).setLight(0xF000F0);
        });
    }

    record Unbaked(String kind, String variant) implements SpecialModelRenderer.Unbaked<Arg> {
        static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.fieldOf("kind").forGetter(Unbaked::kind),
                Codec.STRING.optionalFieldOf("variant", "world").forGetter(Unbaked::variant)
        ).apply(i, Unbaked::new));

        @Override
        public SpecialModelRenderer<Arg> bake(SpecialModelRenderer.BakingContext context) {
            return new Renderer(kind, variant);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }

    /** Своего события у Forge 26.3 для этого нет, поэтому добавляем тип в таблицу игры напрямую. */
    @SuppressWarnings("unchecked")
    static void register() {
        try {
            var field = SpecialModelRenderers.class.getDeclaredField("ID_MAPPER");
            field.setAccessible(true);
            var mapper = (ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends SpecialModelRenderer.Unbaked<?>>>) field.get(null);
            mapper.put(Identifier.fromNamespaceAndPath(TacGear.ID, "item"), Unbaked.CODEC);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("tacgear: не удалось зарегистрировать 3D-модели предметов", e);
        }
    }
}
