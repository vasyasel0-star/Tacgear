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
    public static final RegistryObject<Item> PARACHUTE = ITEMS.register("parachute", ParachuteItem::new);
    public static final RegistryObject<BlockEntityType<BackpackBlockEntity>> BACKPACK_ENTITY = BLOCK_ENTITIES.register("backpack",
            () -> BlockEntityType.Builder.of(BackpackBlockEntity::new, BACKPACK_BLOCK.get()).build(null));

    public static final RegistryObject<Block> LAMP_LIGHT = BLOCKS.register("lamp_light", LampLightBlock::new);
    public static final RegistryObject<Item> MEDKIT = ITEMS.register("medkit", MedkitItem::new);

    public static final RegistryObject<Item> BINOCULARS = ITEMS.register("binoculars", BinocularItem::new);

    public static final RegistryObject<Item> LIGHTER = ITEMS.register("lighter", LighterItem::new);

    public static final RegistryObject<Item> SHOVEL = ITEMS.register("sapper_shovel", SapperShovelItem::new);
    public static final RegistryObject<Item> RADIO = ITEMS.register("radio", RadioItem::new);
    public static final RegistryObject<Item> POLICE_SHIELD = ITEMS.register("police_shield", PoliceShieldItem::new);
    public static final RegistryObject<Item> POLICE_BATON = ITEMS.register("police_baton", BatonItem::new);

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
                .icon(() -> new ItemStack(piece(NATO, ArmorItem.Type.HELMET)))
                .displayItems((params, out) -> {
                    // первый ряд: ровно 9 предметов снаряжения, чтобы комплекты ниже не съезжали
                    for (RegistryObject<Item> gear : List.of(THROWING_KNIFE, TOMAHAWK, SHOVEL, MEDKIT, BINOCULARS,
                            RADIO, LIGHTER, KAZANOK, TENT)) out.accept(gear.get());
                    ArmorSet[] sets = {
                            // армии мира
                            NATO, US_MARINE, BRITISH, GERMAN, FRENCH, RU_EMR, RU_FORMA, UA_MM14,
                            // камуфляж
                            GHILLIE, GHILLIE_WINTER, FINN_SNIPER, FOREST, DESERT, ARCTIC, URBAN, BLACK_MULTICAM,
                            // спецслужбы
                            NIGHT_OPS, SWAT, POLICE, FIREFIGHTER, EOD, JUGGERNAUT, TANKER, CHEM_LAB, RAD_SUIT,
                            PILOT, DIVER, PARATROOPER, VDV,
                            // история и сталкеры
                            USSR_1941, USSR_PILOTKA, USSR_AFGHAN, WEHR_FIELD, WEHR_OFFICER, ZONE_WANDERER, TUNNEL_RANGER,
                            // космос
                            COSMONAUT};
                    // по девять комплектов в ряд: шлемы, под ними куртки, штаны и обувь
                    int inRows = sets.length / 9 * 9;
                    for (int start = 0; start < inRows; start += 9)
                        for (ArmorItem.Type type : ArmorItem.Type.values())
                            for (int i = start; i < start + 9; i++) out.accept(piece(sets[i], type));
                    for (int i = inRows; i < sets.length; i++)
                        for (ArmorItem.Type type : ArmorItem.Type.values()) out.accept(piece(sets[i], type));
                    ItemStack bag = new ItemStack(BACKPACK.get());
                    BackpackItem.setStyle(bag, "forest", 0);
                    out.accept(bag);
                    out.accept(ParachuteItem.styled(PARACHUTE.get(), ParachuteItem.GREY));
                    out.accept(POLICE_BATON.get());
                    out.accept(POLICE_SHIELD.get());
                })
                .build());
    }

    private static Item piece(ArmorSet set, ArmorItem.Type type) {
        return ALL.get(set.ordinal() * ArmorItem.Type.values().length + type.ordinal()).get();
    }

    public TacGear() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(
                net.minecraftforge.fml.config.ModConfig.Type.CLIENT, Settings.SPEC);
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
