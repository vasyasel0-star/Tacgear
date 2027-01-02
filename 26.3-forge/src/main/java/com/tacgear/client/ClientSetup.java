package com.tacgear.client;

import com.tacgear.BagTooltip;
import com.tacgear.TacGear;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RenderAvatarEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayer;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.function.Predicate;

public final class ClientSetup {
    private ClientSetup() {}

    public static void init(FMLJavaModLoadingContext context) {
        ItemRenderers.register();
        Controls.init();
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new SettingsScreen(parent)));

        FMLClientSetupEvent.getBus(context.getModBusGroup()).addListener(e -> e.enqueueWork(ArmPoses::init));
        RegisterClientTooltipComponentFactoriesEvent.BUS.addListener(
                e -> e.register(BagTooltip.class, ClientBagTooltip::new));
        AddGuiOverlayLayersEvent.BUS.addListener(ClientSetup::overlays);
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(ClientSetup::renderers);
        EntityRenderersEvent.AddLayers.BUS.addListener(ClientSetup::layers);

        TickEvent.ClientTickEvent.Pre.BUS.addListener(e -> ThrowClient.beforeTick());
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> tick());

        ViewportEvent.ComputeCameraAngles.BUS.addListener(ClientEvents::camera);
        ViewportEvent.ComputeFov.BUS.addListener(ClientEvents::fov);
        ComputeFovModifierEvent.BUS.addListener(e -> {
            GearClient.fov(e);
            ThrowClient.fov(e);
        });
        MovementInputUpdateEvent.BUS.addListener(ThrowClient::move);
        Predicate<InputEvent.MouseScrollingEvent> scroll = GearClient::scroll;
        InputEvent.MouseScrollingEvent.BUS.addListener(scroll);
        Predicate<InputEvent.InteractionKeyMappingTriggered.Attack> attack = ThrowClient::attack;
        InputEvent.InteractionKeyMappingTriggered.Attack.BUS.addListener(attack);
        Predicate<InputEvent.InteractionKeyMappingTriggered.UseItem> use = ThrowClient::attack;
        InputEvent.InteractionKeyMappingTriggered.UseItem.BUS.addListener(use);

        Predicate<RenderHandEvent> hand = ClientEvents::hand;
        RenderHandEvent.BUS.addListener(hand);
        Predicate<RenderLivingEvent.Pre> living = e -> ClientEvents.beforeRender(e);
        RenderLivingEvent.Pre.BUS.addListener(living);
        Predicate<RenderAvatarEvent.Pre> avatar = ClientEvents::sleeping;
        RenderAvatarEvent.Pre.BUS.addListener(avatar);

        ScreenEvent.Render.Post.BUS.addListener(e -> StylePicker.render(e));
        Predicate<ScreenEvent.MouseButtonPressed.Pre> click = StylePicker::click;
        ScreenEvent.MouseButtonPressed.Pre.BUS.addListener(click);
        Predicate<ScreenEvent.MouseButtonReleased.Pre> release = StylePicker::release;
        ScreenEvent.MouseButtonReleased.Pre.BUS.addListener(release);
        ScreenEvent.Closing.BUS.addListener(e -> StylePicker.close());
    }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ThrowClient.tick();
        ChuteHands.tick();
        Thermal.tick();
        Breathing.tick(mc);
        WristDevice.tick(mc);
        LighterRender.tick(mc);
        ShovelMotion.tick(mc);
        BatonMotion.tick(mc);
        DroppedCaps.tick();
    }

    private static void overlays(AddGuiOverlayLayersEvent event) {
        var draw = event.getLayeredDraw();
        draw.add(Identifier.fromNamespaceAndPath(TacGear.ID, "overlay"),
                (g, delta) -> ClientEvents.overlay(g, delta.getGameTimeDeltaPartialTick(false)));
        // пока целимся, вместо перекрестия своя точка
        ForgeLayer vanilla = draw.getChild(ForgeLayeredDraw.PRE_SLEEP_STACK).getLayer(ForgeLayeredDraw.CROSSHAIR);
        draw.replace(ForgeLayeredDraw.PRE_SLEEP_STACK, ForgeLayeredDraw.CROSSHAIR,
                (GuiGraphicsExtractor g, DeltaTracker delta) -> {
                    if (!ThrowClient.crosshair(g)) vanilla.extract(g, delta);
                });
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(TacGear.THROWN.get(), ThrowRender.Flying::new);
        e.registerBlockEntityRenderer(TacGear.TENT_ENTITY.get(), context -> new CampBlocks.Tent());
        e.registerBlockEntityRenderer(TacGear.KAZANOK_ENTITY.get(), CampBlocks.Kazanok::new);
        e.registerBlockEntityRenderer(TacGear.BACKPACK_ENTITY.get(), context -> new CampBlocks.Bag());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void layers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType type : event.getModelTypes()) {
            AvatarRenderer<AbstractClientPlayer> player = event.getPlayerRenderer(type);
            if (player == null) continue;
            player.addLayer(new ArmorLayer<>(player));
            player.addLayer(new GearLayer<>(player));
            player.addLayer(new ThermalLayer<>(player));
        }
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            EntityRenderer<?, ?> renderer = event.getEntityRenderer((EntityType) type);
            if (!(renderer instanceof LivingEntityRenderer living)) continue;
            if (living.getModel() instanceof HumanoidModel) living.addLayer(new ArmorLayer(living));
            living.addLayer(new ThermalLayer(living));
        }
    }
}
