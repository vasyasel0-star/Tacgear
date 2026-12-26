package com.tacgear;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    private ModSounds() {}

    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, TacGear.ID);
    public static final RegistryObject<SoundEvent> BREATH_IN = add("breath_in");
    public static final RegistryObject<SoundEvent> BREATH_OUT = add("breath_out");
    public static final RegistryObject<SoundEvent> WRIST = add("wrist");
    public static final RegistryObject<SoundEvent> MEDKIT_OPEN = add("medkit_open");
    public static final RegistryObject<SoundEvent> MEDKIT_ZIP = add("medkit_zip");
    public static final RegistryObject<SoundEvent> MEDKIT_CLOSE = add("medkit_close");
    public static final RegistryObject<SoundEvent> SYRINGE_CAP = add("syringe_cap");
    public static final RegistryObject<SoundEvent> SYRINGE_INJECT = add("syringe_inject");
    public static final RegistryObject<SoundEvent> SYRINGE_TOSS = add("syringe_toss");

    public static final RegistryObject<SoundEvent> LIGHTER_OPEN = add("lighter_open");
    public static final RegistryObject<SoundEvent> LIGHTER_CLOSE = add("lighter_close");
    public static final RegistryObject<SoundEvent> LIGHTER_STRIKE = add("lighter_strike");
    public static final RegistryObject<SoundEvent> LIGHTER_BURN = add("lighter_burn");

    public static final RegistryObject<SoundEvent> SHOVEL_WINDUP = add("shovel_windup");

    private static RegistryObject<SoundEvent> add(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(TacGear.ID, name)));
    }
}
