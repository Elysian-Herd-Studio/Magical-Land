package top.elysianherd.magicaland.sound;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public final class BlockStepSounds {
    private static Set<SoundEvent> sounds;
    private BlockStepSounds() {}

    public static boolean contains(SoundEvent sound) {
        if (sounds == null) {
            var found = Collections.newSetFromMap(new IdentityHashMap<SoundEvent, Boolean>());
            for (var block : BuiltInRegistries.BLOCK) for (var state : block.getStateDefinition().getPossibleStates())
                found.add(state.getSoundType().getStepSound());
            sounds = Collections.unmodifiableSet(found);
        }
        return sounds.contains(sound);
    }
}
