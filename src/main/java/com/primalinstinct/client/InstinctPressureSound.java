package com.primalinstinct.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

public final class InstinctPressureSound extends AbstractTickableSoundInstance {
    private final Player player;
    private float targetVolume;
    private float targetPitch = 0.82F;
    private boolean stopped;

    public InstinctPressureSound(Player player) {
        super(net.minecraft.sounds.SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, RandomSource.create());
        this.player = player;
        this.looping = true;
        this.delay = 0;
        this.relative = true;
        this.attenuation = net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE;
        this.volume = 0.0F;
    }

    public void setPressure(float pressure, float sizeWeight) {
        this.targetVolume = Mth.clamp(pressure, 0.0F, 0.9F);
        this.targetPitch = Mth.clamp(1.02F - sizeWeight * 0.34F + pressure * 0.08F, 0.52F, 1.2F);
    }

    public void shutdown() {
        stopped = true;
        super.stop();
    }

    public boolean isStopped() {
        return stopped;
    }

    @Override
    public void tick() {
        if (player.isRemoved() || !player.isAlive()) {
            shutdown();
            return;
        }

        this.volume = Mth.lerp(0.075F, this.volume, targetVolume);
        this.pitch = Mth.lerp(0.04F, this.pitch, targetPitch);

        if (targetVolume <= 0.005F && this.volume <= 0.01F) {
            shutdown();
        }
    }
}
