package com.invokerboss;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.balance.BalanceReloadListener;
import com.invokerboss.api.item.DotaItems;
import com.invokerboss.api.resource.ResourceTypes;
import com.invokerboss.command.InvokerCommand;
import com.invokerboss.config.InvokerConfig;
import com.invokerboss.core.HeroManager;
import com.invokerboss.core.Progression;
import com.invokerboss.data.ModAttachments;
import com.invokerboss.hero.invoker.InvokerAttachments;
import com.invokerboss.hero.invoker.InvokerHero;
import com.invokerboss.hero.invoker.InvokerSpells;
import com.invokerboss.network.ModNetworking;
import com.invokerboss.util.Ids;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InvokerMod implements ModInitializer {
	public static final String MOD_ID = "invokerboss";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		DotaRegistries.init();
		ResourceTypes.init();
		ModAttachments.init();
		InvokerAttachments.init();
		com.invokerboss.registry.ModParticles.init();
		com.invokerboss.registry.ModSounds.init();
		com.invokerboss.registry.ModEffects.init();
		com.invokerboss.effect.EffectAttachments.init();
		com.invokerboss.registry.ModBlocks.init();
		com.invokerboss.registry.ModEntities.init();
		com.invokerboss.block.TempBlocks.init();
		com.invokerboss.core.combat.StatusRules.init();
		InvokerSpells.init();
		Registry.register(DotaRegistries.HEROES, InvokerHero.ID, new InvokerHero());
		DotaItems.init();
		ModNetworking.init();
		Progression.init();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> InvokerCommand.register(dispatcher));
		ServerLivingEntityEvents.AFTER_DEATH.register(Progression::onKill);
		ServerLifecycleEvents.SERVER_STARTING.register(server -> InvokerConfig.load());

		ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(Ids.of("balance"), new BalanceReloadListener());

		ServerTickEvents.END_SERVER_TICK.register(HeroManager::tick);
		ServerPlayerEvents.JOIN.register(player -> {
			ModNetworking.syncBalance(player);
			HeroManager.refresh(player);
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> HeroManager.refresh(newPlayer));
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				ModNetworking.syncBalance(player);
				HeroManager.refresh(player);
			}
		});
		LOG.info("Invoker Boss initialized");
	}
}
