//? if >=1.21.5 && <1.21.11 {
/*package io.github.pingisfun.hitboxplus.mixin;

import io.github.pingisfun.hitboxplus.runtime.DebugHitboxRenderOverrides;
import io.github.pingisfun.hitboxplus.runtime.LegacyHitboxRenderer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.state.EntityHitbox;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.9 {
/^@Mixin(net.minecraft.client.render.command.DebugHitboxCommandRenderer.class)
^///?} else {
@Mixin(net.minecraft.client.render.entity.EntityRenderDispatcher.class)
//?}
public class HitboxStateRendererMixin {
    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void hitboxplus$renderHitbox(MatrixStack matrices, VertexConsumer vertices, EntityHitbox hitbox, CallbackInfo ci) {
        DebugHitboxRenderOverrides.Override override = DebugHitboxRenderOverrides.get(hitbox);
        if (override == null || !override.primary()) {
            return;
        }

        if (override.style().showHitbox()) {
            matrices.push();
            try {
                matrices.translate(hitbox.offsetX(), hitbox.offsetY(), hitbox.offsetZ());
                Box box = new Box(hitbox.x0(), hitbox.y0(), hitbox.z0(), hitbox.x1(), hitbox.y1(), hitbox.z1());
                LegacyHitboxRenderer.draw(matrices, box, override.style());
            } finally {
                matrices.pop();
            }
        }
        ci.cancel();
    }
}
*///?}
