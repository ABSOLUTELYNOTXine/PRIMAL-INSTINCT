package com.primalinstinct.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import java.util.List;

public final class InstinctConfig {
    private static final ForgeConfigSpec.Builder BUILDER=new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.IntValue BASE_RADIUS,SCAN_INTERVAL,SNEAK_RADIUS_BONUS,SPRINT_RADIUS_PENALTY;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ADDITIONAL_THREAT_ENTITY_TYPES,IGNORED_ENTITY_TYPES,
            UNDERGROUND_THREAT_ENTITY_TYPES,RARE_REACTION_ENTITY_TYPES;
    public static final ForgeConfigSpec.BooleanValue THOUGHTS_ENABLED,THOUGHT_VIBRATION;
    public static final ForgeConfigSpec SPEC;
    static {
        BUILDER.push("scanner");
        BASE_RADIUS=BUILDER.comment("Base surface-threat search radius in blocks.").defineInRange("baseRadius",50,16,64);
        SCAN_INTERVAL=BUILDER.comment("World scan interval. Known AABBs are tracked each client tick.").defineInRange("scanInterval",30,10,100);
        SNEAK_RADIUS_BONUS=BUILDER.comment("Additional scan radius while sneaking.").defineInRange("sneakRadiusBonus",5,0,16);
        SPRINT_RADIUS_PENALTY=BUILDER.comment("Radius reduction while sprinting.").defineInRange("sprintRadiusPenalty",8,0,20);
        BUILDER.pop();
        BUILDER.push("threatOverrides");
        ADDITIONAL_THREAT_ENTITY_TYPES=BUILDER.comment("Modded threat IDs that do not expose normal hostility.")
                .defineList("additionalThreatEntityTypes",List.of(),v->v instanceof String id&&ResourceLocation.tryParse(id)!=null);
        IGNORED_ENTITY_TYPES=BUILDER.comment("Entity IDs never to warn about.")
                .defineList("ignoredEntityTypes",List.of(),v->v instanceof String id&&ResourceLocation.tryParse(id)!=null);
        UNDERGROUND_THREAT_ENTITY_TYPES=BUILDER.comment("Explicit underground exceptions; ordinary cave mobs remain ignored.")
                .defineList("undergroundThreatEntityTypes",List.of("alexscaves:luxtructosaurus"),v->v instanceof String id&&ResourceLocation.tryParse(id)!=null);
        RARE_REACTION_ENTITY_TYPES=BUILDER.comment("Named IDs allowed to trigger rare reactions independently of size.")
                .defineList("rareReactionEntityTypes",List.of("alexscaves:luxtructosaurus"),v->v instanceof String id&&ResourceLocation.tryParse(id)!=null);
        BUILDER.pop();
        BUILDER.push("presentation");
        THOUGHTS_ENABLED=BUILDER.define("thoughtsEnabled",true);
        THOUGHT_VIBRATION=BUILDER.define("criticalThoughtVibration",true);
        BUILDER.pop();
        SPEC=BUILDER.build();
    }
    private InstinctConfig() {}
}
