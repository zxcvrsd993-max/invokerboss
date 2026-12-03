package com.invokerboss.client.hero.invoker;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.hero.HeroKey;
import com.invokerboss.client.hud.HeroHud;
import com.invokerboss.client.hud.HudDraw;
import com.invokerboss.client.keybind.ModKeys;
import com.invokerboss.data.Cooldown;
import com.invokerboss.data.HeroData;
import com.invokerboss.hero.invoker.InvokerHero;
import com.invokerboss.hero.invoker.InvokerSpells;
import com.invokerboss.hero.invoker.InvokerState;
import com.invokerboss.hero.invoker.Orb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

/** Orb row + two invoked slots + Invoke button. */
public final class InvokerHud implements HeroHud {
	private static final int SLOT = 20;
	private static final int GAP = 3;
	private static final int ORB = 10;

	@Override
	public void extract(GuiGraphicsExtractor g, LocalPlayer player, HeroData data, long now, float partial, int right, int bottom) {
		Font font = Minecraft.getInstance().font;
		InvokerState state = InvokerHero.state(player);

		// bottom row: [slot1][slot2]  [invoke]
		int y = bottom - SLOT - 10; // room for key labels under the slots
		int invokeX = right - SLOT;
		int slot2X = invokeX - GAP * 3 - SLOT;
		int slot1X = slot2X - GAP - SLOT;
		drawAbility(g, font, data, now, partial, slot1X, y, state.slot(0), HeroKey.ABILITY_5);
		drawAbility(g, font, data, now, partial, slot2X, y, state.slot(1), HeroKey.ABILITY_6);
		drawAbility(g, font, data, now, partial, invokeX, y, InvokerSpells.INVOKE.id(), HeroKey.ABILITY_4);

		// orb row above
		int oy = y - ORB - 4;
		int ox = right - 3 * ORB - 2 * GAP;
		for (int i = 0; i < InvokerState.MAX_ORBS; i++) {
			int x = ox + i * (ORB + GAP);
			if (i < state.orbs().size()) {
				Orb orb = state.orbs().get(i);
				g.fill(x, oy, x + ORB, oy + ORB, orb.color());
				g.fill(x + 2, oy + 2, x + ORB - 2, oy + ORB - 2, HudDraw.brighten(orb.color()));
			} else {
				g.fill(x, oy, x + ORB, oy + ORB, 0x80202020);
			}
			g.outline(x - 1, oy - 1, ORB + 2, ORB + 2, 0xFF000000);
		}
	}

	private static void drawAbility(GuiGraphicsExtractor g, Font font, HeroData data, long now, float partial,
			int x, int y, Identifier id, HeroKey key) {
		HudDraw.panel(g, x, y, SLOT, SLOT);
		Ability ability = id == null ? null : DotaRegistries.ABILITIES.getValue(id);
		if (ability != null) {
			boolean unlocked = ability.isUnlocked(data);
			int color = unlocked ? ability.color() : 0xFF505050;
			g.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, HudDraw.darken(color, 0.55f));
			Cooldown cd = data.cooldown(id);
			boolean cooling = cd != null && cd.active(now);
			if (!cooling) g.centeredText(font, initials(ability.displayName().getString()), x + SLOT / 2, y + 6, 0xFFFFFFFF);
			if (cooling) {
				HudDraw.cooldownOverlay(g, x + 1, y + 1, SLOT - 2, cd.fraction(now, partial));
				float s = cd.remainingSeconds(now, partial);
				String t = s >= 10 ? String.valueOf((int) Math.ceil(s)) : String.format("%.1f", s);
				g.centeredText(font, t, x + SLOT / 2, y + 6, 0xFFFFE070);
			}
		}
		String keyName = ModKeys.HERO_KEYS.get(key).getTranslatedKeyMessage().getString();
		if (keyName.length() > 2) keyName = keyName.substring(0, 2);
		g.text(font, keyName, x + (SLOT - font.width(keyName)) / 2, y + SLOT + 2, 0xFFB0B0B0);
	}

	private static String initials(String name) {
		StringBuilder sb = new StringBuilder();
		for (String part : name.split(" ")) if (!part.isEmpty()) sb.append(Character.toUpperCase(part.charAt(0)));
		return sb.length() > 2 ? sb.substring(0, 2) : sb.toString();
	}
}
