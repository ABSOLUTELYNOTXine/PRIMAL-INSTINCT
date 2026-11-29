package com.primalinstinct.client;

import com.primalinstinct.PrimalInstinct;
import com.primalinstinct.config.InstinctConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PrimalInstinct.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ThoughtHud {
    private static final int APPEAR_TICKS = 7;
    private static final int HOLD_TICKS = 88;
    private static final int DISPERSE_TICKS = 22;
    private static final ResourceLocation REACTION_TEXTURE =
            new ResourceLocation(PrimalInstinct.MOD_ID, "textures/gui/reactions/nope_reaction_strip.png");
    private static final int FRAME_SIZE = 96;
    private static final int FRAME_COUNT = 7;
    private static final int FRAME_TICKS = 5;
    private static final int REACTION_FADE_TICKS = 12;

    private static String text = "";
    private static int startedAt;
    private static Presentation presentation = Presentation.NORMAL;
    private static boolean rareReaction;

    private ThoughtHud() {
    }

    public enum Presentation {
        NORMAL,
        URGENT,
        ESCALATION
    }

    public static void show(String thought, Presentation level, int tick) {
        text = thought == null ? "" : thought.trim();
        startedAt = tick;
        presentation = level == null ? Presentation.NORMAL : level;
        rareReaction = false;
    }

    public static void showRare(String thought, int tick) {
        show(thought, Presentation.NORMAL, tick);
        rareReaction = true;
    }

    public static void clear() {
        text = "";
        rareReaction = false;
        presentation = Presentation.NORMAL;
    }

    @SubscribeEvent
    public static void onRender(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()
                || text.isBlank()
                || !InstinctConfig.THOUGHTS_ENABLED.get()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) {
            return;
        }

        int elapsed = ClientInstinctController.getTickCounter() - startedAt;
        if (elapsed >= APPEAR_TICKS + HOLD_TICKS + DISPERSE_TICKS) {
            clear();
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();

        if (rareReaction) {
            renderRare(graphics, screenWidth, screenHeight, elapsed);
        }

        double appear = Mth.clamp(elapsed / (double) APPEAR_TICKS, 0.0D, 1.0D);
        double settle = 1.0D - Math.pow(1.0D - appear, 3.0D);
        double alpha = Math.min(1.0D, appear * 1.5D);
        double yOffset = (1.0D - settle) * 4.0D;

        if (elapsed > APPEAR_TICKS + HOLD_TICKS) {
            double fade = Mth.clamp(
                    (elapsed - APPEAR_TICKS - HOLD_TICKS) / (double) DISPERSE_TICKS,
                    0.0D,
                    1.0D
            );
            alpha *= 1.0D - fade;
            yOffset -= fade * 4.0D;
        }

        double shakeX = tremor(elapsed, 17);
        double shakeY = tremor(elapsed, 41) * 0.36D;
        int textWidth = mc.font.width(text);
        double x = (screenWidth - textWidth) / 2.0D + shakeX;
        int y = (int) Math.round(screenHeight * 0.70D + yOffset + shakeY);
        int textColor = presentation == Presentation.NORMAL ? 0xEAE8E2 : 0xFFF0DD;
        int color = (Mth.clamp((int) (alpha * 235.0D), 0, 235) << 24) | textColor;

        if (alpha > 0.0D) {
            graphics.drawString(mc.font, text, (int) Math.round(x), y, color, true);
        }
    }

    private static double tremor(int elapsed, int salt) {
        if (presentation == Presentation.NORMAL || elapsed <= 0 || elapsed > 14) {
            return 0.0D;
        }

        double decay = Math.exp(-elapsed / (presentation == Presentation.ESCALATION ? 6.5D : 4.0D));
        double secondBeat = presentation == Presentation.ESCALATION
                ? 0.48D * Math.exp(-Math.pow((elapsed - 5.0D) / 1.6D, 2.0D))
                : 0.0D;
        double attack = Mth.clamp(elapsed / 2.0D, 0.0D, 1.0D);
        double amplitude = presentation == Presentation.ESCALATION ? 2.0D : 1.25D;
        return smoothNoise(elapsed, salt) * amplitude * (decay + secondBeat) * attack;
    }

    private static double smoothNoise(int tick, int salt) {
        int segment = tick / 2;
        double blend = (tick % 2) / 2.0D;
        blend = blend * blend * (3.0D - 2.0D * blend);
        double first = noiseValue(segment, salt);
        double second = noiseValue(segment + 1, salt);
        return first + (second - first) * blend;
    }

    private static double noiseValue(int tick, int salt) {
        long value = tick * 0x9E3779B97F4A7C15L + salt * 0x632BE59BD9B4E019L;
        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return ((value >>> 11) / (double) (1L << 53)) * 2.0D - 1.0D;
    }

    private static void renderRare(GuiGraphics graphics, int screenWidth, int screenHeight, int elapsed) {
        int animationTicks = FRAME_COUNT * FRAME_TICKS;
        if (elapsed >= animationTicks + REACTION_FADE_TICKS) {
            return;
        }

        if (elapsed < 2) {
            int flashAlpha = elapsed == 0 ? 34 : 14;
            graphics.fill(0, 0, screenWidth, screenHeight, (flashAlpha << 24) | 0xFFFFFF);
        }

        int frame = Math.min(FRAME_COUNT - 1, elapsed / FRAME_TICKS);
        double alpha = elapsed >= animationTicks
                ? 1.0D - Mth.clamp((elapsed - animationTicks) / (double) REACTION_FADE_TICKS, 0.0D, 1.0D)
                : 1.0D;
        double pop = elapsed < 4 ? 1.12D - 0.12D * (elapsed / 4.0D) : 1.0D;
        int size = (int) Math.round(126.0D * pop);
        int x = (screenWidth - size) / 2;
        int y = (int) (screenHeight * 0.34D) - (size - 126) / 2;

        graphics.setColor(1.0F, 1.0F, 1.0F, (float) alpha);
        graphics.blit(
                REACTION_TEXTURE,
                x,
                y,
                size,
                size,
                frame * FRAME_SIZE,
                0,
                FRAME_SIZE,
                FRAME_SIZE,
                FRAME_SIZE * FRAME_COUNT,
                FRAME_SIZE
        );
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
