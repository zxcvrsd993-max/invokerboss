package com.invokerboss.hero.invoker;

import com.invokerboss.util.Ids;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public final class InvokerAttachments {
	/** Orbs + invoked slots; persistent, kept on death, synced to everyone tracking the player (orb visuals). */
	public static final AttachmentType<InvokerState> STATE = AttachmentRegistry.<InvokerState>builder()
			.persistent(InvokerState.CODEC)
			.copyOnDeath()
			.initializer(() -> InvokerState.EMPTY)
			.syncWith(InvokerState.STREAM_CODEC, AttachmentSyncPredicate.all())
			.buildAndRegister(Ids.of("invoker_state"));

	private InvokerAttachments() {}

	public static void init() {}
}
