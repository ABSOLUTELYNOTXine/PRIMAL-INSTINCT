package com.primalinstinct.thought;

import com.primalinstinct.core.ThreatCandidate;
import com.primalinstinct.core.ThreatGroup;
import com.primalinstinct.core.ThreatMovementTracker;
import com.primalinstinct.core.VisualClarity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class ThoughtContext {
    private ThoughtContext() {
    }

    public static Set<String> build(
            Level level,
            Player player,
            ThreatGroup group,
            ThreatMovementTracker movement,
            UUID focusId
    ) {
        Set<String> tags = new HashSet<>();
        ThreatCandidate focus = group.members().stream()
                .filter(candidate -> candidate.id().equals(focusId))
                .findFirst()
                .orElseGet(group::nearestMember);

        VisualClarity.Result visual = VisualClarity.evaluate(player, focus);
        BlockPos playerPosition = player.blockPosition();

        if (visual.peripheral()) tags.add("peripheral");
        if (visual.directFocus()) tags.add("direct_focus");
        if (!visual.lineOfSight() || visual.isSilhouetteOnly()) tags.add("uncertain");
        if (visual.isSilhouetteOnly()) tags.add("silhouette");
        if (visual.clarity() >= 0.62D && visual.directFocus()) tags.add("clear_view");

        int light = visual.blockLight();
        if (player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION)) light = 15;
        if (light <= 1) tags.add("dark");
        else if (light <= 5) tags.add("dim");

        if (level.isNight()) tags.add("night");
        else tags.add("day");
        if (level.isRainingAt(playerPosition)) tags.add("rain");
        if (level.isThundering()) tags.add("storm");

        var biome = level.getBiome(playerPosition);
        if (biome.is(BiomeTags.IS_FOREST)) tags.add("forest");
        if (biome.is(Tags.Biomes.IS_SNOWY)) tags.add("snowy");
        if (biome.is(Tags.Biomes.IS_SWAMP)) tags.add("swamp");
        if (biome.is(Tags.Biomes.IS_DESERT)) tags.add("desert");
        if (isOpenArea(level, player)) tags.add("open");

        if (player.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)) {
            tags.add("blind");
            tags.add("uncertain");
        }
        if (player.getHealth() <= player.getMaxHealth() * 0.35F) tags.add("vulnerable");
        if (player.isSprinting()) tags.add("sprinting");
        if (player.isCrouching()) tags.add("sneaking");

        if (focus.distance() <= 12.0D
                && (focus.targetingPlayer() || movement.isRushing(focus.id()))) {
            tags.add("acute");
        }

        return Set.copyOf(tags);
    }

    private static boolean isOpenArea(Level level, Player player) {
        Vec3 start = player.getEyePosition();
        int clear = 0;
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4.0D;
            Vec3 end = start.add(Math.cos(angle) * 12.0D, 0.0D, Math.sin(angle) * 12.0D);
            if (level.clip(new ClipContext(
                    start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player
            )).getType() == HitResult.Type.MISS) {
                clear++;
            }
        }
        return clear >= 6;
    }
}