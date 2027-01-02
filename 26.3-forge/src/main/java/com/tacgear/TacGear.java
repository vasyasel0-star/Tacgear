package com.tacgear;

import com.tacgear.core.ArmorSet;
import static com.tacgear.core.ArmorSet.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Mod(TacGear.ID)
public class TacGear {
    public static final String ID = "tacgear";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final List<RegistryObject<Item>> ALL = new ArrayList<>();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);

    public static ResourceKey<Item> itemKey(String name) { return ITEMS.key(name); }
    public static ResourceKey<Block> blockKey(String name) { return BLOCKS.key(name); }

    public static final RegistryObject<Block> BACKPACK_BLOCK = BLOCKS.register("backpack", BackpackBlock::new);
    public static final RegistryObject<Item> BACKPACK =
            ITEMS.register("backpack", () -> new BackpackItem(BACKPACK_BLOCK.get()));
    public static final RegistryObject<Item> PARACHUTE = ITEMS.register("parachute", ParachuteItem::new);
    public static final RegistryObject<BlockEntityType<BackpackBlockEntity>> BACKPACK_ENTITY = BLOCK_ENTITIES.register("backpack",
            () -> new BlockEntityType<>(BackpackBlockEntity::new, Set.of(BACKPACK_BLOCK.get())));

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
            () -> new BlockEntityType<>(KazanokBlockEntity::new, Set.of(KAZANOK_BLOCK.get())));

    public static final RegistryObject<Block> TENT_BLOCK = BLOCKS.register("tent", TentBlock::new);
    public static final RegistryObject<Item> TENT = ITEMS.register("tent", () -> new CampBlockItem(TENT_BLOCK.get(), "tent"));
    public static final RegistryObject<BlockEntityType<TentBlockEntity>> TENT_ENTITY = BLOCK_ENTITIES.register("tent",
            () -> new BlockEntityType<>(TentBlockEntity::new, Set.of(TENT_BLOCK.get())));

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final RegistryObject<Item> TOMAHAWK = ITEMS.register("tomahawk", () -> new ThrowingItem(true));
    public static final RegistryObject<Item> THROWING_KNIFE = ITEMS.register("throwing_knife", () -> new ThrowingItem(false));
    public static final RegistryObject<EntityType<ThrownWeapon>> THROWN = ENTITIES.register("thrown_weapon",
            () -> EntityType.Builder.<ThrownWeapon>of(ThrownWeapon::new, MobCategory.MISC).sized(0.35f, 0.35f)
                    .clientTrackingRange(6).updateInterval(20).build(ENTITIES.key("thrown_weapon")));

    private static final ArmorType[] TYPES = {ArmorType.HELMET, ArmorType.CHESTPLATE,
            ArmorType.LEGGINGS, ArmorType.BOOTS};

    static List<RegistryObject<Item>> armor() { return ALL; }

    static {
        for (ArmorSet set : ArmorSet.values())
            for (ArmorType type : TYPES) {
                String name = set.id() + "_" + type.getName();
                ALL.add(ITEMS.register(name, () -> new TacArmorItem(set, type, ITEMS.key(name))));
            }
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.tacgear"))
                .icon(() -> new ItemStack(piece(NATO, ArmorType.HELMET)))
                .displayItems((params, out) -> {
                    for (RegistryObject<Item> gear : List.of(THROWING_KNIFE, TOMAHAWK, SHOVEL, MEDKIT, BINOCULARS,
                            RADIO, LIGHTER, KAZANOK, TENT)) out.accept(gear.get());
                    ArmorSet[] sets = {
                            NATO, US_MARINE, BRITISH, GERMAN, FRENCH, RU_EMR, RU_FORMA, UA_MM14,
                            GHILLIE, GHILLIE_WINTER, FINN_SNIPER, FOREST, DESERT, ARCTIC, URBAN, BLACK_MULTICAM,
                            NIGHT_OPS, SWAT, POLICE, FIREFIGHTER, EOD, JUGGERNAUT, TANKER, CHEM_LAB, RAD_SUIT,
                            PILOT, DIVER, PARATROOPER, VDV,
                            USSR_1941, USSR_PILOTKA, USSR_AFGHAN, WEHR_FIELD, WEHR_OFFICER, ZONE_WANDERER, TUNNEL_RANGER,
                            COSMONAUT};
                    int inRows = sets.length / 9 * 9;
                    for (int start = 0; start < inRows; start += 9)
                        for (ArmorType type : TYPES)
                            for (int i = start; i < start + 9; i++) out.accept(piece(sets[i], type));
                    for (int i = inRows; i < sets.length; i++)
                        for (ArmorType type : TYPES) out.accept(piece(sets[i], type));
                    ItemStack bag = new ItemStack(BACKPACK.get());
                    BackpackItem.setStyle(bag, "forest", 0);
                    out.accept(bag);
                    out.accept(ParachuteItem.styled(PARACHUTE.get(), ParachuteItem.GREY));
                    out.accept(POLICE_BATON.get());
                    out.accept(POLICE_SHIELD.get());
                })
                .build());
    }

    private static Item piece(ArmorSet set, ArmorType type) {
        return ALL.get(set.ordinal() * TYPES.length + type.ordinal()).get();
    }

    public TacGear(FMLJavaModLoadingContext context) {
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) com.tacgear.client.ClientSetup.init(context);
        var bus = context.getModBusGroup();
        context.registerConfig(ModConfig.Type.CLIENT, Settings.SPEC);
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        BLOCK_ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        ModSounds.SOUNDS.register(bus);
        net.minecraftforge.event.LootTableLoadEvent.BUS.addListener(Loot::load);
        MinecraftForge.EVENT_BUS.register(Abilities.class);
        MinecraftForge.EVENT_BUS.register(Back.class);
        net.minecraftforge.event.TickEvent.PlayerTickEvent.Post.BUS.addListener(HelmetLamp::tick);
        net.minecraftforge.event.TickEvent.PlayerTickEvent.Post.BUS.addListener(LighterItem.Events::tick);
        net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock.BUS.addListener(KazanokBlock.Events::ignite);
        Network.register();
    }
}
