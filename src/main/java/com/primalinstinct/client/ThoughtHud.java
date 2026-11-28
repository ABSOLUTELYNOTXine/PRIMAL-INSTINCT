package com.primalinstinct.client;

import com.primalinstinct.PrimalInstinct;
import com.primalinstinct.config.InstinctConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PrimalInstinct.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ThoughtHud {
    private static final int APPEAR_TICKS = 12;
    private static final int HOLD_TICKS = 48;
    private static final int DISPERSE_TICKS = 24;

    private static String text = "";
    private static int startedAt;
    private static boolean critical;

    private ThoughtHud() {
    }

    public static void show(String thought, boolean isCritical, int tick) {
        text = thought == null ? "" : thought.trim();
        startedAt = tick;
        critical = isCritical;
    }

    public static void clear() {
        text = "";
    }

    @SubscribeEvent
    public static void onRender(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type() || text.isBlank()) {
            return;
        }
        if (!InstinctConfig.THOUGHTS_ENABLED.get()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui) {
            return;
        }

        int elapsed = ClientInstinctController.getTickCounter() - startedAt;
        if (elapsed >= APPEAR_TICKS + HOLD_TICKS + DISPERSE_TICKS) {
            text = "";
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int y = (int) (screenHeight * 0.70D);
        int totalWidth = minecraft.font.width(text);
        double cursorX = (screenWidth - totalWidth) / 2.0D;

        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            int charWidth = minecraft.font.width(String.valueOf(character));
            double localTime = elapsed - index * 0.28D;
            double appear = Mth.clamp(localTime / APPEAR_TICKS, 0.0D, 1.0D);
            double eased = easeOutBack(appear);

            double opacity = Math.min(1.0D, appear * 1.8D);
            double verticalOffset = (1.0D - eased) * 8.0D;

            if (elapsed > APPEAR_TICKS + HOLD_TICKS) {
                double disperse = Mth.clamp(
                        (elapsed - APPEAR_TICKS - HOLD_TICKS) / (double) DISPERSE_TICKS,
                        0.0D,
                        1.0D
                );
                opacity *= 1.0D - disperse;
                verticalOffset -= disperse * (10.0D + index * 0.35D);
                cursorX += Math.sin(elapsed * 0.13D + index * 0.7D) * disperse * 2.0D;
            }

            if (critical && InstinctConfig.THOUGHT_VIBRATION.get()
                    && elapsed > APPEAR_TICKS && elapsed < APPEAR_TICKS + HOLD_TICKS) {
                cursorX += Math.sin(elapsed * 1.9D + index * 0.6D) * 1.15D;
                verticalOffset += Math.sin(elapsed * 2.1D + index) * 0.75D;
            }

            int alpha = Mth.clamp((int) (opacity * 235.0D), 0, 235);
            if (alpha > 0 && localTime >= 0.0D) {
                int color = (alpha << 24) | (critical ? 0xFFF0DF : 0xE8E8E2);
                graphics.drawString(
                        minecraft.font,
                        String.valueOf(character),
                        (int) Math.round(cursorX),
                        y + (int) Math.round(verticalOffset),
                        color,
                        true
                );
            }
            cursorX += charWidth;
        }
    }

    private static double easeOutBack(double value) {
        double c1 = 1.70158D;
        double c3 = c1 + 1.0D;
        double shifted = value - 1.0D;
        return 1.0D + c3 * shifted * shifted * shifted + c1 * shifted * shifted;
    }
}
