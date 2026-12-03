package com.invokerboss.entity;

import com.invokerboss.core.HeroSummon;
import com.invokerboss.core.combat.CombatRules;
import com.invokerboss.core.fx.SpellFx;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Forge Spirit: a fiery summon that follows its hero and shoots fire bolts at the hero's targets
 * (whatever the hero attacks or is attacked by, then nearby hostiles that target the hero).
 */
public class ForgeSpiritEntity extends PathfinderMob implements RangedAttackMob, HeroSummon {
	private @Nullable EntityReference<LivingEntity> owner;
	private int lifeTicks = 600;
	private float boltDamage = 3;
	private int attackInterval = 25;
	private float attackRange = 12;

	public ForgeSpiritEntity(EntityType<? extends ForgeSpiritEntity> type, Level level) {
		super(type, level);
		this.xpReward = 0;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 12)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.FOLLOW_RANGE, 24)
				.add(Attributes.ARMOR, 2);
	}

	/** Applies the summon's stats from the balance tables at cast time. */
	public void configure(LivingEntity owner, float health, float armor, float damage, float range, int interval, int life) {
		this.owner = EntityReference.of(owner);
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
		this.setHealth(health);
		this.getAttribute(Attributes.ARMOR).setBaseValue(armor);
		this.boltDamage = damage;
		this.attackRange = range;
		this.attackInterval = interval;
		this.lifeTicks = life;
		this.goalSelector.removeAllGoals(g -> g instanceof RangedAttackGoal);
		this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.15, interval, range));
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(2, new RangedAttackGoal(this, 1.15, attackInterval, attackRange));
		goalSelector.addGoal(3, new FollowSummonerGoal());
		goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8));
		goalSelector.addGoal(6, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new SummonerTargetGoal());
	}

	@Override
	public @Nullable LivingEntity summoner() {
		return EntityReference.getLivingEntity(owner, level());
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return super.canAttack(target) && CombatRules.canHarm(this, target);
	}

	@Override
	public void performRangedAttack(LivingEntity target, float power) {
		SpiritBoltEntity bolt = SpiritBoltEntity.create(level(), this, boltDamage);
		Vec3 from = position().add(0, getBbHeight() * 0.6, 0);
		Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0);
		bolt.setPos(from);
		Vec3 d = to.subtract(from);
		bolt.shoot(d.x, d.y, d.z, 1.2f, 1.0f);
		level().addFreshEntity(bolt);
		if (level() instanceof ServerLevel sl) SpellFx.play(sl, from, "forge_spirit_attack");
	}

	@Override
	public void tick() {
		super.tick();
		if (level() instanceof ServerLevel sl) {
			LivingEntity o = summoner();
			if (--lifeTicks <= 0 || o == null || !o.isAlive() || o.level() != level()) {
				SpellFx.play(sl, position().add(0, 0.6, 0), "forge_spirit_expire");
				discard();
			}
		}
	}

	@Override
	protected int getBaseExperienceReward(ServerLevel level) {
		return 0;
	}

	@Override
	public boolean shouldDropExperience() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	public int lifeTicks() {
		return lifeTicks;
	}

	private final class FollowSummonerGoal extends Goal {
		FollowSummonerGoal() {
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			LivingEntity o = summoner();
			return o != null && getTarget() == null && distanceToSqr(o) > 36;
		}

		@Override
		public void tick() {
			LivingEntity o = summoner();
			if (o == null) return;
			if (distanceToSqr(o) > 24 * 24) {
				teleportTo(o.getX() + random.nextInt(3) - 1, o.getY(), o.getZ() + random.nextInt(3) - 1);
			} else {
				getNavigation().moveTo(o, 1.2);
			}
		}
	}

	private final class SummonerTargetGoal extends Goal {
		private int cooldown;

		SummonerTargetGoal() {
			setFlags(EnumSet.of(Flag.TARGET));
		}

		@Override
		public boolean canUse() {
			if (--cooldown > 0) return false;
			cooldown = 10;
			LivingEntity pick = pickTarget();
			if (pick != null && pick != getTarget()) {
				setTarget(pick);
				return true;
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			return false;
		}

		private @Nullable LivingEntity pickTarget() {
			LivingEntity o = summoner();
			if (o == null) return null;
			LivingEntity current = getTarget();
			if (current != null && current.isAlive() && CombatRules.canHarm(ForgeSpiritEntity.this, current)) {
				// keep, unless the hero picked a new fight
				LivingEntity heroTarget = recentHeroTarget(o);
				return heroTarget != null ? heroTarget : current;
			}
			LivingEntity heroTarget = recentHeroTarget(o);
			if (heroTarget != null) return heroTarget;
			LivingEntity attacker = o.getLastHurtByMob();
			if (attacker != null && attacker.isAlive() && CombatRules.canHarm(ForgeSpiritEntity.this, attacker)) return attacker;
			List<Mob> threats = level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(16),
					m -> m.getTarget() == o && CombatRules.canHarm(ForgeSpiritEntity.this, m));
			return threats.isEmpty() ? null : threats.getFirst();
		}

		private @Nullable LivingEntity recentHeroTarget(LivingEntity o) {
			LivingEntity t = o.getLastHurtMob();
			if (t != null && t.isAlive() && o.tickCount - o.getLastHurtMobTimestamp() < 100
					&& CombatRules.canHarm(ForgeSpiritEntity.this, t)) return t;
			return null;
		}
	}

}
