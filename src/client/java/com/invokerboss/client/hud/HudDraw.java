package com.invokerboss.client.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Small drawing helpers shared by HUD and screens. */
public final class HudDraw {
	private HudDraw() {}

	public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fill(x, y, x + w, y + h, 0xC0101418);
		g.outline(x, y, w, h, 0xFF3A4048);
	}

	public static void bar(GuiGraphicsExtractor g, int x, int y, int w, int h, float fraction, int color) {
		g.fill(x, y, x + w, y + h, 0xFF05080C);
		int fw = Math.round(w * Math.max(0, Math.min(1, fraction)));
		g.fillGradient(x, y, x + fw, y + h, brighten(color), color);
		g.outline(x - 1, y - 1, w + 2, h + 2, 0xFF000000);
	}

	public static int brighten(int argb) {
		int a = argb >>> 24, r = (argb >> 16) & 0xFF, gr = (argb >> 8) & 0xFF, b = argb & 0xFF;
		r = Math.min(255, r + 60); gr = Math.min(255, gr + 60); b = Math.min(255, b + 60);
		return a << 24 | r << 16 | gr << 8 | b;
	}

	public static int darken(int argb, float f) {
		int a = argb >>> 24, r = (argb >> 16) & 0xFF, gr = (argb >> 8) & 0xFF, b = argb & 0xFF;
		return a << 24 | (int) (r * f) << 16 | (int) (gr * f) << 8 | (int) (b * f);
	}

	/** Dark overlay from the top covering {@code fraction} of the square (vertical cooldown sweep). */
	public static void cooldownOverlay(GuiGraphicsExtractor g, int x, int y, int size, float fraction) {
		if (fraction <= 0) return;
		int h = Math.round(size * fraction);
		g.fill(x, y + size - h, x + size, y + size, 0xB0000000);
	}
}
