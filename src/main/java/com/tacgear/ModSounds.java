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
    public static final RegistryObject<SoundEvent> BANDAGE = add("bandage");

    private static RegistryObject<SoundEvent> add(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(TacGear.ID, name)));
    }
}
