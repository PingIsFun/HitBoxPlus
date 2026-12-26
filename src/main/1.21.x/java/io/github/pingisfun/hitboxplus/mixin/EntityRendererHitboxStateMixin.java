//? if >=1.21.5 && <1.21.9 {
/*package io.github.pingisfun.hitboxplus.mixin;

import io.github.pingisfun.hitboxplus.runtime.DebugHitboxRenderOverrides;
import io.github.pingisfun.hitboxplus.runtime.ResolvedHitboxStyle;
import io.github.pingisfun.hitboxplus.runtime.RuntimeHitboxLookup;
import io.github.pingisfun.hitboxplus.runtime.RuntimeHitboxState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityHitboxAndView;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class EntityRendererHitboxStateMixin {
    @Inject(method = "createHitbox", at = @At("RETURN"))
    private void hitboxplus$customizeHitboxState(
            Entity entity,
            float tickProgress,
            boolean green,
            CallbackInfoReturnable<EntityHitboxAndView> cir
    ) {
        RuntimeHitboxLookup lookup = RuntimeHitboxState.lookup();
        EntityHitboxAndView hitboxAndView = cir.getReturnValue();
        if (green || !lookup.isEnabled() || hitboxAndView == null) {
            return;
        }

        DebugHitboxRenderOverrides.register(hitboxAndView, resolveStyle(lookup, entity));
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
