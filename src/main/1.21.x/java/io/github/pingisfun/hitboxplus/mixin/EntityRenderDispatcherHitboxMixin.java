//? if <1.21.5 {
/*package io.github.pingisfun.hitboxplus.mixin;

import io.github.pingisfun.hitboxplus.config.HitboxPattern;
import io.github.pingisfun.hitboxplus.runtime.LegacyHitboxRenderer;
import io.github.pingisfun.hitboxplus.runtime.ResolvedHitboxStyle;
import io.github.pingisfun.hitboxplus.runtime.RuntimeHitboxLookup;
import io.github.pingisfun.hitboxplus.runtime.RuntimeHitboxState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherHitboxMixin {
    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void hitboxplus$renderLegacyHitbox(
            MatrixStack matrices,
            VertexConsumer vertices,
            Entity entity,
            float tickDelta,
            float red,
            float green,
            float blue,
            CallbackInfo ci
    ) {
        RuntimeHitboxLookup lookup = RuntimeHitboxState.lookup();
        if (!lookup.isEnabled()) {
            return;
        }

        ResolvedHitboxStyle style = resolveStyle(lookup, entity);
        if (style.showHitbox()) {
            Box box = entity.getBoundingBox().offset(-entity.getX(), -entity.getY(), -entity.getZ());
            LegacyHitboxRenderer.draw(matrices, box, style);
        }

        if (style.showEyeLine() && entity instanceof LivingEntity) {
            double eyeHeight = entity.getStandingEyeHeight();
            LegacyHitboxRenderer.drawBox(
                    matrices.peek(),
                    vertices,
                    new Box(
                            entity.getBoundingBox().minX - entity.getX(),
                            eyeHeight - 0.01D,
                            entity.getBoundingBox().minZ - entity.getZ(),
                            entity.getBoundingBox().maxX - entity.getX(),
                            eyeHeight + 0.01D,
                            entity.getBoundingBox().maxZ - entity.getZ()
                    ),
                    style.eyeLineArgb(), HitboxPattern.FULL
            );
        }

        if (style.showLookDirection()) {
            drawLine(
                    matrices,
                    vertices,
                    new Vector3f(0.0F, entity.getStandingEyeHeight(), 0.0F),
                    entity.getRotationVec(tickDelta).multiply(2.0D),
                    style.lookDirectionArgb()
            );
        }

        ci.cancel();
    }

    private static void drawLine(MatrixStack matrices, VertexConsumer vertices, Vector3f start, Vec3d vector, int argb) {
        MatrixStack.Entry entry = matrices.peek();
        vertices.vertex(entry, start).color(argb).normal(entry, (float) vector.x, (float) vector.y, (float) vector.z);
        vertices.vertex(entry, (float) (start.x() + vector.x), (float) (start.y() + vector.y), (float) (start.z() + vector.z))
                .color(argb)
                .normal(entry, (float) vector.x, (float) vector.y, (float) vector.z);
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
