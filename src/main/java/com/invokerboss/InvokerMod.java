package com.invokerboss;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InvokerMod implements ModInitializer {
	public static final String MOD_ID = "invokerboss";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOG.info("Invoker Boss init");
	}
}
