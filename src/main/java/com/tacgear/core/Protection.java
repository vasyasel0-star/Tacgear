package com.tacgear.core;

/** Защита комплекта по типу снаряжения. Для сравнения: кожа 7, железо 15, алмаз 20, незерит 20 (+прочность). */
public record Protection(int helmet, int chest, int legs, int boots, float toughness, float knockback) {
    /** Какую долю урона пуль гасит полный комплект: 0 у гражданской одежды. */
    public static float bulletShield(ArmorSet s) {
        return switch (s) {
            case EOD, JUGGERNAUT -> 0.75f;
            case NATO, RU_EMR, UA_MM14, US_MARINE, BRITISH, GERMAN, FRENCH, DESERT, ARCTIC, BLACK_MULTICAM, NIGHT_OPS, SWAT -> 0.6f;
            case URBAN, ZONE_WANDERER, TUNNEL_RANGER, PARATROOPER, VDV -> 0.4f;
            case USSR_1941, USSR_AFGHAN, WEHR_FIELD, FOREST, RU_FORMA, TANKER, POLICE -> 0.25f;
            default -> 0;
        };
    }

    public static Protection of(ArmorSet s) {
        return switch (s) {
            // ткань без брони
            case USSR_PILOTKA, RU_FORMA, FOREST, FINN_SNIPER, GHILLIE, GHILLIE_WINTER, WEHR_OFFICER, CHEM_LAB ->
                    new Protection(1, 2, 2, 1, 0, 0);
            // стальная каска и форма
            case USSR_1941, USSR_AFGHAN, WEHR_FIELD -> new Protection(2, 2, 2, 1, 0, 0);
            // плотная спецодежда
            case TANKER, RAD_SUIT -> new Protection(1, 3, 2, 1, 0, 0);
            case POLICE -> new Protection(1, 4, 2, 1, 0, 0);
            case FIREFIGHTER -> new Protection(2, 3, 3, 2, 0, 0);
            // лёгкая и самодельная броня
            case URBAN -> new Protection(1, 5, 3, 2, 0.5f, 0);
            case ZONE_WANDERER, TUNNEL_RANGER -> new Protection(2, 5, 4, 2, 0.5f, 0);
            // современные бронежилеты с плитами и кевларовые шлемы
            case NATO, RU_EMR, UA_MM14, US_MARINE, BRITISH, GERMAN, FRENCH, DESERT, ARCTIC, BLACK_MULTICAM, NIGHT_OPS ->
                    new Protection(3, 7, 4, 2, 2, 0);
            case SWAT -> new Protection(3, 7, 5, 2, 2, 0.05f);
            case PILOT -> new Protection(2, 3, 2, 1, 0, 0);
            case DIVER -> new Protection(1, 2, 2, 1, 0, 0);
            case PARATROOPER, VDV -> new Protection(2, 4, 3, 2, 0, 0);
            case COSMONAUT -> new Protection(2, 3, 2, 1, 0, 0);
            // тяжёлые костюмы
            case EOD -> new Protection(3, 8, 6, 3, 3, 0.1f);
            case JUGGERNAUT -> new Protection(3, 8, 6, 3, 3, 0.15f);
        };
    }
}
