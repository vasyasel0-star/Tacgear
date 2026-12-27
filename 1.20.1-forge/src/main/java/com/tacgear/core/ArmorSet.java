package com.tacgear.core;

/** Чистые данные без классов Minecraft: переносятся на любую версию без изменений. */
public enum ArmorSet {
    USSR_1941(Head.SSH, Chest.RKKA, Ability.RESIST, "red_wool", 1),
    USSR_PILOTKA(Head.PILOTKA, Chest.RKKA, Ability.SPEED, "red_dye", 0),
    USSR_AFGHAN(Head.SSH, Chest.UNIFORM, Ability.FIRE, "cactus", 1),
    WEHR_FIELD(Head.STAHL, Chest.WEHR, Ability.RESIST, "gray_wool", 1),
    WEHR_OFFICER(Head.PEAKED, Chest.WEHR, Ability.STRENGTH, "light_gray_wool", 1),
    GHILLIE_WINTER(Head.HOOD, Chest.GHILLIE, Ability.STEALTH, "snow_block", 0),
    EOD(Head.EOD, Chest.EOD, Ability.TANK, "tnt", 3),
    NATO(Head.COMBAT, Chest.CARRIER, Ability.RESIST, "green_dye", 2),
    RU_EMR(Head.RATNIK, Chest.CARRIER, Ability.STRENGTH, "lime_dye", 2),
    RU_FORMA(Head.CAP, Chest.UNIFORM, Ability.SPEED, "green_wool", 0),
    UA_MM14(Head.COMBAT, Chest.CARRIER, Ability.SPEED, "yellow_dye", 2),
    US_MARINE(Head.NVG, Chest.CARRIER, Ability.STRENGTH, "brown_dye", 2),
    BRITISH(Head.COMBAT, Chest.CARRIER, Ability.RESIST, "wheat", 2),
    GERMAN(Head.RATNIK, Chest.CARRIER, Ability.RESIST, "dark_oak_leaves", 2),
    FRENCH(Head.RATNIK, Chest.CARRIER, Ability.SPEED, "birch_leaves", 2),
    FINN_SNIPER(Head.HOOD, Chest.UNIFORM, Ability.SNIPER, "snowball", 1),
    FOREST(Head.COMBAT, Chest.UNIFORM, Ability.SPEED, "oak_leaves", 1),
    DESERT(Head.COMBAT, Chest.CARRIER, Ability.FIRE, "sand", 1),
    ARCTIC(Head.NVG, Chest.CARRIER, Ability.WATER, "ice", 2),
    BLACK_MULTICAM(Head.NVG, Chest.CARRIER, Ability.NIGHT, "coal", 2),
    GHILLIE(Head.HOOD, Chest.GHILLIE, Ability.STEALTH, "vine", 0),
    SWAT(Head.RIOT, Chest.CARRIER, Ability.RESIST, "black_dye", 2),
    POLICE(Head.PEAKED, Chest.UNIFORM, Ability.RESIST, "blue_wool", 1),
    URBAN(Head.MASK, Chest.CARRIER, Ability.SPEED, "gray_dye", 1),
    NIGHT_OPS(Head.NVG, Chest.CARRIER, Ability.NIGHT, "spider_eye", 2),
    TANKER(Head.TANKER, Chest.UNIFORM, Ability.FIRE, "iron_nugget", 1),
    JUGGERNAUT(Head.JUGG, Chest.JUGG, Ability.TANK, "iron_block", 3),
    CHEM_LAB(Head.CHEM, Chest.CHEM, Ability.FIRE, "yellow_wool", 0),
    RAD_SUIT(Head.RAD, Chest.RAD, Ability.WATER, "slime_ball", 1),
    ZONE_WANDERER(Head.ZONE, Chest.ZONE, Ability.NIGHT, "leather", 2),
    TUNNEL_RANGER(Head.TUNNEL, Chest.TUNNEL, Ability.STEALTH, "rail", 2),
    FIREFIGHTER(Head.FIRE, Chest.FIRE, Ability.FIRE, "blaze_powder", 2),
    PILOT(Head.FLIGHT, Chest.FLIGHT, Ability.RESIST, "glass_pane", 1),
    DIVER(Head.DIVE, Chest.DIVE, Ability.WATER, "dried_kelp", 1),
    PARATROOPER(Head.PARA, Chest.PARA, Ability.SPEED, "string", 1),
    COSMONAUT(Head.SPACE, Chest.SPACE, Ability.WATER, "orange_wool", 1),
    VDV(Head.BERET, Chest.PARA, Ability.SPEED, "light_blue_wool", 1);

    public enum Head { COMBAT, NVG, RATNIK, TANKER, HOOD, RIOT, MASK, AGENT, JUGG, CAP, SSH, PILOTKA, STAHL, PEAKED, EOD, CHEM, RAD, ZONE, TUNNEL, FIRE, FLIGHT, DIVE, PARA, SPACE, BERET }
    public enum Chest { CARRIER, GHILLIE, SUIT, JUGG, UNIFORM, RKKA, WEHR, EOD, CHEM, RAD, ZONE, TUNNEL, FIRE, FLIGHT, DIVE, PARA, SPACE }
    public enum Ability { RESIST, STRENGTH, SPEED, SNIPER, FIRE, WATER, STEALTH, NIGHT, HERO, TANK }

    public final Head head;
    public final Chest chest;
    public final Ability ability;
    public final String craftItem;
    public final int tier;

    ArmorSet(Head head, Chest chest, Ability ability, String craftItem, int tier) {
        this.head = head; this.chest = chest; this.ability = ability; this.craftItem = craftItem; this.tier = tier;
    }

    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
}
