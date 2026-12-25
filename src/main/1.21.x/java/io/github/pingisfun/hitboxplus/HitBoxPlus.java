package io.github.pingisfun.hitboxplus;

import io.github.pingisfun.hitboxplus.config.HitBoxPlusConfigManager;
import io.github.pingisfun.hitboxplus.config.HitBoxPlusConfigScreen;
import io.github.pingisfun.hitboxplus.integration.HitBoxPlusClientCommands;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HitBoxPlus implements ClientModInitializer {
    public static final String MOD_ID = "hitboxplus";
    public static final String VERSION = FabricLoader.getInstance().getModContainer(MOD_ID)
            .orElseThrow().getMetadata().getVersion().getFriendlyString();
    public static final String MINECRAFT = /*$ minecraft*/ "1.21.11";
    public static final Logger LOGGER = LoggerFactory.getLogger("HitBoxPlus");

    @Override
    public void onInitializeClient() {
        HitBoxPlusConfigManager.load();
        HitBoxPlusClientCommands.register();
        LOGGER.info("Initializing HitBoxPlus {} for Minecraft {}", VERSION, MINECRAFT);
    }

    public static Screen createConfigScreen(Screen parent) {
        return HitBoxPlusConfigScreen.create(parent, HitBoxPlusConfigManager.config());
    }
}
