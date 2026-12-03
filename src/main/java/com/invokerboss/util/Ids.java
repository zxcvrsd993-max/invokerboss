package com.invokerboss.util;

import com.invokerboss.InvokerMod;
import net.minecraft.resources.Identifier;

public final class Ids {
	private Ids() {}

	public static Identifier of(String path) {
		return Identifier.fromNamespaceAndPath(InvokerMod.MOD_ID, path);
	}
}
