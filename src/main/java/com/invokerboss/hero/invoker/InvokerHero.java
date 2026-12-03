package com.invokerboss.hero.invoker;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.balance.ParamSet;
import com.invokerboss.api.hero.Hero;
import com.invokerboss.api.hero.HeroKey;
import com.invokerboss.api.resource.ResourceType;
import com.invokerboss.api.resource.ResourceTypes;
import com.invokerboss.core.HeroManager;
import com.invokerboss.data.HeroData;
import com.invokerboss.util.Ids;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class InvokerHero extends Hero {
	public static final Identifier ID = Ids.of("invoker");

	private static final Identifier WEX_SPEED = Ids.of("wex_move_speed");
	private static final Identifier WEX_ATTACK_SPEED = Ids.of("wex_attack_speed");
	private static final Identifier EXORT_DAMAGE = Ids.of("exort_damage");

	@Override
	public List<Ability> learnableAbilities() {
		return List.of(InvokerSpells.QUAS, InvokerSpells.WEX, InvokerSpells.EXORT);
	}

	@Override
	public List<Ability> allAbilities() {
		List<Ability> list = new ArrayList<>(learnableAbilities());
		list.add(InvokerSpells.INVOKE);
		list.addAll(InvokerSpells.all());
		return list;
	}

	@Override
	public List<ResourceType> resources() {
		return List.of(ResourceTypes.MANA);
	}

	// ---- state access ----

	public static InvokerState state(Player player) {
		InvokerState s = player.getAttached(InvokerAttachments.STATE);
		return s == null ? InvokerState.EMPTY : s;
	}

	public static void setState(ServerPlayer player, InvokerState state) {
		player.setAttached(InvokerAttachments.STATE, state);
	}

	public static void updateState(ServerPlayer player, UnaryOperator<InvokerState> op) {
		setState(player, op.apply(state(player)));
	}

	// ---- input ----

	@Override
	public void onKey(ServerPlayer player, HeroKey key) {
		switch (key) {
			case ABILITY_1 -> HeroManager.tryCast(player, InvokerSpells.QUAS);
			case ABILITY_2 -> HeroManager.tryCast(player, InvokerSpells.WEX);
			case ABILITY_3 -> HeroManager.tryCast(player, InvokerSpells.EXORT);
			case ABILITY_4 -> HeroManager.tryCast(player, InvokerSpells.INVOKE);
			case ABILITY_5 -> castSlot(player, 0);
			case ABILITY_6 -> castSlot(player, 1);
		}
	}

	private void castSlot(ServerPlayer player, int slot) {
		Identifier id = state(player).slot(slot);
		if (id == null) return;
		Ability ability = DotaRegistries.ABILITIES.getValue(id);
		if (ability != null) HeroManager.tryCast(player, ability);
	}

	// ---- passives ----

	@Override
	public void tick(ServerPlayer player, HeroData data) {
		InvokerState state = state(player);
		// Quas: HP regen per Quas orb
		int quas = state.count(Orb.QUAS);
		if (quas > 0 && player.isAlive() && player.getHealth() < player.getMaxHealth()) {
			float perOrb = InvokerSpells.QUAS.params(false).getFloat("hp_regen_per_orb", InvokerSpells.QUAS.levelSource(data), 0);
			if (perOrb > 0) player.heal(perOrb * quas / 20f);
		}
		if (player.tickCount % 10 == 0) applyAttributes(player, data, state);
	}

	@Override
	public void refresh(ServerPlayer player) {
		applyAttributes(player, HeroManager.get(player), state(player));
	}

	@Override
	public void cleanup(ServerPlayer player) {
		setState(player, InvokerState.EMPTY);
		remove(player, Attributes.MOVEMENT_SPEED, WEX_SPEED);
		remove(player, Attributes.ATTACK_SPEED, WEX_ATTACK_SPEED);
		remove(player, Attributes.ATTACK_DAMAGE, EXORT_DAMAGE);
	}

	private void applyAttributes(ServerPlayer player, HeroData data, InvokerState state) {
		ParamSet wex = InvokerSpells.WEX.params(false);
		ParamSet exort = InvokerSpells.EXORT.params(false);
		int w = state.count(Orb.WEX);
		int e = state.count(Orb.EXORT);
		set(player, Attributes.MOVEMENT_SPEED, WEX_SPEED,
				w * wex.get("move_speed_per_orb", InvokerSpells.WEX.levelSource(data), 0), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		set(player, Attributes.ATTACK_SPEED, WEX_ATTACK_SPEED,
				w * wex.get("attack_speed_per_orb", InvokerSpells.WEX.levelSource(data), 0), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		set(player, Attributes.ATTACK_DAMAGE, EXORT_DAMAGE,
				e * exort.get("damage_per_orb", InvokerSpells.EXORT.levelSource(data), 0), AttributeModifier.Operation.ADD_VALUE);
	}

	private static void set(ServerPlayer player, Holder<Attribute> attr, Identifier id, double amount, AttributeModifier.Operation op) {
		AttributeInstance inst = player.getAttribute(attr);
		if (inst == null) return;
		if (amount == 0) {
			inst.removeModifier(id);
			return;
		}
		AttributeModifier current = inst.getModifier(id);
		if (current == null || current.amount() != amount) {
			inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
		}
	}

	private static void remove(ServerPlayer player, Holder<Attribute> attr, Identifier id) {
		AttributeInstance inst = player.getAttribute(attr);
		if (inst != null) inst.removeModifier(id);
	}
}
