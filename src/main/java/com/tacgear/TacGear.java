package com.tacgear;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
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

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    public static final RegistryObject<Block> BACKPACK_BLOCK = BLOCKS.register("backpack", BackpackBlock::new);
    public static final RegistryObject<Item> BACKPACK =
            ITEMS.register("backpack", () -> new BackpackItem(BACKPACK_BLOCK.get()));
    public static final RegistryObject<BlockEntityType<BackpackBlockEntity>> BACKPACK_ENTITY = BLOCK_ENTITIES.register("backpack",
            () -> BlockEntityType.Builder.of(BackpackBlockEntity::new, BACKPACK_BLOCK.get()).build(null));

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
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        MinecraftForge.EVENT_BUS.register(Abilities.class);
        MinecraftForge.EVENT_BUS.register(Back.class);
        Network.register();
    }
}
