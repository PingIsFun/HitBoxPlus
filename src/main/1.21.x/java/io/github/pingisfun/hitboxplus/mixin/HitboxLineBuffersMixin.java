//? if <1.21.11 {
/*package io.github.pingisfun.hitboxplus.mixin;

import io.github.pingisfun.hitboxplus.runtime.HitboxLineLayers;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.BufferAllocator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.SequencedMap;

@Mixin(BufferBuilderStorage.class)
public class HitboxLineBuffersMixin {
    // Separate buffers let Minecraft batch each width without flushing the active vanilla line buffer.
    @ModifyArg(method = "<init>(I)V", index = 0, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/render/VertexConsumerProvider;immediate(Ljava/util/SequencedMap;Lnet/minecraft/client/util/BufferAllocator;)Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;"))
    private SequencedMap<RenderLayer, BufferAllocator> hitboxplus$addLineBuffers(SequencedMap<RenderLayer, BufferAllocator> buffers) {
        for (RenderLayer layer : HitboxLineLayers.LAYERS) {
            buffers.put(layer, new BufferAllocator(layer.getExpectedBufferSize()));
        }
        return buffers;
    }
}
*///?}
