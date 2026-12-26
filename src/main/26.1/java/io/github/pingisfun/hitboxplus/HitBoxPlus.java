package io.github.pingisfun.hitboxplus;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.pingisfun.hitboxplus.config.HitBoxPlusConfigManager;
import io.github.pingisfun.hitboxplus.config.HitBoxPlusConfigScreen;
import io.github.pingisfun.hitboxplus.integration.HitBoxPlusClientCommands;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HitBoxPlus implements ClientModInitializer {
    public static final String MOD_ID = "hitboxplus";
    public static final String VERSION = FabricLoader.getInstance().getModContainer(MOD_ID)
            .orElseThrow().getMetadata().getVersion().getFriendlyString();
    public static final String MINECRAFT = /*$ minecraft*/ "26.4.1";
    public static final Logger LOGGER = LoggerFactory.getLogger("HitBoxPlus");

    @Override
    public void onInitializeClient() {
        HitBoxPlusConfigManager.load();
        HitBoxPlusClientCommands.register();
        registerConfigKey();
        LOGGER.info("Initializing HitBoxPlus {} for Minecraft {}", VERSION, MINECRAFT);
    }

    private static void registerConfigKey() {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        KeyMapping openConfig = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.hitboxplus.open_config", InputConstants.KEY_B, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfig.consumeClick()) {
                //? if >=26.2 {
                if (client.player != null && client.gui.screen() == null && client.gui.overlay() == null) {
                    client.gui.setScreen(createConfigScreen(null));
                }
                //?} else {
                /*if (client.player != null && client.screen == null && client.getOverlay() == null) {
                    client.setScreen(createConfigScreen(null));
                }*/
                //?}
            }
        });
    }

    public static Screen createConfigScreen(Screen parent) {
        return HitBoxPlusConfigScreen.create(parent, HitBoxPlusConfigManager.config());
    }
}
