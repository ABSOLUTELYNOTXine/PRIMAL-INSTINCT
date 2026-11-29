package com.primalinstinct.core;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class AwarenessTracker {
    private static final int MEMORY_GRACE_TICKS = 80;
    private static final double CAMERA_TURN_LIMIT = Math.toRadians(11.0D);

    private final Map<UUID, PerceptionMemory> memories = new HashMap<>();
    private Vec3 previousLookDirection;

    public void tick(Player player, List<ThreatCandidate> candidates, EncounterManager encounters, int tick) {
        Vec3 lookDirection = VisualClarity.cameraLookDirection(player);
        double cameraTurn = previousLookDirection == null
                ? 0.0D
                : Math.acos(clamp(previousLookDirection.dot(lookDirection), -1.0D, 1.0D));
        previousLookDirection = lookDirection;
        double cameraStability = clamp(1.0D - cameraTurn / CAMERA_TURN_LIMIT, 0.12D, 1.0D);

        for (ThreatCandidate candidate : candidates) {
            UUID id = candidate.id();
            PerceptionMemory memory = memories.computeIfAbsent(id, ignored -> new PerceptionMemory());
            memory.lastSeenTick = tick;

            if (encounters.isRecognized(id)) {
                memory.focusProgress = 1.0F;
                continue;
            }

            VisualClarity.Result visual = VisualClarity.evaluate(player, candidate);
            memory.directFocus = visual.directFocus() && visual.lineOfSight();
            if (memory.directFocus && visual.maxProgress() > 0.0D) {
                double familiarity = 1.0D + Math.min(0.30D, memory.peripheralExposure * 0.5D);
                double stability = 0.25D + cameraStability * 0.75D;
                double visibility = 0.55D + visual.visibility() * 0.45D;
                float gain = (float) ((0.012D + visual.clarity() * 0.055D)
                        * familiarity * stability * visibility);
                memory.focusProgress = (float) Math.min(
                        visual.maxProgress(),
                        memory.focusProgress + gain
                );
                memory.peripheralExposure = Math.max(0.0F, memory.peripheralExposure - 0.045F);
            } else if (visual.peripheral() && visual.lineOfSight()) {
                float exposure = (float) ((0.003D + visual.clarity() * 0.020D)
                        * Math.max(0.15D, visual.visibility()));
                memory.peripheralExposure = (float) Math.min(0.65D, memory.peripheralExposure + exposure);
                memory.focusProgress = Math.max(0.0F, memory.focusProgress - 0.012F);
            } else {
                memory.focusProgress = Math.max(
                        0.0F,
                        memory.focusProgress - (visual.inView() ? 0.020F : 0.032F)
                );
                memory.peripheralExposure = Math.max(0.0F, memory.peripheralExposure - 0.025F);
            }

            if (memory.focusProgress >= 0.92F && visual.maxProgress() >= 0.92D) {
                encounters.markRecognized(id);
                memory.focusProgress = 1.0F;
            }
        }

        Iterator<Map.Entry<UUID, PerceptionMemory>> iterator = memories.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, PerceptionMemory> entry = iterator.next();
            if (entry.getValue().lastSeenTick < tick) {
                entry.getValue().directFocus = false;
            }
            if (tick - entry.getValue().lastSeenTick > MEMORY_GRACE_TICKS) {
                iterator.remove();
            }
        }
    }

    public boolean isDirectlyFocused(UUID id) {
        PerceptionMemory memory = memories.get(id);
        return memory != null && memory.directFocus;
    }

    public float getProgress(UUID id) {
        PerceptionMemory memory = memories.get(id);
        return memory == null ? 0.0F : memory.focusProgress;
    }

    public float getPeripheralExposure(UUID id) {
        PerceptionMemory memory = memories.get(id);
        return memory == null ? 0.0F : memory.peripheralExposure;
    }

    public int trackedCount() {
        return memories.size();
    }

    public void clear() {
        memories.clear();
        previousLookDirection = null;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static final class PerceptionMemory {
        private float focusProgress;
        private float peripheralExposure;
        private int lastSeenTick;
        private boolean directFocus;
    }
}