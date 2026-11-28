package com.primalinstinct.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class InstinctConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue BASE_RADIUS;
    public static final ForgeConfigSpec.IntValue SCAN_INTERVAL;
    public static final ForgeConfigSpec.IntValue SNEAK_RADIUS_BONUS;
    public static final ForgeConfigSpec.IntValue SPRINT_RADIUS_PENALTY;
    public static final ForgeConfigSpec.BooleanValue THOUGHTS_ENABLED;
    public static final ForgeConfigSpec.BooleanValue AUDIO_ENABLED;
    public static final ForgeConfigSpec.BooleanValue THOUGHT_VIBRATION;

    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("scanner");
        BASE_RADIUS = BUILDER.comment("Base surface-threat search radius in blocks.")
                .defineInRange("baseRadius", 50, 16, 64);
        SCAN_INTERVAL = BUILDER.comment("World scan interval in ticks. Gaze tracking still updates every client tick.")
                .defineInRange("scanInterval", 30, 10, 100);
        SNEAK_RADIUS_BONUS = BUILDER.comment("Additional scan radius while sneaking.")
                .defineInRange("sneakRadiusBonus", 5, 0, 16);
        SPRINT_RADIUS_PENALTY = BUILDER.comment("Radius reduction while sprinting.")
                .defineInRange("sprintRadiusPenalty", 8, 0, 20);
        BUILDER.pop();

        BUILDER.push("presentation");
        THOUGHTS_ENABLED = BUILDER.define("thoughtsEnabled", true);
        AUDIO_ENABLED = BUILDER.define("audioEnabled", true);
        THOUGHT_VIBRATION = BUILDER.define("criticalThoughtVibration", true);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private InstinctConfig() {
    }
}
