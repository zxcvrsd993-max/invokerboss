package com.invokerboss.client.hud;

import com.invokerboss.api.ability.Ability;
import net.minecraft.client.renderer.RenderPipelines;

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

	/** Ability icon scaled into a size x size box; greyed out when {@code dim}. */
	public static void icon(GuiGraphicsExtractor g, Ability ability, int x, int y, int size, boolean dim) {
		g.blit(RenderPipelines.GUI_TEXTURED, ability.icon(), x, y, 0, 0, size, size, 32, 32, 32, 32, dim ? 0xFF5A5A5A : 0xFFFFFFFF);
	}

	/**
	 * Dota-style radial cooldown: a dark wedge covering the remaining {@code fraction} of the square, shrinking
	 * clockwise from 12 o'clock. Drawn as vertical runs per pixel column.
	 */
	public static void cooldownOverlay(GuiGraphicsExtractor g, int x, int y, int size, float fraction) {
		if (fraction <= 0) return;
		if (fraction >= 0.999f) {
			g.fill(x, y, x + size, y + size, 0xB0000000);
			return;
		}
		double start = (1 - fraction) * Math.PI * 2; // covered angles: [start, 2pi)
		double c = size / 2.0;
		for (int px = 0; px < size; px++) {
			int runStart = -1;
			for (int py = 0; py <= size; py++) {
				boolean covered = false;
				if (py < size) {
					double dx = px + 0.5 - c, dy = py + 0.5 - c;
					double a = Math.atan2(dx, -dy);
					if (a < 0) a += Math.PI * 2;
					covered = a >= start;
				}
				if (covered && runStart < 0) runStart = py;
				if (!covered && runStart >= 0) {
					g.fill(x + px, y + runStart, x + px + 1, y + py, 0xB0000000);
					runStart = -1;
				}
			}
		}
		// sweep edge
		double ex = Math.sin(start), ey = -Math.cos(start);
		for (int i = 0; i < size / 2; i++) {
			int px = (int) Math.floor(c + ex * i), py = (int) Math.floor(c + ey * i);
			g.fill(x + px, y + py, x + px + 1, y + py + 1, 0x60FFFFFF);
		}
	}
}
