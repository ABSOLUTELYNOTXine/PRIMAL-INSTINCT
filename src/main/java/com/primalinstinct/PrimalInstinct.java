package com.primalinstinct;

import com.primalinstinct.config.InstinctConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(PrimalInstinct.MOD_ID)
public final class PrimalInstinct {
    public static final String MOD_ID = "primal_instinct";

    public PrimalInstinct() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, InstinctConfig.SPEC);
    }
}
