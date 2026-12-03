package com.invokerboss.client.hud;

import com.invokerboss.data.HeroData;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

/** Hero-specific HUD part. Registered per hero id in {@link HudRegistry}. */
@FunctionalInterface
public interface HeroHud {
	/**
	 * @param right x of the right edge of the hero panel area
	 * @param bottom y of the bottom edge (above the shared resource bars)
	 */
	void extract(GuiGraphicsExtractor g, LocalPlayer player, HeroData data, long now, float partial, int right, int bottom);
}
