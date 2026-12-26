package io.github.pingisfun.hitboxplus.clienttest;

import com.mojang.blaze3d.platform.InputConstants;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.List;

final class MinecraftDriver {
    private static final Minecraft CLIENT = Minecraft.getInstance();

    static boolean atTitle() {
        //? if >=26.2 {
        return CLIENT.gui.screen() instanceof TitleScreen && CLIENT.gui.overlay() == null;
        //?} else {
        /*return CLIENT.screen instanceof TitleScreen && CLIENT.getOverlay() == null;
        *///?}
    }

    static void createWorld() {
        var settings = new LevelSettings("HitboxTest", GameType.CREATIVE,
                LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT);
        CLIENT.createWorldOpenFlows().createFreshLevel("HitboxTest", settings, new WorldOptions(1234L, false, false),
                //? if >=26.2 {
                WorldPresets::createTestWorldDimensions, CLIENT.gui.screen());
                //?} else {
                /*WorldPresets::createFlatWorldDimensions, CLIENT.screen);
                *///?}
    }

    static boolean inWorld() {
        return CLIENT.player != null && CLIENT.level != null && CLIENT.getSingleplayerServer() != null;
    }

    static void commands(List<String> commands) {
        var server = CLIENT.getSingleplayerServer();
        server.execute(() -> commands.forEach(command ->
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command)));
    }

    static boolean sceneReady() {
        if (!inWorld() || Math.abs(CLIENT.player.getY() - 200) > 0.01) return false;
        for (var entity : CLIENT.level.entitiesForRendering()) {
            if (entity instanceof ArmorStand && entity.distanceToSqr(CLIENT.player) < 17) return true;
        }
        return false;
    }

    static void enableHitboxes() {
        CLIENT.debugEntries.toggleStatus(DebugScreenEntries.ENTITY_HITBOXES);
    }

    static void screenshot(String name, Runnable done) {
        //? if >=26.2 {
        var target = CLIENT.gameRenderer.mainRenderTarget();
        //?} else {
        /*var target = CLIENT.getMainRenderTarget();
        *///?}
        Screenshot.grab(CLIENT.gameDirectory, name, target, 1, message -> done.run());
    }

    static void pressConfigKey() {
        KeyMapping.click(InputConstants.getKey("key.keyboard.b"));
    }

    static YACLScreen configScreen() {
        //? if >=26.2 {
        return CLIENT.gui.screen() instanceof YACLScreen screen ? screen : null;
        //?} else {
        /*return CLIENT.screen instanceof YACLScreen screen ? screen : null;*/
        //?}
    }

    static boolean dragAndOpenPicker(YACLScreen screen) {
        var left = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0);
        var end = new MouseButtonEvent(457, 150, left);
        return screen.mouseClicked(new MouseButtonEvent(530, 135, left), false)
                && screen.mouseDragged(end, -73, 15) && screen.mouseReleased(end)
                && screen.mouseClicked(new MouseButtonEvent(378, 56, left), false);
    }

    static void stop() {
        CLIENT.stop();
    }
}
