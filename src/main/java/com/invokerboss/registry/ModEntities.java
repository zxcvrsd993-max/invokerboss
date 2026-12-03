package com.invokerboss.registry;

import com.invokerboss.entity.ChaosMeteorEntity;
import com.invokerboss.entity.DeafeningBlastEntity;
import com.invokerboss.entity.EmpEntity;
import com.invokerboss.entity.ForgeSpiritEntity;
import com.invokerboss.entity.IceWallEntity;
import com.invokerboss.entity.SpiritBoltEntity;
import com.invokerboss.entity.SunStrikeEntity;
import com.invokerboss.entity.TornadoEntity;
import com.invokerboss.util.Ids;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
	public static final EntityType<SunStrikeEntity> SUN_STRIKE = register("sun_strike",
			EntityType.Builder.of(SunStrikeEntity::new, MobCategory.MISC).sized(1f, 1f).noSave().noSummon().fireImmune()
					.clientTrackingRange(10).updateInterval(20));
	public static final EntityType<EmpEntity> EMP = register("emp",
			EntityType.Builder.of(EmpEntity::new, MobCategory.MISC).sized(1f, 1f).noSave().noSummon().fireImmune()
					.clientTrackingRange(10).updateInterval(20));
	public static final EntityType<TornadoEntity> TORNADO = register("tornado",
			EntityType.Builder.of(TornadoEntity::new, MobCategory.MISC).sized(1.6f, 3.2f).noSave().noSummon().fireImmune()
					.clientTrackingRange(10).updateInterval(1));
	public static final EntityType<ChaosMeteorEntity> CHAOS_METEOR = register("chaos_meteor",
			EntityType.Builder.of(ChaosMeteorEntity::new, MobCategory.MISC).sized(1.8f, 1.8f).noSave().noSummon().fireImmune()
					.clientTrackingRange(10).updateInterval(1));
	public static final EntityType<DeafeningBlastEntity> DEAFENING_BLAST = register("deafening_blast",
			EntityType.Builder.of(DeafeningBlastEntity::new, MobCategory.MISC).sized(1f, 1f).noSave().noSummon().fireImmune()
					.clientTrackingRange(10).updateInterval(1));
	public static final EntityType<IceWallEntity> ICE_WALL = register("ice_wall",
			EntityType.Builder.of(IceWallEntity::new, MobCategory.MISC).sized(1f, 2f).noSave().noSummon().fireImmune()
					.clientTrackingRange(10).updateInterval(20));
	public static final EntityType<ForgeSpiritEntity> FORGE_SPIRIT = register("forge_spirit",
			EntityType.Builder.of(ForgeSpiritEntity::new, MobCategory.MISC).sized(0.7f, 1.4f).noSave().fireImmune()
					.clientTrackingRange(8));
	public static final EntityType<SpiritBoltEntity> SPIRIT_BOLT = register("spirit_bolt",
			EntityType.Builder.<SpiritBoltEntity>of(SpiritBoltEntity::new, MobCategory.MISC).sized(0.3f, 0.3f).noSave().noSummon()
					.clientTrackingRange(6).updateInterval(5));

	private ModEntities() {}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(FORGE_SPIRIT, ForgeSpiritEntity.createAttributes());
	}
}
