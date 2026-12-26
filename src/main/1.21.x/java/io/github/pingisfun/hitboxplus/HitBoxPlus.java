package io.github.pingisfun.hitboxplus;

import io.github.pingisfun.hitboxplus.config.HitBoxPlusConfigManager;
import io.github.pingisfun.hitboxplus.config.HitBoxPlusConfigScreen;
import io.github.pingisfun.hitboxplus.integration.HitBoxPlusClientCommands;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
//? if >=1.21.9
import net.minecraft.util.Identifier;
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
        registerConfigKey();
        LOGGER.info("Initializing HitBoxPlus {} for Minecraft {}", VERSION, MINECRAFT);
    }

    private static void registerConfigKey() {
        //? if >=1.21.9 {
        var category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        //?} else {
        /*String category = "key.category.hitboxplus.main";*/
        //?}
        KeyBinding openConfig = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.hitboxplus.open_config", InputUtil.GLFW_KEY_B, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfig.wasPressed()) {
                if (client.player != null && client.currentScreen == null && client.getOverlay() == null) {
                    client.setScreen(createConfigScreen(null));
                }
            }
        });
    }

    public static Screen createConfigScreen(Screen parent) {
        return HitBoxPlusConfigScreen.create(parent, HitBoxPlusConfigManager.config());
    }
}
