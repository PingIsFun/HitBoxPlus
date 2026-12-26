//? if >=1.21.5 && <1.21.11 {
/*package io.github.pingisfun.hitboxplus.runtime;

import com.google.common.collect.MapMaker;
import net.minecraft.client.render.entity.state.EntityHitboxAndView;

import java.util.Map;

public final class DebugHitboxRenderOverrides {
    // Weak identity keys keep equal boxes and directions on different entities independent.
    private static final Map<EntityHitboxAndView, ResolvedHitboxStyle> OVERRIDES = new MapMaker().weakKeys().makeMap();

    private DebugHitboxRenderOverrides() {
    }

    public static void register(EntityHitboxAndView view, ResolvedHitboxStyle style) {
        OVERRIDES.put(view, style);
    }

    public static ResolvedHitboxStyle get(EntityHitboxAndView view) {
        return OVERRIDES.get(view);
    }
}
*///?}
