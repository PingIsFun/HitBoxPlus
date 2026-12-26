package io.github.pingisfun.hitboxplus.clienttest;

import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;

import java.util.List;

final class MinecraftDriver {
    private static final MinecraftClient CLIENT = MinecraftClient.getInstance();

    static boolean atTitle() {
        return CLIENT.currentScreen instanceof TitleScreen && CLIENT.getOverlay() == null;
    }

    static void createWorld() {
        var data = DataConfiguration.SAFE_MODE;
        //? if >=1.21.11 {
        var rules = new net.minecraft.world.rule.GameRules(data.enabledFeatures());
        //?} else if >=1.21.2 {
        /*var rules = new net.minecraft.world.GameRules(data.enabledFeatures());
        *///?} else {
        /*var rules = new net.minecraft.world.GameRules();
        *///?}
        var info = new LevelInfo("HitboxTest", GameMode.CREATIVE, false, Difficulty.PEACEFUL, true, rules, data);
        CLIENT.createIntegratedServerLoader().createAndStart("HitboxTest", info, new GeneratorOptions(1234L, false, false),
                //? if >=1.21.2 {
                WorldPresets::createTestOptions, CLIENT.currentScreen);
                //?} else {
                /*WorldPresets::createDemoOptions, CLIENT.currentScreen);
                *///?}
    }

    static boolean inWorld() {
        return CLIENT.player != null && CLIENT.world != null && CLIENT.getServer() != null;
    }

    static void commands(List<String> commands) {
        var server = CLIENT.getServer();
        server.execute(() -> commands.forEach(command ->
                //? if >=1.21.10 {
                server.getCommandManager().parseAndExecute(server.getCommandSource(), command)));
                //?} else {
                /*server.getCommandManager().executeWithPrefix(server.getCommandSource(), command)));
                *///?}
    }

    static boolean sceneReady() {
        if (!inWorld() || Math.abs(CLIENT.player.getY() - 200) > 0.01) return false;
        for (var entity : CLIENT.world.getEntities()) {
            if (entity instanceof ArmorStandEntity && entity.squaredDistanceTo(CLIENT.player) < 17) return true;
        }
        return false;
    }

    static void enableHitboxes() {
        //? if >=1.21.9 {
        CLIENT.debugHudEntryList.toggleVisibility(net.minecraft.client.gui.hud.debug.DebugHudEntries.ENTITY_HITBOXES);
        //?} else {
        /*CLIENT.getEntityRenderDispatcher().setRenderHitboxes(true);
        *///?}
    }

    static void screenshot(String name, Runnable done) {
        ScreenshotRecorder.saveScreenshot(CLIENT.runDirectory, name, CLIENT.getFramebuffer(),
                //? if >=1.21.6
                1,
                message -> done.run());
    }

    static void pressConfigKey() {
        KeyBinding.onKeyPressed(InputUtil.fromTranslationKey("key.keyboard.b"));
    }

    static boolean configOpen() {
        return CLIENT.currentScreen instanceof YACLScreen;
    }

    static void stop() {
        CLIENT.scheduleStop();
    }
}
