package io.github.pingisfun.hitboxplus.data;

import io.github.pingisfun.hitboxplus.config.EntityGroup;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityGroupDefinitionsTest {
    @Test
    void includesEveryStyleGroupAndLeavesPlayersSeparate() {
        var groups = EntityGroupDefinitions.resolve(Function.identity());

        assertEquals(EnumSet.allOf(EntityGroup.class), Set.copyOf(groups.values()));
        assertFalse(groups.containsKey("player"));
    }

    @Test
    void resolvesLegacyIdsAndSkipsMissingEntities() {
        var available = Set.of("boat", "chest_boat", "creaking_transient");
        var groups = EntityGroupDefinitions.resolve(id -> available.contains(id) ? id : null);

        assertEquals(Map.of(
                "boat", EntityGroup.VEHICLE,
                "chest_boat", EntityGroup.VEHICLE,
                "creaking_transient", EntityGroup.HOSTILE
        ), groups);
        assertThrows(UnsupportedOperationException.class, groups::clear);
    }

    @Test
    void rejectsDuplicateIdsBeforeRegistryFiltering() {
        Map<String, EntityGroup> groups = new HashMap<>();
        EntityGroupDefinitions.addAll(groups, EntityGroup.HOSTILE, "frostbite");

        var error = assertThrows(IllegalStateException.class,
                () -> EntityGroupDefinitions.addAll(groups, EntityGroup.PASSIVE, "frostbite"));
        assertTrue(error.getMessage().contains("frostbite"));
        assertTrue(error.getMessage().contains("HOSTILE"));
        assertTrue(error.getMessage().contains("PASSIVE"));
        assertThrows(IllegalStateException.class,
                () -> EntityGroupDefinitions.addAll(groups, EntityGroup.HOSTILE, "frostbite"));
    }
}
