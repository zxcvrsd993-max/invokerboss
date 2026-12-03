package com.invokerboss.client.screen;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.hero.Hero;
import com.invokerboss.client.hud.HudDraw;
import com.invokerboss.core.HeroManager;
import com.invokerboss.core.Progression;
import com.invokerboss.data.HeroData;
import com.invokerboss.hero.invoker.InvokerSpell;
import com.invokerboss.hero.invoker.Orb;
import com.invokerboss.network.LearnAbilityPayload;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Dota-style hero screen (default key K): level/XP, skill points, learnable abilities with "+" buttons
 * and the hero's full ability list with live numbers from the server's balance tables.
 */
public class HeroScreen extends Screen {
	private static final int W = 380;
	private static final int H = 236;
	private static final int ROW = 38;
	private static final int TILE = 24;

	private final List<Button> learnButtons = new ArrayList<>();
	private @Nullable Ability selected;
	private int left;
	private int top;

	public HeroScreen() {
		super(Component.translatable("screen.invokerboss.hero"));
	}

	private @Nullable HeroData data() {
		return minecraft.player == null ? null : HeroManager.getSynced(minecraft.player);
	}

	private @Nullable Hero hero() {
		HeroData d = data();
		return d == null ? null : DotaRegistries.HEROES.getValue(d.hero());
	}

	@Override
	protected void init() {
		left = (width - W) / 2;
		top = (height - H) / 2;
		learnButtons.clear();
		Hero hero = hero();
		if (hero == null) return;
		List<Ability> learnable = hero.learnableAbilities();
		for (int i = 0; i < learnable.size(); i++) {
			Ability a = learnable.get(i);
			int y = top + 34 + i * ROW;
			Button b = Button.builder(Component.literal("+"), btn -> learn(a))
					.bounds(left + 160, y + 2, 14, 14)
					.tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("screen.invokerboss.learn", a.displayName())))
					.build();
			learnButtons.add(addRenderableWidget(b));
		}
		if (selected == null) {
			List<Ability> all = spells(hero);
			selected = all.isEmpty() ? learnable.getFirst() : all.getFirst();
		}
		updateButtons();
	}

	private static List<Ability> spells(Hero hero) {
		List<Ability> out = new ArrayList<>(hero.allAbilities());
		out.removeAll(hero.learnableAbilities());
		return out;
	}

	private void learn(Ability ability) {
		if (ClientPlayNetworking.canSend(LearnAbilityPayload.TYPE)) {
			ClientPlayNetworking.send(new LearnAbilityPayload(ability.id()));
		}
	}

	private void updateButtons() {
		HeroData d = data();
		Hero hero = hero();
		if (d == null || hero == null) return;
		List<Ability> learnable = hero.learnableAbilities();
		for (int i = 0; i < learnButtons.size() && i < learnable.size(); i++) {
			Ability a = learnable.get(i);
			learnButtons.get(i).active = d.skillPoints() > 0 && hero.canLearn(d, a);
		}
	}

	@Override
	public void tick() {
		updateButtons();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		Hero hero = hero();
		if (hero != null && event.button() == 0) {
			Ability hit = abilityAt(hero, event.x(), event.y());
			if (hit != null) {
				selected = hit;
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	private @Nullable Ability abilityAt(Hero hero, double mx, double my) {
		List<Ability> learnable = hero.learnableAbilities();
		for (int i = 0; i < learnable.size(); i++) {
			int y = top + 34 + i * ROW;
			if (mx >= left + 8 && mx < left + 156 && my >= y && my < y + ROW - 4) return learnable.get(i);
		}
		List<Ability> spells = spells(hero);
		for (int i = 0; i < spells.size(); i++) {
			int x = tileX(i), y = tileY(i);
			if (mx >= x && mx < x + TILE && my >= y && my < y + TILE) return spells.get(i);
		}
		return null;
	}

	private int tileX(int i) { return left + 190 + (i % 6) * (TILE + 4); }
	private int tileY(int i) { return top + 34 + (i / 6) * (TILE + 4); }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		HeroData d = data();
		Hero hero = hero();
		HudDraw.panel(g, left, top, W, H);
		if (d == null || hero == null) {
			g.centeredText(font, Component.translatable("screen.invokerboss.no_data"), width / 2, top + H / 2, 0xFFFFFFFF);
			super.extractRenderState(g, mouseX, mouseY, partial);
			return;
		}
		// header
		g.text(font, hero.displayName().copy().append("  ").append(Component.translatable("screen.invokerboss.level", d.level())),
				left + 8, top + 7, 0xFFE8D27A);
		int maxLevel = Progression.maxLevel(hero);
		int need = Progression.xpToNext(hero, d, true);
		boolean maxed = d.level() >= maxLevel;
		HudDraw.bar(g, left + 8, top + 19, 170, 5, maxed ? 1f : d.xp() / (float) need, 0xFF8E6CFF);
		Component xp = maxed ? Component.translatable("screen.invokerboss.max_level")
				: Component.translatable("screen.invokerboss.xp", d.xp(), need);
		g.text(font, xp, left + 184 - font.width(xp) - 6, top + 7, 0xFFB8B0E0);
		Component pts = Component.translatable("screen.invokerboss.points", d.skillPoints());
		g.text(font, pts, left + W - 8 - font.width(pts), top + 7, d.skillPoints() > 0 ? 0xFF7CFF7C : 0xFF909090);

		// learnable rows
		List<Ability> learnable = hero.learnableAbilities();
		for (int i = 0; i < learnable.size(); i++) {
			Ability a = learnable.get(i);
			int y = top + 34 + i * ROW;
			boolean sel = a == selected;
			g.fill(left + 6, y - 2, left + 178, y + ROW - 6, sel ? 0x40FFFFFF : 0x20000000);
			g.fill(left + 8, y, left + 26, y + 18, a.color());
			g.fill(left + 10, y + 2, left + 24, y + 16, HudDraw.brighten(a.color()));
			g.text(font, a.displayName(), left + 30, y, 0xFFFFFFFF);
			int lvl = d.abilityLevel(a.id());
			for (int p = 0; p < a.maxLevel(); p++) {
				int px = left + 30 + p * 10;
				g.fill(px, y + 11, px + 8, y + 17, p < lvl ? a.color() : 0xFF2A2E34);
				g.outline(px - 1, y + 10, 10, 8, 0xFF000000);
			}
			List<Component> stats = AbilityText.compactLines(a, d);
			if (!stats.isEmpty()) g.text(font, stats.getFirst(), left + 30, y + 21, 0xFFFFFFFF);
		}

		// spell grid
		List<Ability> spells = spells(hero);
		g.text(font, Component.translatable("screen.invokerboss.spells"), left + 190, top + 22, 0xFFB8C0CC);
		for (int i = 0; i < spells.size(); i++) {
			Ability a = spells.get(i);
			int x = tileX(i), y = tileY(i);
			boolean unlocked = a.isUnlocked(d);
			int color = unlocked ? a.color() : 0xFF404040;
			g.fill(x, y, x + TILE, y + TILE, HudDraw.darken(color, 0.6f));
			g.outline(x, y, TILE, TILE, a == selected ? 0xFFFFFFFF : 0xFF000000);
			if (a instanceof InvokerSpell spell) {
				int ox = x + 3;
				for (Orb orb : Orb.values()) {
					for (int n = 0; n < spell.count(orb); n++) {
						g.fill(ox, y + TILE - 6, ox + 5, y + TILE - 2, orb.color());
						ox += 6;
					}
				}
			}
			String ini = initials(a.displayName().getString());
			g.centeredText(font, ini, x + TILE / 2, y + 5, unlocked ? 0xFFFFFFFF : 0xFF808080);
		}

		// details
		if (selected != null) drawDetails(g, d, selected, left + 190, top + 34 + 2 * (TILE + 4) + 2, W - 198);

		super.extractRenderState(g, mouseX, mouseY, partial);
	}

	private void drawDetails(GuiGraphicsExtractor g, HeroData d, Ability a, int x, int y, int w) {
		g.fill(x - 2, y - 2, x + w, top + H - 6, 0x30000000);
		g.text(font, a.displayName(), x, y, a.color());
		if (a instanceof InvokerSpell spell) {
			String recipe = spell.recipe();
			g.text(font, recipe, x + w - font.width(recipe) - 4, y, 0xFFB8C0CC);
			if (!spell.isUnlocked(d)) {
				y += 10;
				g.text(font, Component.translatable("screen.invokerboss.requires_orbs"), x, y, 0xFFFF6060);
			}
		}
		y += 12;
		y = g.textWithWordWrap(font, a.description(), x, y, w - 4, 0xFFD0D0D0) + 2;
		for (Component line : AbilityText.statLines(a, d)) {
			if (y > top + H - 14) break;
			y = g.textWithWordWrap(font, line, x, y, w - 4, 0xFFFFFFFF);
		}
	}

	private static String initials(String name) {
		StringBuilder sb = new StringBuilder();
		for (String part : name.replace(".", "").split(" ")) if (!part.isEmpty()) sb.append(Character.toUpperCase(part.charAt(0)));
		return sb.length() > 2 ? sb.substring(0, 2) : sb.toString();
	}
}
