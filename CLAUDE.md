# Invoker Boss — notes for Claude

A Fabric mod for Minecraft 26.3. The player levels up a Dota 2–style hero; Invoker is the first hero. The code is
built so that more heroes, abilities and Dota items can be added later. The server makes every decision: the client
only sends key presses and displays the result.

The user-facing documentation (spells, config, how to add a hero, ability or item, replaceable assets) is in
`README.md` and is written in Russian. Keep it current when behaviour changes.

## Stack

All of these are pinned in `gradle.properties` and `build.gradle`. Don't upgrade them unless asked.

- Minecraft **26.3**. It ships unobfuscated, so code uses the official Mojang names and there is no mappings layer.
- **Java 25** is required. Gradle fails with "requires JVM 17" when it finds an older Java. On Windows, point
  `JAVA_HOME` at a JDK 25, or set `org.gradle.java.home` in `~/.gradle/gradle.properties`.
- Fabric Loader 0.20.1, Fabric API 0.168.0+26.3, Loom 1.19-SNAPSHOT (plugin id `net.fabricmc.fabric-loom`),
  Gradle 9.8.2 (wrapper).
- Source sets are split: `src/main` (common and server), `src/client` (client only), and `src/gametest` (client
  gametests, mod id `invokerboss-test`).

## Commands

```bash
./gradlew build                 # jar -> build/libs/invokerboss-<version>.jar
./gradlew runClient             # dev client
./gradlew runServer             # dev server (needs run/eula.txt with eula=true; run/ is gitignored)
./gradlew runClientGameTest     # automated tests in a real client: singleplayer + dedicated server + rejoin
```

On Windows, use `.\gradlew.bat`.

To run the gametests on a machine with no display (Linux CI or a container):

```bash
export SDL_VIDEO_FORCE_EGL=1   # the 26.3 renderer wants an sRGB framebuffer that Xvfb GLX does not offer
xvfb-run -a -s "-screen 0 1280x720x24 +extension GLX" ./gradlew runClientGameTest --no-daemon
```

- A run passes when it exits 0. A failure shows up as `AssertionError: Check failed: ...` in the output.
- Screenshots are saved to `build/run/clientGameTest/screenshots/`.

After every change of substance, run `./gradlew build`, then `runClientGameTest`. Also check that `runServer`
reaches "Done": this catches client-only classes leaking into `src/main`.

Two prebuilt artifacts are committed and must be kept in step with the code:

- **The mod jar.** `dist/invokerboss-0.1.0.jar` is a prebuilt jar for people who don't build. After rebuilding,
  copy `build/libs/*.jar` over it. It is force-added because jars are gitignored.
- **The placeholder assets.** No Dota assets are used; all assets are procedural placeholders. Regenerate them with
  `python3 tools/gen_textures.py` and `python3 tools/gen_sounds.py`. These need Pillow, numpy, and ffmpeg built
  with libvorbis.

## Layout (`com.invokerboss`)

- **`api/`**: the extensible API.
  - `ability/`:
    - `Ability`: id, cost, cooldown, per-level params, `cast` on the server.
    - `AbilityContext`, `CastResult`.
  - `hero/`:
    - `Hero`: its abilities, resources and key mapping.
    - `HeroKey`: the 6 hero keys.
  - `resource/`:
    - `ResourceType`.
    - `ResourcePool`: mana; regeneration is computed lazily from a timestamp.
  - `balance/`:
    - `ParamValue` / `ParamSet` (see Balance formats below).
    - A datapack reload listener plus sync to clients.
  - `item/`: `DotaItem` interface and registry stub. No items exist yet.
  - `DotaRegistries`: synced registries for abilities, heroes, resource types and Dota items.
- **`core/`**:
  - `HeroManager`: data access and the cast pipeline in `tryCast`. The pipeline checks, in order: unlocked, not
    stunned, cooldown, mana. Then it runs `cast`, charges the costs and fires `AbilityEvents.AFTER_CAST`.
  - `Progression`: XP, levels, skill points, hero switching.
  - `combat/`:
    - `CombatRules`: friendly fire and the player rules from config.
    - `SpellDamage`: the `invokerboss:spell` damage type.
    - `Targeting`: crosshair resolution on the server.
    - `StatusRules`: stun, disarm, cyclone and Ghost Walk breaking.
  - `fx/SpellFx`: a key → particles and sound table, played from the server.
- **`data/`**: `HeroData`, an immutable record stored in a Data Attachment. It is persistent, copied on death and
  synced only to its owner.
- **`hero/invoker/`**:
  - Core: `Orb`, `InvokerState` (orbs and slots, synced to all players so others can see the orbs), `InvokeRules`,
    `InvokeAbility`, `OrbAbility`, `InvokerSpell`, `InvokerSpells` (registration and recipes), `InvokerHero`
    (passives and keys).
  - `spell/`: the 10 spells and `TornadoLift`.
- **`entity/`**: spell entities (`SpellEntity` base) plus `ForgeSpiritEntity` (a mob with AI) and
  `SpiritBoltEntity`.
- **`effect/`**: custom status effects.
- **`block/`**: `TempBlocks` and `TemporaryBlock`, the Ice Wall blocks that are always restored.
- **`registry/`**: `ModEffects`, `ModBlocks`, `ModEntities`, `ModParticles`, `ModSounds`.
- **`network/`**, **`command/`** (`/invoker ...`), **`config/`** (`InvokerConfig` → `config/invokerboss.json`).
- **Client (`com.invokerboss.client`)**:
  - `hud/`: the panel, a per-hero HUD registry, `HudDraw` (icons and the radial cooldown).
  - `screen/HeroScreen`: the K screen.
  - `render/`:
    - `OrbRenderer`: level render events.
    - `fx/FxDraw`: procedural tubes, rings and spheres.
    - `spell/*`: entity renderers.
    - `spirit/`: Forge Spirit model and renderer.
  - `particle/`, `keybind/`, `config/ClientConfig`.

## Conventions and invariants

- **Server authority.** Never trust the client for targets, costs or unlocks. Packets are only key indices and
  learn requests, and they are validated on the server.
- **Attachments sync only on change.** Fabric attachments sync when `setAttached` sees `!Objects.equals(old, new)`.
  Keep attachment data as immutable records and always write a new instance (`HeroManager.update` and friends).
- **Balance numbers live in the datapack.** The location is `data/invokerboss/dota/{ability,hero}/*.json`. Read
  them with `ctx.param(...)`, `ctx.paramF(...)` and `ctx.paramTicks(...)`. Durations in JSON are seconds and damage
  is HP. Add a lang key `param.invokerboss.<key>` (en_us and ru_ru) for every new param, because the hero screen
  lists params.
- **Never break the world.** Only Ice Wall changes blocks, and only through `TempBlocks.place`, which places into
  air only. Its blocks are restored:
  - when they expire;
  - when their chunk unloads (written into the `LevelChunk` before it is saved);
  - when a chunk loads with leftovers (after a crash);
  - when the server stops.

  Don't put persistent flags on mobs. For example, Tornado repositions its targets every tick instead of setting
  NoGravity.
- **Spell entities** are `noSave()`.
- **Lang files.** Every user-visible string goes in both `assets/invokerboss/lang/en_us.json` and `ru_ru.json`.
- **Git.** Don't put model identifiers in commits or code.

## Minecraft 26.3 / Fabric API gotchas (check the sources rather than trusting memory)

- **Renames.** `ResourceLocation` is now `Identifier`. Entity type constants live in `EntityTypes` (for example
  `EntityTypes.ZOMBIE`). `Entity.hurtMarked` is now `needsSync`.
- **GUI.**
  - `GuiGraphicsExtractor` replaces `GuiGraphics`; `Screen.extractRenderState(...)` replaces `render`.
  - HUD elements use `HudElementRegistry`.
  - The current screen is `mc.gui.screen()` / `mc.gui.setScreen(...)`.
- **Entity rendering.**
  - The flow is `extractRenderState` → `submit(state, PoseStack, SubmitNodeCollector, CameraRenderState)`.
  - Use `submitCustomGeometry(pose, renderType, (pose, buffer) -> ...)` for procedural geometry.
  - `PoseStack.rotate(Quaternionfc)` replaces `mulPose`.
  - Render types live in `RenderTypes`; `entityTranslucentEmissive` is double-sided with no depth write.
- **Block render layer.** It comes from texture transparency or from `"force_translucent": true` in the block model
  JSON. There is no `BlockRenderLayerMap` call.
- **Key mappings.** `KeyMapping.Category.register(Identifier)`, and the key constants are SDL scancodes.
- **Chunk unload in tests.** The client gametest runner gives server ticks no spare time, so vanilla rarely drains
  its chunk unload queue there. Test unload and load handlers by invoking the `ServerChunkEvents` invokers directly.
- **Network access.** Mojang auth and services errors (`UnknownHostException`) in dev or test logs are harmless when
  offline.

## Balance formats (`ParamValue`)

```json
"cooldown": 18,
"damage_per_orb": [0.25, 0.5, 0.75],
"duration": {"scale": "invokerboss:quas", "values": [3, 4, 5]},
"damage": {"scale": "invokerboss:exort", "base": 4, "per_level": 2},
"mana_max": {"scale": "hero_level", "base": 300, "per_level": 40}
```

- A plain number is a constant.
- A bare array is a table indexed by the ability's own level.
- `scale` names what the level comes from: an ability id or `hero_level`.
- The linear form gives `base + per_level × (level − 1)`.
- Keys starting with `_` are comments.

## Ideas not done yet

- Dota items and a shop: only the `DotaItem` interface and registry exist.
- A second hero.
- Real art and sounds to replace the procedural placeholders.
