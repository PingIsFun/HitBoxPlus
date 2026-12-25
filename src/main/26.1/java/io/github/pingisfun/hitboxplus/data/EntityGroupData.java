package io.github.pingisfun.hitboxplus.data;

import io.github.pingisfun.hitboxplus.config.EntityGroup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.util.Map;

public final class EntityGroupData {
    public static final Map<EntityType<?>, EntityGroup> ENTITY_GROUPS = EntityGroupDefinitions.resolve(id -> {
        Identifier identifier = Identifier.withDefaultNamespace(id);
        return BuiltInRegistries.ENTITY_TYPE.containsKey(identifier)
                ? BuiltInRegistries.ENTITY_TYPE.getValue(identifier) : null;
    });

    private EntityGroupData() {
    }
}
