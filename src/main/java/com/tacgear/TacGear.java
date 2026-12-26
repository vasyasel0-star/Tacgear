package com.tacgear;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.tacgear.core.ArmorSet;
import static com.tacgear.core.ArmorSet.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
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

    public static final RegistryObject<Block> LAMP_LIGHT = BLOCKS.register("lamp_light", LampLightBlock::new);
    public static final RegistryObject<Item> MEDKIT = ITEMS.register("medkit", MedkitItem::new);

    public static final RegistryObject<Item> BINOCULARS = ITEMS.register("binoculars", BinocularItem::new);

    public static final RegistryObject<Item> LIGHTER = ITEMS.register("lighter", LighterItem::new);

    public static final RegistryObject<Item> SHOVEL = ITEMS.register("sapper_shovel", SapperShovelItem::new);
    public static final RegistryObject<Item> RADIO = ITEMS.register("radio", RadioItem::new);

    public static final RegistryObject<Block> KAZANOK_BLOCK = BLOCKS.register("kazanok", KazanokBlock::new);
    public static final RegistryObject<Item> KAZANOK =
            ITEMS.register("kazanok", () -> new CampBlockItem(KAZANOK_BLOCK.get(), "kazanok"));
    public static final RegistryObject<BlockEntityType<KazanokBlockEntity>> KAZANOK_ENTITY = BLOCK_ENTITIES.register("kazanok",
            () -> BlockEntityType.Builder.of(KazanokBlockEntity::new, KAZANOK_BLOCK.get()).build(null));

    public static final RegistryObject<Block> TENT_BLOCK = BLOCKS.register("tent", TentBlock::new);
    public static final RegistryObject<Item> TENT = ITEMS.register("tent", () -> new CampBlockItem(TENT_BLOCK.get(), "tent"));
    public static final RegistryObject<BlockEntityType<TentBlockEntity>> TENT_ENTITY = BLOCK_ENTITIES.register("tent",
            () -> BlockEntityType.Builder.of(TentBlockEntity::new, TENT_BLOCK.get()).build(null));

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final RegistryObject<Item> TOMAHAWK = ITEMS.register("tomahawk", () -> new ThrowingItem(true));
    public static final RegistryObject<Item> THROWING_KNIFE = ITEMS.register("throwing_knife", () -> new ThrowingItem(false));
    public static final RegistryObject<EntityType<ThrownWeapon>> THROWN = ENTITIES.register("thrown_weapon",
            () -> EntityType.Builder.<ThrownWeapon>of(ThrownWeapon::new, MobCategory.MISC).sized(0.35f, 0.35f)
                    .clientTrackingRange(6).updateInterval(20).build("thrown_weapon"));

    static List<RegistryObject<Item>> armor() { return ALL; }

    static {
        for (ArmorSet set : ArmorSet.values())
            for (ArmorItem.Type type : ArmorItem.Type.values())
                ALL.add(ITEMS.register(set.id() + "_" + type.getName(), () -> new TacArmorItem(set, type)));
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.tacgear"))
                .icon(() -> new ItemStack(BACKPACK.get()))
                .displayItems((params, out) -> {
                    out.accept(BACKPACK.get());
                    out.accept(MEDKIT.get());
                    out.accept(BINOCULARS.get());
                    out.accept(LIGHTER.get());
                    out.accept(SHOVEL.get());
                    out.accept(TOMAHAWK.get());
                    out.accept(THROWING_KNIFE.get());
                    out.accept(RADIO.get());
                    out.accept(KAZANOK.get());
                    out.accept(TENT.get());
                })
                .build());
        armorTab("army", NATO, RU_EMR, RU_FORMA, UA_MM14, US_MARINE, BRITISH, GERMAN, FRENCH);
        armorTab("camo", GHILLIE, GHILLIE_WINTER, FINN_SNIPER, FOREST, DESERT, ARCTIC, URBAN, BLACK_MULTICAM, NIGHT_OPS);
        armorTab("special", SWAT, POLICE, FIREFIGHTER, EOD, JUGGERNAUT, TANKER, CHEM_LAB, RAD_SUIT);
        armorTab("history", USSR_1941, USSR_PILOTKA, USSR_AFGHAN, WEHR_FIELD, WEHR_OFFICER, ZONE_WANDERER, TUNNEL_RANGER);
    }

    /** Ряд вкладки = 9 клеток: комплект, рюкзак в его расцветке, следующий комплект. */
    private static void armorTab(String name, ArmorSet... sets) {
        TABS.register(name, () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.tacgear." + name))
                .icon(() -> new ItemStack(piece(sets[0], ArmorItem.Type.HELMET)))
                .displayItems((params, out) -> {
                    for (int i = 0; i < sets.length; i++) {
                        for (ArmorItem.Type type : ArmorItem.Type.values()) out.accept(piece(sets[i], type));
                        if (i % 2 == 0) {
                            ItemStack bag = new ItemStack(BACKPACK.get());
                            BackpackItem.setStyle(bag, sets[i].id(), 0);
                            out.accept(bag);
                        }
                    }
                })
                .build());
    }

    private static Item piece(ArmorSet set, ArmorItem.Type type) {
        return ALL.get(set.ordinal() * ArmorItem.Type.values().length + type.ordinal()).get();
    }

    public TacGear() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        BLOCK_ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        ModSounds.SOUNDS.register(bus);
        MinecraftForge.EVENT_BUS.register(Loot.class);
        MinecraftForge.EVENT_BUS.register(Abilities.class);
        MinecraftForge.EVENT_BUS.register(Back.class);
        MinecraftForge.EVENT_BUS.register(HelmetLamp.class);
        MinecraftForge.EVENT_BUS.register(LighterItem.Events.class);
        MinecraftForge.EVENT_BUS.register(KazanokBlock.Events.class);
        Network.register();
    }
}
