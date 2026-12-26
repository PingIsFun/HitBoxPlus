//? if >=1.21.5 && <1.21.11 {
/*package io.github.pingisfun.hitboxplus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.pingisfun.hitboxplus.config.HitboxPattern;
import io.github.pingisfun.hitboxplus.runtime.DebugHitboxRenderOverrides;
import io.github.pingisfun.hitboxplus.runtime.LegacyHitboxRenderer;
import io.github.pingisfun.hitboxplus.runtime.ResolvedHitboxStyle;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.state.EntityHitbox;
import net.minecraft.client.render.entity.state.EntityHitboxAndView;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.9 {
/^@Mixin(net.minecraft.client.render.command.DebugHitboxCommandRenderer.class)
^///?} else {
@Mixin(net.minecraft.client.render.entity.EntityRenderDispatcher.class)
//?}
public class HitboxStateRendererMixin {
    //? if >=1.21.9 {
    /^private static final String RENDER_VIEW = "renderDebugHitbox";
    private static final String RENDER_BOX = "Lnet/minecraft/client/render/command/DebugHitboxCommandRenderer;renderHitbox";
    ^///?} else {
    private static final String RENDER_VIEW = "renderHitboxes(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/entity/state/EntityHitboxAndView;Lnet/minecraft/client/render/VertexConsumer;F)V";
    private static final String RENDER_BOX = "Lnet/minecraft/client/render/entity/EntityRenderDispatcher;renderHitbox";
    //?}

    @WrapOperation(method = RENDER_VIEW, at = @At(value = "INVOKE", target = RENDER_BOX
            + "(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/entity/state/EntityHitbox;)V"))
    private static void hitboxplus$renderHitbox(MatrixStack matrices, VertexConsumer vertices, EntityHitbox hitbox,
                                                Operation<Void> original, @Local(argsOnly = true) EntityHitboxAndView view) {
        ResolvedHitboxStyle style = DebugHitboxRenderOverrides.get(view);
        boolean primary = hitbox == view.hitboxes().getFirst();
        // Vanilla also emits vehicle attachment points and dragon parts as secondary boxes.
        boolean eyes = hitbox.red() == 1 && hitbox.green() == 0 && hitbox.blue() == 0;
        if (style == null || (!primary && !eyes)) {
            original.call(matrices, vertices, hitbox);
            return;
        }
        if (primary ? !style.showHitbox() : !style.showEyeLine()) return;

        matrices.push();
        try {
            matrices.translate(hitbox.offsetX(), hitbox.offsetY(), hitbox.offsetZ());
            Box box = new Box(hitbox.x0(), hitbox.y0(), hitbox.z0(), hitbox.x1(), hitbox.y1(), hitbox.z1());
            if (primary) {
                LegacyHitboxRenderer.draw(matrices, box, style);
            } else {
                LegacyHitboxRenderer.drawBox(matrices.peek(), vertices, box, style.eyeLineArgb(), HitboxPattern.FULL);
            }
        } finally {
            matrices.pop();
        }
    }

    @WrapOperation(method = RENDER_VIEW, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/VertexRendering;drawVector(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lorg/joml/Vector3f;Lnet/minecraft/util/math/Vec3d;I)V"))
    private static void hitboxplus$renderLookDirection(MatrixStack matrices, VertexConsumer vertices, Vector3f start,
                                                       Vec3d vector, int color, Operation<Void> original,
                                                       @Local(argsOnly = true) EntityHitboxAndView view) {
        ResolvedHitboxStyle style = DebugHitboxRenderOverrides.get(view);
        if (style == null || style.showLookDirection()) {
            original.call(matrices, vertices, start, vector, style == null ? color : style.lookDirectionArgb());
        }
    }
}
*///?}
