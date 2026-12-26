//? if >=1.21.9 && <1.21.11 {
/*package io.github.pingisfun.hitboxplus.mixin;

import io.github.pingisfun.hitboxplus.runtime.DebugHitboxRenderOverrides;
import io.github.pingisfun.hitboxplus.runtime.ResolvedHitboxStyle;
import io.github.pingisfun.hitboxplus.runtime.RuntimeHitboxLookup;
import io.github.pingisfun.hitboxplus.runtime.RuntimeHitboxState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderManager.class)
public class EntityRenderManagerHitboxStateMixin {
    @Inject(method = "getAndUpdateRenderState", at = @At("RETURN"))
    private <E extends Entity> void hitboxplus$customizeHitboxState(E entity, float tickProgress, CallbackInfoReturnable<EntityRenderState> cir) {
        RuntimeHitboxLookup lookup = RuntimeHitboxState.lookup();
        EntityRenderState state = cir.getReturnValue();
        if (!lookup.isEnabled() || state.hitbox == null) {
            return;
        }

        DebugHitboxRenderOverrides.register(state.hitbox, resolveStyle(lookup, entity));
    }

    private static ResolvedHitboxStyle resolveStyle(RuntimeHitboxLookup lookup, Entity entity) {
        if (entity instanceof ClientPlayerEntity || entity == MinecraftClient.getInstance().player) {
            return lookup.selfPlayerStyle();
        }

        if (entity instanceof PlayerEntity) {
            return lookup.forPlayer((PlayerEntity) entity);
        }

        return lookup.forEntityType(entity.getType());
    }
}
*///?}
