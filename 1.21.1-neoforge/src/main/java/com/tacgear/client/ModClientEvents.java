package com.tacgear.client;

import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.blaze3d.platform.InputConstants;
import com.tacgear.TacGear;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ModClientEvents {
    private ModClientEvents() {}

    static final KeyMapping GOGGLES_KEY =
            new KeyMapping("key.tacgear.goggles", InputConstants.KEY_G, "key.categories.tacgear");

    static final KeyMapping LAMP_KEY =
            new KeyMapping("key.tacgear.lamp", InputConstants.KEY_H, "key.categories.tacgear");

    static final KeyMapping WRIST_KEY =
            new KeyMapping("key.tacgear.wrist", InputConstants.KEY_V, "key.categories.tacgear");

    static final KeyMapping THROW_KEY =
            new KeyMapping("key.tacgear.throw", InputConstants.KEY_R, "key.categories.tacgear");

    static final KeyMapping CHUTE_KEY =
            new KeyMapping("key.tacgear.chute", InputConstants.KEY_R, "key.categories.tacgear");

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(LAMP_KEY);
        event.register(CHUTE_KEY);
        event.register(THROW_KEY);
        event.register(WRIST_KEY);
        event.register(GOGGLES_KEY);
    }

    @SubscribeEvent
    public static void renderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(com.tacgear.TacGear.BACKPACK_ENTITY.get(), context -> BackpackRender.block());
        event.registerBlockEntityRenderer(com.tacgear.TacGear.KAZANOK_ENTITY.get(), context -> CampRender.kazanok());
        event.registerEntityRenderer(com.tacgear.TacGear.THROWN.get(), ThrowRender.Flying::new);
        event.registerBlockEntityRenderer(com.tacgear.TacGear.TENT_ENTITY.get(), context -> CampRender.tent());
    }

    @SubscribeEvent
    public static void tooltips(net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(com.tacgear.BagTooltip.class, ClientBagTooltip::new);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(ArmPoses::init);
        // кнопка настроек в списке модов
        net.neoforged.fml.ModList.get().getModContainerById(TacGear.ID).ifPresent(mod -> mod.registerExtensionPoint(
                net.neoforged.neoforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new net.neoforged.neoforge.client.ConfigScreenHandler.ConfigScreenFactory(
                        (minecraft, parent) -> new SettingsScreen(parent))));
        // поднятый щит берёт из модели другое положение в руке
        event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(
                com.tacgear.TacGear.POLICE_SHIELD.get(), new net.minecraft.resources.ResourceLocation("blocking"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1 : 0));
    }
}
