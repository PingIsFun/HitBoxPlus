package io.github.pingisfun.hitboxplus.clienttest;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.gui.YACLScreen;
import io.github.pingisfun.hitboxplus.config.EntityHitboxConfig;
import io.github.pingisfun.hitboxplus.config.HitBoxPlusConfig;
import io.github.pingisfun.hitboxplus.config.HitBoxPlusConfigManager;
import io.github.pingisfun.hitboxplus.config.HitboxColorConfig;
import io.github.pingisfun.hitboxplus.config.HitboxPattern;
import io.github.pingisfun.hitboxplus.runtime.RuntimeHitboxState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.nio.file.Path;
import java.util.List;

public final class HitboxClientTest implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("HitBoxPlusClientTest");
    private static final float THICKNESS = 4;
    private static final List<String> FRAMES = List.of("off", "solid", "dotted", "hidden", "vanilla", "indicators", "line");
    private static final List<String> SCENE = List.of(
            "time set noon",
            "weather clear",
            "execute at @p run fill ~-6 199 ~-3 ~6 199 ~10 minecraft:gray_concrete",
            "execute at @p run fill ~-6 200 ~8 ~6 207 ~8 minecraft:gray_concrete",
            "execute at @p run summon minecraft:armor_stand ~ 200 ~4 {NoGravity:1b,Invulnerable:1b,ShowArms:1b}",
            "execute at @p run tp @p ~ 200 ~ 0 9"
    );

    private enum Stage { TITLE, WORLD, SCENE, SETTLE, CAPTURE, CONFIG, PREVIEW, CANCEL, DONE }

    private Stage stage = Stage.TITLE;
    private int frame;
    private int ticks;
    private volatile boolean captured;
    private YACLScreen editor;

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
                var screen = MinecraftDriver.configScreen();
                if (screen == null) {
                    throw new IllegalStateException("B did not open HitBox+ settings");
                }
                LOGGER.info("HBP_TEST config");
                previewDefaultStyle(screen);
                ticks = 10;
                stage = Stage.PREVIEW;
            }
            case PREVIEW -> {
                if (ticks == 5 && (!MinecraftDriver.dragAndOpenPicker(editor) || !editor.popupControllerVisible)) {
                    throw new IllegalStateException("Could not rotate preview and open the color picker");
                }
                if (--ticks > 0) return;
                LOGGER.info("HBP_TEST preview");
                captured = false;
                stage = Stage.CANCEL;
                MinecraftDriver.screenshot("preview.png", () -> captured = true);
            }
            case CANCEL -> {
                if (!captured) return;
                editor.clearPopupControllerWidget();
                editor.cancelOrReset();
                if (MinecraftDriver.configScreen() == null || MinecraftDriver.configScreen() == editor
                        || !defaultStyleUnchanged()) {
                    throw new IllegalStateException("Cancel did not return to settings with the original style");
                }
                stage = Stage.DONE;
                LOGGER.info("HBP_TEST shutdown");
                MinecraftDriver.stop();
            }
            case DONE -> {}
        }
    }

    @SuppressWarnings("unchecked")
    private void previewDefaultStyle(YACLScreen screen) {
        var edit = screen.config.categories().get(0).groups().stream()
                .flatMap(group -> group.options().stream())
                .filter(ButtonOption.class::isInstance).map(ButtonOption.class::cast).findFirst().orElseThrow();
        edit.action().accept(screen, edit);
        editor = MinecraftDriver.configScreen();
        var options = editor.config.categories().get(0).groups().stream()
                .flatMap(group -> group.options().stream()).toList();
        var color = options.stream().filter(option -> option.pendingValue() instanceof Color).findFirst().orElseThrow();
        var thickness = options.stream().filter(option -> option.pendingValue() instanceof Float).findFirst().orElseThrow();
        ((Option<Color>) color).requestSet(Color.MAGENTA);
        ((Option<Float>) thickness).requestSet(THICKNESS);
        if (!color.changed() || !thickness.changed() || !defaultStyleUnchanged()) {
            throw new IllegalStateException("Preview must use pending settings without applying them");
        }
    }

    private static boolean defaultStyleUnchanged() {
        var style = HitBoxPlusConfigManager.config().defaultHitbox;
        return style.toAwtColor().equals(Color.WHITE) && style.hitboxThickness == HitboxColorConfig.DEFAULT_HITBOX_THICKNESS;
    }

    private void configureFrame() {
        String name = FRAMES.get(frame);
        LOGGER.info("HBP_TEST {}", name);
        var config = new HitBoxPlusConfig();
        var style = new HitboxColorConfig(255, 0, 255);
        style.hitboxThickness = THICKNESS;
        style.hitboxPattern = name.equals("dotted") ? HitboxPattern.DOTTED : HitboxPattern.FULL;
        if (name.equals("indicators")) {
            MinecraftDriver.commands(List.of("execute as @e[type=minecraft:armor_stand] at @s run tp @s ~ ~ ~ -90 0"));
        }
        style.showEyeLine = name.equals("indicators");
        style.showLookDirection = style.showEyeLine || name.equals("line");
        style.showHitbox = !name.equals("hidden") && !style.showLookDirection;
        style.eyeLineColor = 0x00FFFF;
        style.lookDirectionColor = 0xFFFF00;
        style.showArrowhead = !name.equals("line");
        config.entityOverrides.put("minecraft:armor_stand", new EntityHitboxConfig(true, style));
        config.setEnabled(!name.equals("vanilla"));
        RuntimeHitboxState.rebuild(config);

        // Start with debug off. Keep the same vanilla debug flag on for all four comparisons.
        if (name.equals("solid")) MinecraftDriver.enableHitboxes();
        ticks = frame == 0 ? 50 : 15;
        stage = Stage.SETTLE;
    }
}
