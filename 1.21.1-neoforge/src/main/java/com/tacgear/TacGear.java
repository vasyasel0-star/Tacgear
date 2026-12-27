package com.tacgear;

import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;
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
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

@Mod(TacGear.ID)
public class TacGear {
    public static final String ID = "tacgear";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final List<Supplier<Item>> ALL = new ArrayList<>();

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, ID);
    public static final Supplier<Block> BACKPACK_BLOCK = BLOCKS.register("backpack", BackpackBlock::new);
    public static final Supplier<Item> BACKPACK =
            ITEMS.register("backpack", () -> new BackpackItem(BACKPACK_BLOCK.get()));
    public static final Supplier<Item> PARACHUTE = ITEMS.register("parachute", ParachuteItem::new);
    public static final Supplier<BlockEntityType<BackpackBlockEntity>> BACKPACK_ENTITY = BLOCK_ENTITIES.register("backpack",
            () -> BlockEntityType.Builder.of(BackpackBlockEntity::new, BACKPACK_BLOCK.get()).build(null));

    public static final Supplier<Block> LAMP_LIGHT = BLOCKS.register("lamp_light", LampLightBlock::new);
    public static final Supplier<Item> MEDKIT = ITEMS.register("medkit", MedkitItem::new);

    public static final Supplier<Item> BINOCULARS = ITEMS.register("binoculars", BinocularItem::new);

    public static final Supplier<Item> LIGHTER = ITEMS.register("lighter", LighterItem::new);

    public static final Supplier<Item> SHOVEL = ITEMS.register("sapper_shovel", SapperShovelItem::new);
    public static final Supplier<Item> RADIO = ITEMS.register("radio", RadioItem::new);
    public static final Supplier<Item> POLICE_SHIELD = ITEMS.register("police_shield", PoliceShieldItem::new);
    public static final Supplier<Item> POLICE_BATON = ITEMS.register("police_baton", BatonItem::new);

    public static final Supplier<Block> KAZANOK_BLOCK = BLOCKS.register("kazanok", KazanokBlock::new);
    public static final Supplier<Item> KAZANOK =
            ITEMS.register("kazanok", () -> new CampBlockItem(KAZANOK_BLOCK.get(), "kazanok"));
    public static final Supplier<BlockEntityType<KazanokBlockEntity>> KAZANOK_ENTITY = BLOCK_ENTITIES.register("kazanok",
            () -> BlockEntityType.Builder.of(KazanokBlockEntity::new, KAZANOK_BLOCK.get()).build(null));

    public static final Supplier<Block> TENT_BLOCK = BLOCKS.register("tent", TentBlock::new);
    public static final Supplier<Item> TENT = ITEMS.register("tent", () -> new CampBlockItem(TENT_BLOCK.get(), "tent"));
    public static final Supplier<BlockEntityType<TentBlockEntity>> TENT_ENTITY = BLOCK_ENTITIES.register("tent",
            () -> BlockEntityType.Builder.of(TentBlockEntity::new, TENT_BLOCK.get()).build(null));

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, ID);
    public static final Supplier<Item> TOMAHAWK = ITEMS.register("tomahawk", () -> new ThrowingItem(true));
    public static final Supplier<Item> THROWING_KNIFE = ITEMS.register("throwing_knife", () -> new ThrowingItem(false));
    public static final Supplier<EntityType<ThrownWeapon>> THROWN = ENTITIES.register("thrown_weapon",
            () -> EntityType.Builder.<ThrownWeapon>of(ThrownWeapon::new, MobCategory.MISC).sized(0.35f, 0.35f)
                    .clientTrackingRange(6).updateInterval(20).build("thrown_weapon"));

    /** В 1.21 есть ещё тип BODY (для животных), он нам не нужен. */
    private static final ArmorItem.Type[] TYPES = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE,
            ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};

    static List<Supplier<Item>> armor() { return ALL; }

    static {
        for (ArmorSet set : ArmorSet.values())
            for (ArmorItem.Type type : TYPES)
                ALL.add(ITEMS.register(set.id() + "_" + type.getName(), () -> new TacArmorItem(set, type)));
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.tacgear"))
                .icon(() -> new ItemStack(piece(NATO, ArmorItem.Type.HELMET)))
                .displayItems((params, out) -> {
                    // первый ряд: ровно 9 предметов снаряжения, чтобы комплекты ниже не съезжали
                    for (Supplier<Item> gear : List.of(THROWING_KNIFE, TOMAHAWK, SHOVEL, MEDKIT, BINOCULARS,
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
                        for (ArmorItem.Type type : TYPES)
                            for (int i = start; i < start + 9; i++) out.accept(piece(sets[i], type));
                    for (int i = inRows; i < sets.length; i++)
                        for (ArmorItem.Type type : TYPES) out.accept(piece(sets[i], type));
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
        return ALL.get(set.ordinal() * TYPES.length + type.ordinal()).get();
    }

    public TacGear(IEventBus bus, net.neoforged.fml.ModContainer container) {
        container.registerConfig(
                net.neoforged.fml.config.ModConfig.Type.CLIENT, Settings.SPEC);
        TacMaterial.MATERIALS.register(bus);
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        BLOCK_ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        ModSounds.SOUNDS.register(bus);
        NeoForge.EVENT_BUS.register(Loot.class);
        NeoForge.EVENT_BUS.register(Abilities.class);
        NeoForge.EVENT_BUS.register(Back.class);
        NeoForge.EVENT_BUS.register(HelmetLamp.class);
        NeoForge.EVENT_BUS.register(LighterItem.Events.class);
        NeoForge.EVENT_BUS.register(KazanokBlock.Events.class);
        bus.addListener(Network::register);
    }
}
