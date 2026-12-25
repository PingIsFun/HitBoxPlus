package io.github.pingisfun.hitboxplus.data;

import io.github.pingisfun.hitboxplus.config.EntityGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Map;

public final class EntityGroupData {
    public static final Map<EntityType<?>, EntityGroup> ENTITY_GROUPS = EntityGroupDefinitions.resolve(id -> {
        Identifier identifier = Identifier.ofVanilla(id);
        return Registries.ENTITY_TYPE.containsId(identifier)
                ? Registries.ENTITY_TYPE.get(identifier) : null;
    });

    private EntityGroupData() {
    }
}
