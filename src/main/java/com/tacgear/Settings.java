package com.tacgear;

import net.minecraftforge.common.ForgeConfigSpec;

/** Личные настройки игрока: config/tacgear-client.toml. */
public final class Settings {
    private Settings() {}

    public static final ForgeConfigSpec SPEC;
    /** Проценты 0..100; 0 отключает. */
    public static final ForgeConfigSpec.IntValue BREATH_VOLUME, CAMERA_SHAKE;
    public static final ForgeConfigSpec.BooleanValue MASK_FOG, CHUTE_FIRST_PERSON;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        BREATH_VOLUME = b.comment("Громкость дыхания в противогазе, %").defineInRange("breathVolume", 100, 0, 100);
        MASK_FOG = b.comment("Запотевание стекла на бегу").define("maskFog", true);
        CAMERA_SHAKE = b.comment("Тряска камеры при ударах лопатой, %").defineInRange("cameraShake", 100, 0, 100);
        CHUTE_FIRST_PERSON = b.comment("Купол парашюта от первого лица").define("chuteFirstPerson", true);
        SPEC = b.build();
    }
}
