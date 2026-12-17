package lizard_core.client.tweaks;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;

import java.util.List;

public final class Tips {
    private Tips() {}

    private static final List<String> KEYS = List.of(
        "block.minecraft.bed.occupied",
        "block.minecraft.bed.no_sleep",
        "block.minecraft.bed.not_safe",
        "block.minecraft.bed.obstructed",
        "block.minecraft.bed.too_far_away",
        "block.minecraft.set_spawn",
        "block.minecraft.spawn.not_valid",
        "sleep.not_possible");
    private static final long SHOW_MILLIS = 10_000L;
    private static final long FORGET_MILLIS = 2_000L;
    private static final int MARGIN = 8;
    private static final int MAX_WIDTH = 240;
    private static final RandomSource RANDOM = RandomSource.create();

    private static int current = -1;
    private static long shownSince;
    private static long lastSeen;
    private static int renderedTop = -1;

    private static Component current() {
        long now = Util.getMillis();
        if (current < 0 || now - lastSeen > FORGET_MILLIS || now - shownSince > SHOW_MILLIS) {
            int next = RANDOM.nextInt(KEYS.size());
            if (next == current) next = (next + 1) % KEYS.size();
            current = next;
            shownSince = now;
        }
        lastSeen = now;
        return Component.translatable(KEYS.get(current));
    }

    public static void render(GuiGraphics graphics, Font font, int bottom, int maxWidth) {
        List<FormattedCharSequence> lines = font.split(current(), Math.min(MAX_WIDTH, maxWidth));
        int y = bottom - lines.size() * font.lineHeight;
        renderedTop = y - font.lineHeight - 2;
        graphics.drawString(font, Component.translatable("gui.lizard_core.tip").withStyle(ChatFormatting.YELLOW, ChatFormatting.UNDERLINE), MARGIN, renderedTop, 0xFFFFFF);
        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, MARGIN, y, 0xE0E0E0);
            y += font.lineHeight;
        }
    }

    public static int renderedTop() {
        return renderedTop;
    }
}
