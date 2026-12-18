package dev.liquidmods.liquidvisuals.sound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Registry;

public final class LiquidSounds {
    public static final Identifier CLICK_ID = Identifier.fromNamespaceAndPath("liquidvisuals", "ui_click");
    public static final SoundEvent UI_CLICK = Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            CLICK_ID,
            SoundEvent.createVariableRangeEvent(CLICK_ID)
    );

    private LiquidSounds() {}
}
