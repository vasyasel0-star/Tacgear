package com.tacgear;

import com.tacgear.core.ArmorSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

@Mod(TacGear.ID)
public class TacGear {
    public static final String ID = "tacgear";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final List<RegistryObject<Item>> ALL = new ArrayList<>();

    public static final RegistryObject<Item> BACKPACK =
            ITEMS.register("backpack", () -> new Item(new Item.Properties().stacksTo(1)));

    static {
        for (ArmorSet set : ArmorSet.values())
            for (ArmorItem.Type type : ArmorItem.Type.values())
                ALL.add(ITEMS.register(set.id() + "_" + type.getName(), () -> new TacArmorItem(set, type)));
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.tacgear"))
                .icon(() -> new ItemStack(ALL.get(0).get()))
                .displayItems((params, out) -> {
                    out.accept(BACKPACK.get());
                    ALL.forEach(item -> out.accept(item.get()));
                })
                .build());
    }

    public TacGear() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        TABS.register(bus);
        MinecraftForge.EVENT_BUS.register(Abilities.class);
        Network.register();
    }
}
