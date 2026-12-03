package com.invokerboss.command;

import com.invokerboss.api.DotaRegistries;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.resources.Identifier;

import com.invokerboss.config.InvokerConfig;
import com.invokerboss.core.HeroManager;
import com.invokerboss.core.Progression;
import com.invokerboss.data.HeroData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * /invoker level set &lt;n&gt; [targets]
 * /invoker points add &lt;n&gt; [targets]
 * /invoker xp add &lt;n&gt; [targets]
 * /invoker reset [targets]
 * /invoker hero <hero id> [targets]
 * /invoker info [target]
 * /invoker reloadconfig
 */
public final class InvokerCommand {
	private InvokerCommand() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("invoker")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.then(Commands.literal("level").then(Commands.literal("set")
						.then(amount(1, "msg.invokerboss.cmd.level", Progression::setLevel))))
				.then(Commands.literal("points").then(Commands.literal("add")
						.then(amount(-1000, "msg.invokerboss.cmd.points", Progression::addPoints))))
				.then(Commands.literal("xp").then(Commands.literal("add")
						.then(amount(0, "msg.invokerboss.cmd.xp", Progression::addXp))))
				.then(Commands.literal("reset")
						.executes(c -> run(c, List.of(c.getSource().getPlayerOrException()), 0, "msg.invokerboss.cmd.reset", (p, n) -> Progression.reset(p)))
						.then(Commands.argument("targets", EntityArgument.players())
								.executes(c -> run(c, EntityArgument.getPlayers(c, "targets"), 0, "msg.invokerboss.cmd.reset", (p, n) -> Progression.reset(p)))))
				.then(Commands.literal("hero").then(Commands.argument("hero", IdentifierArgument.id())
						.suggests((c, b) -> SharedSuggestionProvider.suggestResource(DotaRegistries.HEROES.keySet(), b))
						.executes(c -> hero(c, List.of(c.getSource().getPlayerOrException())))
						.then(Commands.argument("targets", EntityArgument.players())
								.executes(c -> hero(c, EntityArgument.getPlayers(c, "targets"))))))
				.then(Commands.literal("info")
						.executes(c -> info(c, c.getSource().getPlayerOrException()))
						.then(Commands.argument("target", EntityArgument.player())
								.executes(c -> info(c, EntityArgument.getPlayer(c, "target")))))
				.then(Commands.literal("reloadconfig").executes(c -> {
					InvokerConfig.load();
					c.getSource().sendSuccess(() -> Component.translatable("msg.invokerboss.cmd.config"), true);
					return 1;
				})));
	}

	private static ArgumentBuilder<CommandSourceStack, ?> amount(int min, String msg, BiConsumer<ServerPlayer, Integer> action) {
		return Commands.argument("n", IntegerArgumentType.integer(min))
				.executes(c -> run(c, List.of(c.getSource().getPlayerOrException()), IntegerArgumentType.getInteger(c, "n"), msg, action))
				.then(Commands.argument("targets", EntityArgument.players())
						.executes(c -> run(c, EntityArgument.getPlayers(c, "targets"), IntegerArgumentType.getInteger(c, "n"), msg, action)));
	}

	private static int run(CommandContext<CommandSourceStack> c, Collection<ServerPlayer> targets, int n, String msg,
			BiConsumer<ServerPlayer, Integer> action) {
		for (ServerPlayer p : targets) {
			action.accept(p, n);
			c.getSource().sendSuccess(() -> Component.translatable(msg, p.getDisplayName(), n), true);
		}
		return targets.size();
	}

	private static int hero(CommandContext<CommandSourceStack> c, Collection<ServerPlayer> targets) {
		Identifier id = IdentifierArgument.getId(c, "hero");
		if (!DotaRegistries.HEROES.containsKey(id)) {
			c.getSource().sendFailure(Component.translatable("msg.invokerboss.cmd.no_hero", id.toString()));
			return 0;
		}
		for (ServerPlayer p : targets) {
			Progression.switchHero(p, id);
			c.getSource().sendSuccess(() -> Component.translatable("msg.invokerboss.cmd.hero", p.getDisplayName(),
					DotaRegistries.HEROES.getValue(id).displayName()), true);
		}
		return targets.size();
	}

	private static int info(CommandContext<CommandSourceStack> c, ServerPlayer p) throws CommandSyntaxException {
		HeroData d = HeroManager.get(p);
		c.getSource().sendSuccess(() -> Component.literal(p.getScoreboardName() + ": " + d.hero() + " lvl " + d.level()
				+ " xp " + d.xp() + " points " + d.skillPoints() + " abilities " + d.abilityLevels()), false);
		return 1;
	}
}
