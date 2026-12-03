package com.invokerboss.client.screen;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.balance.LevelSource;
import com.invokerboss.api.balance.ParamSet;
import com.invokerboss.api.balance.ParamValue;
import com.invokerboss.data.HeroData;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Turns balance tables into Dota-style tooltip lines: "Damage: 40 / 60 / [80] / 100" (current level highlighted). */
public final class AbilityText {
	private static final Set<String> HIDDEN = Set.of("mana_cost", "cooldown", "cooldown_per_orb_level", "cooldown_min");

	private AbilityText() {}

	public static String fmt(double v) {
		if (Math.abs(v - Math.rint(v)) < 1e-6) return String.valueOf((long) Math.rint(v));
		String s = String.format(Locale.ROOT, "%.2f", v);
		while (s.endsWith("0")) s = s.substring(0, s.length() - 1);
		return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
	}

	public static Component paramName(String key) {
		String lk = "param.invokerboss." + key;
		if (Language.getInstance().has(lk)) return Component.translatable(lk);
		String pretty = key.replace('_', ' ');
		return Component.literal(Character.toUpperCase(pretty.charAt(0)) + pretty.substring(1));
	}

	/** Color of the scaling source (orb ability color, hero level = gold). */
	public static int sourceColor(String source) {
		if (LevelSource.HERO_LEVEL.equals(source)) return 0xFFE8D27A;
		Identifier id = Identifier.tryParse(source);
		Ability a = id == null ? null : DotaRegistries.ABILITIES.getValue(id);
		return a == null ? 0xFFCCCCCC : a.color();
	}

	public static List<Component> statLines(Ability ability, HeroData data) {
		List<Component> out = new ArrayList<>();
		ParamSet params = ability.params(true);
		LevelSource levels = ability.levelSource(data);
		if (params.has("mana_cost")) {
			double mana = params.get("mana_cost", levels, 0);
			if (mana > 0) out.add(line(Component.translatable("param.invokerboss.mana_cost"), params.raw("mana_cost"), levels, 0xFF6FA8FF));
		}
		if (params.has("cooldown") && params.get("cooldown", levels, 0) > 0) {
			out.add(line(Component.translatable("param.invokerboss.cooldown"), params.raw("cooldown"), levels, 0xFFCCCCCC));
		}
		params.all().forEach((key, value) -> {
			if (HIDDEN.contains(key)) return;
			out.add(line(paramName(key), value, levels, sourceColor(value.source())));
		});
		return out;
	}

	/** Short "Name: current → next" lines for learnable rows. */
	public static List<Component> compactLines(Ability ability, HeroData data) {
		List<Component> out = new ArrayList<>();
		ParamSet params = ability.params(true);
		LevelSource levels = ability.levelSource(data);
		int lvl = data.abilityLevel(ability.id());
		params.all().forEach((key, value) -> {
			if (HIDDEN.contains(key)) return;
			int color = sourceColor(value.source());
			MutableComponent c = Component.empty().append(paramName(key).copy().withStyle(ChatFormatting.GRAY)).append(": ");
			c.append(Component.literal(lvl > 0 ? fmt(value.resolve(levels)) : "0").withStyle(Style.EMPTY.withColor(color)));
			if (lvl < ability.maxLevel()) {
				double next = value.resolve(src -> LevelSource.SELF.equals(src) ? lvl + 1 : levels.levelOf(src));
				c.append(Component.literal(" → " + fmt(next)).withStyle(ChatFormatting.DARK_GRAY));
			}
			out.add(c);
		});
		return out;
	}

	private static Component line(Component name, ParamValue value, LevelSource levels, int color) {
		MutableComponent c = Component.empty().append(name.copy().withStyle(ChatFormatting.GRAY)).append(": ");
		if (value instanceof ParamValue.Table t && t.values().length > 1) {
			int lvl = levels.levelOf(t.source());
			int cur = Math.max(0, Math.min(t.values().length - 1, lvl - 1));
			for (int i = 0; i < t.values().length; i++) {
				if (i > 0) c.append(Component.literal("/").withStyle(ChatFormatting.DARK_GRAY));
				boolean active = lvl > 0 && i == cur;
				c.append(Component.literal(fmt(t.values()[i])).withStyle(active
						? Style.EMPTY.withColor(color).withBold(true)
						: Style.EMPTY.withColor(0xFF707070)));
			}
		} else {
			c.append(Component.literal(fmt(value.resolve(levels))).withStyle(Style.EMPTY.withColor(color)));
		}
		return c;
	}
}
