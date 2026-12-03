package com.invokerboss.client;

import com.invokerboss.api.hero.HeroKey;
import com.invokerboss.client.hero.invoker.InvokerHud;
import com.invokerboss.client.hud.HudRegistry;
import com.invokerboss.client.hud.ModHud;
import com.invokerboss.client.keybind.ModKeys;
import com.invokerboss.client.network.ClientNetworking;
import com.invokerboss.client.screen.HeroScreen;
import com.invokerboss.hero.invoker.InvokerHero;
import com.invokerboss.network.HeroKeyPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class InvokerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		com.invokerboss.client.config.ClientConfig.load();
		ModKeys.init();
		ClientNetworking.init();
		ModHud.init();
		com.invokerboss.client.render.ModRenderers.init();
		com.invokerboss.client.particle.SpellParticle.register();
		HudRegistry.register(InvokerHero.ID, new InvokerHud());
		ClientTickEvents.END_CLIENT_TICK.register(InvokerClient::tick);
	}

	private static void tick(Minecraft mc) {
		if (mc.player == null || mc.getConnection() == null) return;
		for (var entry : ModKeys.HERO_KEYS.entrySet()) {
			KeyMapping mapping = entry.getValue();
			while (mapping.consumeClick()) {
				if (mc.gui.screen() == null && ClientPlayNetworking.canSend(HeroKeyPayload.TYPE)) {
					ClientPlayNetworking.send(new HeroKeyPayload(entry.getKey().ordinal()));
				}
			}
		}
		while (ModKeys.HERO_SCREEN.consumeClick()) {
			if (mc.gui.screen() == null) mc.gui.setScreen(new HeroScreen());
		}
	}
}
