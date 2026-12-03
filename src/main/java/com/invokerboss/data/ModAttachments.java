package com.invokerboss.data;

import com.invokerboss.util.Ids;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public final class ModAttachments {
	/** Hero progression + combat state; saved with the player, survives death, synced to the owner only. */
	public static final AttachmentType<HeroData> HERO_DATA = AttachmentRegistry.<HeroData>builder()
			.persistent(HeroData.CODEC)
			.copyOnDeath()
			.syncWith(HeroData.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
			.buildAndRegister(Ids.of("hero_data"));

	private ModAttachments() {}

	public static void init() {}
}
