package com.primalinstinct.client;

import com.primalinstinct.config.InstinctConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class InstinctAudio {
    private static InstinctPressureSound pressureSound;

    private InstinctAudio() {
    }

    public static void update(Player player, double pressure, double sizeWeight) {
        if (!InstinctConfig.AUDIO_ENABLED.get()) {
            stop();
            return;
        }

        if (pressureSound != null && pressureSound.isStopped()) {
            pressureSound = null;
        }
        if (pressureSound == null && pressure < 0.015D) {
            return;
        }
        if (pressureSound == null) {
            pressureSound = new InstinctPressureSound(player);
            Minecraft.getInstance().getSoundManager().play(pressureSound);
        }
        pressureSound.setPressure((float) pressure, (float) sizeWeight);
    }

    public static void stop() {
        if (pressureSound != null) {
            pressureSound.shutdown();
            pressureSound = null;
        }
    }
}
