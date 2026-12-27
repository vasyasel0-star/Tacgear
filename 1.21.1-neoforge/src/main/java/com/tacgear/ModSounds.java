package com.tacgear;

import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    private ModSounds() {}

    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, TacGear.ID);
    public static final Supplier<SoundEvent> BREATH_IN = add("breath_in");
    public static final Supplier<SoundEvent> BREATH_OUT = add("breath_out");
    public static final Supplier<SoundEvent> WRIST = add("wrist");
    public static final Supplier<SoundEvent> MEDKIT_OPEN = add("medkit_open");
    public static final Supplier<SoundEvent> MEDKIT_ZIP = add("medkit_zip");
    public static final Supplier<SoundEvent> MEDKIT_CLOSE = add("medkit_close");
    public static final Supplier<SoundEvent> SYRINGE_CAP = add("syringe_cap");
    public static final Supplier<SoundEvent> SYRINGE_INJECT = add("syringe_inject");
    public static final Supplier<SoundEvent> SYRINGE_TOSS = add("syringe_toss");

    public static final Supplier<SoundEvent> LIGHTER_OPEN = add("lighter_open");
    public static final Supplier<SoundEvent> LIGHTER_CLOSE = add("lighter_close");
    public static final Supplier<SoundEvent> LIGHTER_STRIKE = add("lighter_strike");
    public static final Supplier<SoundEvent> LIGHTER_BURN = add("lighter_burn");

    public static final Supplier<SoundEvent> SHOVEL_WINDUP = add("shovel_windup");

    public static final Supplier<SoundEvent> AXE_SWING = add("axe_swing");
    public static final Supplier<SoundEvent> KNIFE_SWING = add("knife_swing");
    public static final Supplier<SoundEvent> WEAPON_THROW = add("weapon_throw");
    public static final Supplier<SoundEvent> HIT_FLESH = add("hit_flesh");
    public static final Supplier<SoundEvent> HIT_WOOD = add("hit_wood");
    public static final Supplier<SoundEvent> HIT_HARD = add("hit_hard");
    public static final Supplier<SoundEvent> AXE_CHOP = add("axe_chop");
    public static final Supplier<SoundEvent> AXE_WRENCH = add("axe_wrench");
    public static final Supplier<SoundEvent> AXE_DRAW = add("axe_draw");
    public static final Supplier<SoundEvent> KNIFE_DRAW = add("knife_draw");
    public static final Supplier<SoundEvent> WEAPON_PICKUP = add("weapon_pickup");

    private static Supplier<SoundEvent> add(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(TacGear.ID, name)));
    }
}
