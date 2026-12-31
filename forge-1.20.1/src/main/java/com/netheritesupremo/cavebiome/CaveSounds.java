package com.netheritesupremo.cavebiome;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Sons do lemonling (gravados pelo usuario). */
public final class CaveSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, NetheriteSupremo.MODID);

    public static final RegistryObject<SoundEvent> LEMONLING_AMBIENT = reg("entity.lemonling.ambient");
    public static final RegistryObject<SoundEvent> LEMONLING_HURT = reg("entity.lemonling.hurt");
    public static final RegistryObject<SoundEvent> LEMONLING_DEATH = reg("entity.lemonling.death");

    private CaveSounds() {
    }

    private static RegistryObject<SoundEvent> reg(String id) {
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(NetheriteSupremo.MODID, id)));
    }
}
