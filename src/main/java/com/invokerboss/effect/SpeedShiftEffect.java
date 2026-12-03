package com.invokerboss.effect;

import com.invokerboss.util.Ids;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Movement-speed change in whole percent encoded in the amplifier: {@code fraction = sign * (amplifier - offset) / 100}.
 * Slow uses offset 0 / sign -1 (higher amplifier = stronger slow, so vanilla stacking keeps the strongest);
 * Ghost Walk uses offset 100 / sign +1 to express -30%..+30% from balance tables.
 */
public class SpeedShiftEffect extends SpellEffect {
	private final Identifier modifierId;
	private final int offset;
	private final int sign;

	public SpeedShiftEffect(MobEffectCategory category, int color, String id, int offset, int sign) {
		super(category, color);
		this.modifierId = Ids.of(id);
		this.offset = offset;
		this.sign = sign;
	}

	public int amplifierFor(double fraction) {
		return Math.max(0, Math.min(255, offset + sign * (int) Math.round(fraction * 100)));
	}

	@Override
	public void addAttributeModifiers(AttributeMap attributes, int amplifier) {
		super.addAttributeModifiers(attributes, amplifier);
		apply(attributes, Attributes.MOVEMENT_SPEED, sign * (amplifier - offset) / 100.0);
	}

	@Override
	public void removeAttributeModifiers(AttributeMap attributes) {
		super.removeAttributeModifiers(attributes);
		AttributeInstance inst = attributes.getInstance(Attributes.MOVEMENT_SPEED);
		if (inst != null) inst.removeModifier(modifierId);
	}

	private void apply(AttributeMap attributes, Holder<Attribute> attr, double amount) {
		AttributeInstance inst = attributes.getInstance(attr);
		if (inst == null) return;
		inst.removeModifier(modifierId);
		if (amount != 0) inst.addPermanentModifier(new AttributeModifier(modifierId, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	}
}
