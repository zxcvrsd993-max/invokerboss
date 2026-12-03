package com.invokerboss.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.invokerboss.InvokerMod;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Client-only preferences ({@code config/invokerboss-client.json}), read once at startup. */
public final class ClientConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static ClientConfig instance = new ClientConfig();

	/** Show the hero panel (orbs, spell slots, mana) above the hotbar. */
	public boolean showHud = true;
	/** Render orbs circling heroes in the world. */
	public boolean showOrbs = true;
	/** Also render your own orbs in first person (they float above the camera). */
	public boolean showOwnOrbsInFirstPerson = false;

	public static ClientConfig get() {
		return instance;
	}

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(InvokerMod.MOD_ID + "-client.json");
		ClientConfig cfg = new ClientConfig();
		if (Files.exists(path)) {
			try (Reader r = Files.newBufferedReader(path)) {
				ClientConfig read = GSON.fromJson(r, ClientConfig.class);
				if (read != null) cfg = read;
			} catch (Exception e) {
				InvokerMod.LOG.error("Failed to read {}, using defaults", path, e);
			}
		}
		instance = cfg;
		try {
			Files.createDirectories(path.getParent());
			try (Writer w = Files.newBufferedWriter(path)) {
				GSON.toJson(cfg, w);
			}
		} catch (Exception e) {
			InvokerMod.LOG.warn("Failed to write {}", path, e);
		}
	}
}
