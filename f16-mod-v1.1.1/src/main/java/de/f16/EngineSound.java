package de.f16;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

public class EngineSound extends AbstractTickableSoundInstance {
    private final F16Entity jet;

    public EngineSound(F16Entity jet) {
        super(F16Mod.ENGINE, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.jet = jet;
        looping = true;
        delay = 0;
        volume = 0.01f;
        x = jet.getX(); y = jet.getY(); z = jet.getZ();
    }

    @Override public boolean canStartSilent() { return true; }

    @Override
    public void tick() {
        if (jet.isRemoved()) { stop(); return; }
        double dx = jet.getX() - x, dy = jet.getY() - y, dz = jet.getZ() - z;
        float speed = (float) Math.min(2.6, Math.sqrt(dx*dx + dy*dy + dz*dz));
        x = jet.getX(); y = jet.getY(); z = jet.getZ();
        boolean running = jet.getControllingPassenger() != null;
        float power = Math.max(speed / 2.6f, jet.throttle);
        volume = running ? 0.4f + 1.6f * power : 0;
        pitch = 0.6f + 1.1f * power;
    }
}
