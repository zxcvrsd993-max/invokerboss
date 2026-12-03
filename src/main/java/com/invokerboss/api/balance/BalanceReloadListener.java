package com.invokerboss.api.balance;

import com.google.gson.JsonElement;
import com.invokerboss.InvokerMod;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.profiling.ProfilerFiller;

/** Loads {@code data/<ns>/dota/ability/*.json} and {@code data/<ns>/dota/hero/*.json} into {@link Balance#SERVER}. */
public class BalanceReloadListener extends SimplePreparableReloadListener<BalanceReloadListener.Loaded> {
	private static final FileToIdConverter ABILITIES = FileToIdConverter.json("dota/ability");
	private static final FileToIdConverter HEROES = FileToIdConverter.json("dota/hero");

	public record Loaded(Map<Identifier, JsonElement> abilities, Map<Identifier, JsonElement> heroes) {}

	@Override
	protected Loaded prepare(ResourceManager manager, ProfilerFiller profiler) {
		return new Loaded(scan(manager, ABILITIES), scan(manager, HEROES));
	}

	@Override
	protected void apply(Loaded loaded, ResourceManager manager, ProfilerFiller profiler) {
		Balance.SERVER.load(loaded.abilities(), loaded.heroes());
	}

	private static Map<Identifier, JsonElement> scan(ResourceManager manager, FileToIdConverter lister) {
		Map<Identifier, JsonElement> out = new HashMap<>();
		lister.listMatchingResources(manager).forEach((file, resource) -> {
			Identifier id = lister.fileToId(file);
			try (Reader reader = resource.openAsReader()) {
				out.put(id, StrictJsonParser.parse(reader));
			} catch (Exception e) {
				InvokerMod.LOG.error("Couldn't read balance file {}", file, e);
			}
		});
		return out;
	}
}
