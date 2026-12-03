package com.invokerboss.client.particle;

import com.invokerboss.registry.ModParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** Glowing, fading spell particle; one behaviour preset per particle type. */
public class SpellParticle extends SingleQuadParticle {
	/** Look and motion preset. */
	public record Style(float r, float g, float b, float size, int life, float gravity, float drag, float spin) {}

	private final SpriteSet sprites;
	private final float spin;
	private final float startAlpha;

	protected SpellParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites, Style style) {
		super(level, x, y, z, sprites.first());
		this.sprites = sprites;
		this.xd = xd + (random.nextFloat() - 0.5f) * 0.02f;
		this.yd = yd + (random.nextFloat() - 0.5f) * 0.02f;
		this.zd = zd + (random.nextFloat() - 0.5f) * 0.02f;
		this.gravity = style.gravity();
		this.friction = style.drag();
		this.quadSize = style.size() * (0.7f + random.nextFloat() * 0.6f);
		this.lifetime = (int) (style.life() * (0.7f + random.nextFloat() * 0.6f));
		this.spin = style.spin() * (random.nextBoolean() ? 1 : -1);
		this.roll = random.nextFloat() * (float) Math.PI * 2;
		this.oRoll = roll;
		float shade = 0.85f + random.nextFloat() * 0.15f;
		setColor(style.r() * shade, style.g() * shade, style.b() * shade);
		this.startAlpha = 0.95f;
		setAlpha(startAlpha);
		setSpriteFromAge(sprites);
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	@Override
	protected int getLightCoords(float partialTick) {
		return 0xF000F0; // emissive
	}

	@Override
	public void tick() {
		super.tick();
		if (removed) return;
		setSpriteFromAge(sprites);
		oRoll = roll;
		roll += spin;
		float t = age / (float) lifetime;
		setAlpha(startAlpha * (t < 0.6f ? 1f : 1f - (t - 0.6f) / 0.4f));
	}

	public static void register() {
		reg(ModParticles.FROST, new Style(0.75f, 0.93f, 1f, 0.12f, 24, 0.06f, 0.92f, 0.08f));
		reg(ModParticles.STORM, new Style(0.86f, 0.55f, 1f, 0.1f, 10, 0f, 0.85f, 0.4f));
		reg(ModParticles.EMBER, new Style(1f, 0.62f, 0.25f, 0.1f, 22, -0.03f, 0.94f, 0.05f));
		reg(ModParticles.SUN, new Style(1f, 0.86f, 0.4f, 0.14f, 26, -0.02f, 0.93f, 0.1f));
		reg(ModParticles.WISP, new Style(0.9f, 0.94f, 1f, 0.22f, 26, -0.01f, 0.9f, 0.02f));
	}

	private static void reg(SimpleParticleType type, Style style) {
		ParticleProviderRegistry.getInstance().register(type, (ParticleProviderRegistry.PendingParticleProvider<SimpleParticleType>) sprites ->
				new Provider(sprites, style));
	}

	private record Provider(SpriteSet sprites, Style style) implements ParticleProvider<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double xd, double yd,
				double zd, RandomSource random) {
			return new SpellParticle(level, x, y, z, xd, yd, zd, sprites, style);
		}
	}
}
