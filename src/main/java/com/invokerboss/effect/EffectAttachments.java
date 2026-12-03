package com.invokerboss.effect;

import com.invokerboss.util.Ids;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;

public final class EffectAttachments {
	public static final AttachmentType<ColdSnapState> COLD_SNAP = AttachmentRegistry.<ColdSnapState>builder()
			.persistent(ColdSnapState.CODEC)
			.buildAndRegister(Ids.of("cold_snap"));

	/** Who applied a damage-over-time effect, so DoT kills credit the hero. */
	public static final AttachmentType<UUID> DOT_SOURCE = AttachmentRegistry.<UUID>builder()
			.persistent(UUIDUtil.CODEC)
			.buildAndRegister(Ids.of("dot_source"));

	private EffectAttachments() {}

	public static void init() {}
}
