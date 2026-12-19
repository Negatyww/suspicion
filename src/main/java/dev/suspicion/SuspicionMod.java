package dev.suspicion;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SuspicionMod implements ModInitializer {
    public static final String MOD_ID = "suspicion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Suspicion initialized");
    }
}
