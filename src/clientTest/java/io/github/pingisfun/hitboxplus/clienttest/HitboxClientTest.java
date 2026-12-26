package io.github.pingisfun.hitboxplus.clienttest;

import io.github.pingisfun.hitboxplus.config.EntityHitboxConfig;
import io.github.pingisfun.hitboxplus.config.HitBoxPlusConfig;
import io.github.pingisfun.hitboxplus.config.HitboxColorConfig;
import io.github.pingisfun.hitboxplus.config.HitboxPattern;
import io.github.pingisfun.hitboxplus.runtime.RuntimeHitboxState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;

public final class HitboxClientTest implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("HitBoxPlusClientTest");
    private static final List<String> FRAMES = List.of("off", "solid", "dotted", "hidden", "vanilla");
    private static final List<String> SCENE = List.of(
            "time set noon",
            "weather clear",
            "execute at @p run fill ~-6 199 ~-3 ~6 199 ~10 minecraft:gray_concrete",
            "execute at @p run fill ~-6 200 ~8 ~6 207 ~8 minecraft:gray_concrete",
            "execute at @p run summon minecraft:armor_stand ~ 200 ~4 {NoGravity:1b,Invulnerable:1b,ShowArms:1b}",
            "execute at @p run tp @p ~ 200 ~ 0 9"
    );

    private enum Stage { TITLE, WORLD, SCENE, SETTLE, CAPTURE, CONFIG, DONE }

    private Stage stage = Stage.TITLE;
    private int frame;
    private int ticks;
    private volatile boolean captured;

    @Override
    public void onInitializeClient() {
        String directory = System.getProperty("hitboxplus.clientTestDir");
        if (directory == null || !Path.of(directory).equals(FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize())) {
            throw new IllegalStateException("Client tests must run in their isolated game directory");
        }
        LOGGER.info("HBP_TEST launch");
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
    }

    private void tick() {
        switch (stage) {
            case TITLE -> {
                if (!MinecraftDriver.atTitle()) return;
                LOGGER.info("HBP_TEST menu");
                stage = Stage.WORLD;
                MinecraftDriver.createWorld();
            }
            case WORLD -> {
                if (!MinecraftDriver.inWorld()) return;
                LOGGER.info("HBP_TEST world");
                stage = Stage.SCENE;
                MinecraftDriver.commands(SCENE);
            }
            case SCENE -> {
                if (!MinecraftDriver.sceneReady()) return;
                configureFrame();
            }
            case SETTLE -> {
                if (!MinecraftDriver.sceneReady() || --ticks > 0) return;
                captured = false;
                stage = Stage.CAPTURE;
                MinecraftDriver.screenshot(FRAMES.get(frame) + ".png", () -> captured = true);
            }
            case CAPTURE -> {
                if (!captured) return;
                if (++frame == FRAMES.size()) {
                    stage = Stage.CONFIG;
                    MinecraftDriver.pressConfigKey();
                } else {
                    configureFrame();
                }
            }
            case CONFIG -> {
                if (!MinecraftDriver.configOpen()) {
                    throw new IllegalStateException("B did not open HitBox+ settings");
                }
                LOGGER.info("HBP_TEST config");
                stage = Stage.DONE;
                LOGGER.info("HBP_TEST shutdown");
                MinecraftDriver.stop();
            }
            case DONE -> {}
        }
    }

    private void configureFrame() {
        String name = FRAMES.get(frame);
        LOGGER.info("HBP_TEST {}", name);
        var config = new HitBoxPlusConfig();
        var style = new HitboxColorConfig(255, 0, 255);
        style.hitboxThickness = 4;
        style.hitboxPattern = name.equals("dotted") ? HitboxPattern.DOTTED : HitboxPattern.FULL;
        style.showHitbox = !name.equals("hidden");
        style.showEyeLine = false;
        style.showLookDirection = false;
        config.entityOverrides.put("minecraft:armor_stand", new EntityHitboxConfig(true, style));
        config.setEnabled(!name.equals("vanilla"));
        RuntimeHitboxState.rebuild(config);

        // Start with debug off. Keep the same vanilla debug flag on for all four comparisons.
        if (name.equals("solid")) MinecraftDriver.enableHitboxes();
        ticks = frame == 0 ? 50 : 15;
        stage = Stage.SETTLE;
    }
}
