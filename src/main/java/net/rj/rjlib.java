package net.rj;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class rjlib implements ClientModInitializer {
    public static final String MOD_ID = "RjLib";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("RjLib client initialized!");
    }
}
