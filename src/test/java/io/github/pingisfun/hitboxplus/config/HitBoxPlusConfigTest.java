package io.github.pingisfun.hitboxplus.config;

import com.google.gson.JsonParser;
import io.github.pingisfun.hitboxplus.runtime.ResolvedHitboxStyle;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HitBoxPlusConfigTest {
    @Test
    void topLevelFieldsAreSerializableAcrossYaclVersions() throws NoSuchFieldException {
        assertSerialEntry("configVersion");
        assertSerialEntry("enabled");
        assertSerialEntry("defaultHitbox");
        assertSerialEntry("selfPlayer");
        assertSerialEntry("neutralPlayer");
        assertSerialEntry("friendPlayer");
        assertSerialEntry("enemyPlayer");
        assertSerialEntry("usePlayerTeamColors");
        assertSerialEntry("pickBlockCycling");
        assertSerialEntry("groupHitboxes");
        assertSerialEntry("entityOverrides");
        assertSerialEntry("friends");
        assertSerialEntry("enemies");
    }

    @Test
    void pickBlockCyclingDefaultsOnAndCanBeSavedOff(@TempDir Path directory) throws IOException {
        Path path = directory.resolve("hitboxplus.json5");
        var handler = ConfigClassHandler.createBuilder(HitBoxPlusConfig.class)
                .serializer(config -> GsonConfigSerializerBuilder.create(config).setPath(path).setJson5(true).build())
                .build();
        assertTrue(handler.defaults().pickBlockCycling);
        handler.instance().friends.add("Steve");
        handler.instance().enemies.add("Alex");
        handler.save();

        var legacyConfig = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
        legacyConfig.remove("pickBlockCycling");
        Files.writeString(path, legacyConfig.toString());
        handler.load();
        assertTrue(handler.instance().pickBlockCycling);
        assertEquals(legacyConfig.toString(), Files.readString(path));

        handler.instance().pickBlockCycling = false;
        handler.instance().normalize();
        handler.save();
        handler.instance().pickBlockCycling = true;
        handler.load();
        handler.instance().normalize();

        assertFalse(handler.instance().pickBlockCycling);
        assertEquals(PlayerRelation.FRIEND, handler.instance().playerRelation("Steve"));
        assertEquals(PlayerRelation.ENEMY, handler.instance().playerRelation("Alex"));
    }

    @Test
    void oldStylesGetVanillaIndicatorsAndCustomIndicatorsSurviveReloadAndTeamColors(@TempDir Path directory) throws IOException {
        Path path = directory.resolve("hitboxplus.json5");
        var handler = ConfigClassHandler.createBuilder(HitBoxPlusConfig.class)
                .serializer(config -> GsonConfigSerializerBuilder.create(config).setPath(path).setJson5(true).build())
                .build();
        handler.save();
        var legacy = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
        var player = legacy.getAsJsonObject("neutralPlayer");
        player.remove("eye_line_color");
        player.remove("look_direction_color");
        player.remove("show_arrowhead");
        player.addProperty("show_eye_line", false);
        Files.writeString(path, legacy.toString());
        handler.load();
        handler.instance().normalize();
        var style = handler.instance().neutralPlayer;
        assertFalse(style.showEyeLine);
        assertEquals(0xFF0000, style.eyeLineColor);
        assertEquals(0x0000FF, style.lookDirectionColor);
        assertTrue(style.showArrowhead);

        style.eyeLineColor = 0x224466;
        style.lookDirectionColor = 0;
        style.showArrowhead = false;
        handler.save();
        handler.instance().neutralPlayer = new HitboxColorConfig();
        handler.load();
        handler.instance().normalize();
        var saved = handler.instance().neutralPlayer;
        assertFalse(saved.showArrowhead);
        var team = ResolvedHitboxStyle.fromConfig(saved).withRgb(0x00FF00);
        assertEquals(0xFF224466, team.eyeLineArgb());
        assertEquals(0xFF000000, team.lookDirectionArgb());
        assertFalse(team.showArrowhead());
    }

    @Test
    void missingStyleFieldsNormalizeToDisplayDefaults() {
        HitboxColorConfig style = new HitboxColorConfig(12, 34, 56);
        HitBoxPlusConfig config = new HitBoxPlusConfig();

        style.normalize();

        assertEquals(false, config.usePlayerTeamColors);
        assertTrue(style.showHitbox);
        assertEquals(HitboxColorConfig.DEFAULT_HITBOX_THICKNESS, style.hitboxThickness);
        assertEquals(HitboxPattern.FULL, style.hitboxPattern);
        assertTrue(style.showEyeLine);
        assertTrue(style.showLookDirection);
    }

    @Test
    void thicknessClampsToAllowedRange() {
        HitboxColorConfig tooThin = new HitboxColorConfig();
        tooThin.hitboxThickness = -1.0F;
        tooThin.normalize();

        HitboxColorConfig tooThick = new HitboxColorConfig();
        tooThick.hitboxThickness = 20.0F;
        tooThick.normalize();

        assertEquals(HitboxColorConfig.MIN_HITBOX_THICKNESS, tooThin.hitboxThickness);
        assertEquals(HitboxColorConfig.MAX_HITBOX_THICKNESS, tooThick.hitboxThickness);
    }

    @Test
    void nullPatternNormalizesToFull() {
        HitboxColorConfig style = new HitboxColorConfig();
        style.hitboxPattern = null;

        style.normalize();

        assertEquals(HitboxPattern.FULL, style.hitboxPattern);
    }

    @Test
    void patternDisplayNameIsSharedByVersionSpecificScreens() {
        assertEquals("Full", HitboxPattern.FULL.displayName());
        assertEquals("Dotted", HitboxPattern.DOTTED.displayName());
    }

    @Test
    void playerRelationsMoveBetweenFriendEnemyAndNeutral() {
        HitBoxPlusConfig config = new HitBoxPlusConfig();

        config.setPlayerRelation("Steve", PlayerRelation.FRIEND);
        assertEquals(PlayerRelation.FRIEND, config.playerRelation("steve"));

        config.setPlayerRelation("Steve", PlayerRelation.ENEMY);
        assertEquals(PlayerRelation.ENEMY, config.playerRelation("STEVE"));
        assertEquals(false, config.friends.contains("Steve"));

        config.setPlayerRelation("Steve", null);
        assertEquals(null, config.playerRelation("Steve"));
        assertEquals(false, config.enemies.contains("Steve"));

        config.setPlayerRelation("Alex", PlayerRelation.FRIEND);
        config.removePlayerRelation("alex", PlayerRelation.FRIEND);
        assertEquals(null, config.playerRelation("Alex"));
    }

    @Test
    void unknownEntityOverridesSurviveNormalization() {
        HitBoxPlusConfig config = new HitBoxPlusConfig();
        EntityHitboxConfig override = new EntityHitboxConfig(true, new HitboxColorConfig(12, 34, 56));
        config.entityOverrides.put("minecraft:copper_golem", override);

        config.normalize();

        assertEquals(true, config.entityOverrides.containsKey("minecraft:copper_golem"));
        assertEquals(12, config.entityOverrides.get("minecraft:copper_golem").color.red);
    }

    @Test
    void entityOverrideIdsNormalizeWithoutMinecraftIdentifier() {
        HitBoxPlusConfig config = new HitBoxPlusConfig();
        config.entityOverrides.put("zombie", new EntityHitboxConfig(true, new HitboxColorConfig(12, 34, 56)));
        config.entityOverrides.put("minecraft:Zombie", new EntityHitboxConfig(true, new HitboxColorConfig(78, 90, 12)));

        config.normalize();

        assertEquals(true, config.entityOverrides.containsKey("minecraft:zombie"));
        assertEquals(false, config.entityOverrides.containsKey("minecraft:Zombie"));
    }

    @Test
    void groupWithMissingColorUsesGroupDefaultColor() {
        HitBoxPlusConfig config = new HitBoxPlusConfig();
        config.groupHitboxes.put(EntityGroup.HOSTILE, new GroupHitboxConfig(true, null));

        config.normalize();

        HitboxColorConfig hostile = config.groupHitboxes.get(EntityGroup.HOSTILE).color;
        assertEquals(140, hostile.red);
        assertEquals(16, hostile.green);
        assertEquals(7, hostile.blue);
        assertEquals(true, hostile.showHitbox);
    }

    @Test
    void groupWithEmptyDeserializedColorUsesGroupDefaultColor() {
        HitBoxPlusConfig config = new HitBoxPlusConfig();
        HitboxColorConfig emptyColor = new HitboxColorConfig(0, 0, 0);
        emptyColor.showHitbox = false;
        emptyColor.hitboxThickness = 0.0F;
        emptyColor.hitboxPattern = null;
        emptyColor.showEyeLine = false;
        emptyColor.showLookDirection = false;
        config.groupHitboxes.put(EntityGroup.PASSIVE, new GroupHitboxConfig(true, emptyColor));

        config.normalize();

        HitboxColorConfig passive = config.groupHitboxes.get(EntityGroup.PASSIVE).color;
        assertEquals(143, passive.red);
        assertEquals(163, passive.green);
        assertEquals(30, passive.blue);
        assertEquals(true, passive.showHitbox);
    }

    private static void assertSerialEntry(String fieldName) throws NoSuchFieldException {
        assertTrue(HitBoxPlusConfig.class.getDeclaredField(fieldName).isAnnotationPresent(SerialEntry.class));
    }
}
