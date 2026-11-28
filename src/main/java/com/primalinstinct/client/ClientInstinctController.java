package com.primalinstinct.client;

import com.primalinstinct.PrimalInstinct;
import com.primalinstinct.config.InstinctConfig;
import com.primalinstinct.core.AwarenessTracker;
import com.primalinstinct.core.EncounterManager;
import com.primalinstinct.core.EncounterSignal;
import com.primalinstinct.core.ThreatCandidate;
import com.primalinstinct.core.ThreatGroup;
import com.primalinstinct.core.ThreatGrouper;
import com.primalinstinct.core.ThreatScanner;
import com.primalinstinct.thought.ThoughtContext;
import com.primalinstinct.thought.ThoughtDatabase;
import com.primalinstinct.thought.ThoughtDefinition;
import com.primalinstinct.thought.ThoughtSelector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = PrimalInstinct.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientInstinctController {
    private static final AwarenessTracker AWARENESS = new AwarenessTracker();
    private static final EncounterManager ENCOUNTERS = new EncounterManager();
    private static final ThoughtDatabase THOUGHT_DATABASE = new ThoughtDatabase();
    private static final ThoughtSelector THOUGHT_SELECTOR = new ThoughtSelector();

    private static List<ThreatCandidate> candidates = new ArrayList<>();
    private static Level lastLevel;
    private static LocalPlayer lastPlayer;
    private static int tickCounter;
    private static int lastScanTick = Integer.MIN_VALUE;
    private static boolean databaseLoaded;

    private ClientInstinctController() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Level level = minecraft.level;

        if (player == null || level == null) {
            reset();
            return;
        }

        if (lastLevel != level || lastPlayer != player) {
            reset();
            lastLevel = level;
            lastPlayer = player;
        }

        tickCounter++;
        if (!databaseLoaded) {
            THOUGHT_DATABASE.load();
            databaseLoaded = true;
        }

        int interval = InstinctConfig.SCAN_INTERVAL.get();
        if (lastScanTick == Integer.MIN_VALUE || tickCounter - lastScanTick >= interval) {
            lastScanTick = tickCounter;
            candidates = ThreatScanner.scan(level, player);
            List<ThreatGroup> groups = ThreatGrouper.group(candidates);
            EncounterSignal signal = ENCOUNTERS.update(candidates, groups);
            if (signal != null && InstinctConfig.THOUGHTS_ENABLED.get()) {
                Set<String> context = ThoughtContext.build(level, player, signal.group());
                String kind = signal.kind() == EncounterSignal.Kind.ESCALATION ? "escalation" : "opening";
                ThoughtDefinition thought = THOUGHT_SELECTOR.choose(THOUGHT_DATABASE, context, kind);
                if (thought != null) {
                    ThoughtHud.show(thought.text, signal.kind() == EncounterSignal.Kind.ESCALATION, tickCounter);
                }
            }
        }

        AWARENESS.tick(player, candidates, ENCOUNTERS);
        ENCOUNTERS.reconcileRecognition(candidates);
        updateAudio(player);
    }

    private static void updateAudio(LocalPlayer player) {
        double radius = ThreatScanner.effectiveRadius(player);
        double strongestPressure = 0.0D;
        double strongestSize = 0.0D;

        for (ThreatCandidate candidate : candidates) {
            if (ENCOUNTERS.isRecognized(candidate.id())) {
                continue;
            }

            double distanceFactor = Mth.clamp(1.0D - candidate.distance() / radius, 0.0D, 1.0D);
            double distancePressure = Math.pow(distanceFactor, 1.45D);
            double pressure = 0.035D + distancePressure * 0.68D
                    + candidate.scale().pressureWeight() * 0.20D
                    + (candidate.targetingPlayer() ? 0.09D : 0.0D)
                    + (candidate.isRushing() ? 0.08D : 0.0D);
            pressure = Mth.clamp(pressure, 0.0D, 0.9D);

            if (pressure > strongestPressure) {
                strongestPressure = pressure;
                strongestSize = candidate.scale().pressureWeight();
            }
        }

        InstinctAudio.update(player, strongestPressure, strongestSize);
    }

    public static int getTickCounter() {
        return tickCounter;
    }

    private static void reset() {
        candidates = new ArrayList<>();
        AWARENESS.clear();
        ENCOUNTERS.reset();
        THOUGHT_SELECTOR.clearHistory();
        ThoughtHud.clear();
        InstinctAudio.stop();
        lastScanTick = Integer.MIN_VALUE;
        lastLevel = null;
        lastPlayer = null;
        databaseLoaded = false;
        tickCounter = 0;
    }
}
