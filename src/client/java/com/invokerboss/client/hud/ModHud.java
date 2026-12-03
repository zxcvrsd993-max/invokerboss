package com.invokerboss.client.hud;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.hero.Hero;
import com.invokerboss.api.resource.ResourcePool;
import com.invokerboss.api.resource.ResourceType;
import com.invokerboss.core.HeroManager;
import com.invokerboss.data.HeroData;
import com.invokerboss.util.Ids;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

/** Dota-style panel in the bottom-right corner: hero-specific part + resource bars. */
public final class ModHud {
	public static final int MARGIN = 4;
	public static final int MAX_WIDTH = 132;
	public static final int MIN_WIDTH = 90;

	private ModHud() {}

	public static void init() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Ids.of("hero_panel"), ModHud::extract);
	}

	private static void extract(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || player.isSpectator()) return;
		if (!com.invokerboss.client.config.ClientConfig.get().showHud) return;
		HeroData data = HeroManager.getSynced(player);
		if (data == null) return;
		Hero hero = DotaRegistries.HEROES.getValue(data.hero());
		if (hero == null) return;

		long now = mc.level.getGameTime();
		float partial = delta.getGameTimeDeltaPartialTick(false);
		Font font = mc.font;
		int right = g.guiWidth() - MARGIN;
		int bottom = g.guiHeight() - MARGIN;
		// stay clear of the centered 182px hotbar
		int width = Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, (g.guiWidth() - 182) / 2 - 2 * MARGIN));
		int x = right - width;

		// resource bars (bottom)
		int barH = 7;
		int y = bottom;
		for (int i = hero.resources().size() - 1; i >= 0; i--) {
			ResourceType type = hero.resources().get(i);
			ResourcePool pool = data.resource(type);
			y -= barH + 3;
			float cur = pool.current(now, partial);
			HudDraw.bar(g, x, y, width, barH, pool.max() <= 0 ? 0 : cur / pool.max(), type.color());
			String label = (int) cur + " / " + (int) pool.max();
			g.centeredText(font, label, x + width / 2, y, 0xFFFFFFFF);
			String regen = String.format("+%.1f", pool.regenPerSecond());
			g.text(font, regen, x + width - font.width(regen) - 2, y, 0xFFB0D0FF);
		}
		// level line
		y -= 11;
		g.text(font, hero.displayName().getString() + "  Lv " + data.level(), x, y, 0xFFE8D27A);
		if (data.skillPoints() > 0) {
			String pts = "+" + data.skillPoints();
			g.text(font, pts, right - font.width(pts), y, 0xFF7CFF7C);
		}

		HeroHud hud = HudRegistry.get(data.hero());
		if (hud != null) hud.extract(g, player, data, now, partial, right, y - 3);
	}
}
