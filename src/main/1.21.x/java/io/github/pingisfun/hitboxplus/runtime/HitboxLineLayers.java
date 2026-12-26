//? if <1.21.11 {
/*package io.github.pingisfun.hitboxplus.runtime;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexConsumer;

import java.util.List;
import java.util.OptionalDouble;
import java.util.stream.IntStream;

import static io.github.pingisfun.hitboxplus.config.HitboxColorConfig.HITBOX_THICKNESS_STEP;
import static io.github.pingisfun.hitboxplus.config.HitboxColorConfig.MAX_HITBOX_THICKNESS;
import static io.github.pingisfun.hitboxplus.config.HitboxColorConfig.MIN_HITBOX_THICKNESS;

public final class HitboxLineLayers {
    // Before 1.21.11 the line shader takes one width per draw call.
    public static final List<RenderLayer> LAYERS = IntStream
            .rangeClosed(0, Math.round((MAX_HITBOX_THICKNESS - MIN_HITBOX_THICKNESS) / HITBOX_THICKNESS_STEP))
            .mapToObj(index -> create(MIN_HITBOX_THICKNESS + index * HITBOX_THICKNESS_STEP))
            .toList();

    private HitboxLineLayers() {}

    private static int layerIndex(float thickness) {
        int index = Math.round((thickness - MIN_HITBOX_THICKNESS) / HITBOX_THICKNESS_STEP);
        return Math.clamp(index, 0, LAYERS.size() - 1);
    }

    public static float pixelWidth(float thickness) {
        return MIN_HITBOX_THICKNESS + layerIndex(thickness) * HITBOX_THICKNESS_STEP;
    }

    static VertexConsumer vertices(float thickness) {
        return MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers()
                .getBuffer(LAYERS.get(layerIndex(thickness)));
    }

    private static RenderLayer create(float pixels) {
        String name = "hitboxplus_lines_" + pixels;
        int bufferSize = RenderLayer.getLines().getExpectedBufferSize();
        var state = RenderLayer.MultiPhaseParameters.builder()
                .lineWidth(new RenderPhase.LineWidth(OptionalDouble.of(pixels)))
                .layering(RenderPhase.VIEW_OFFSET_Z_LAYERING)
                .target(RenderPhase.ITEM_ENTITY_TARGET);
        //? if >=1.21.5 {
        /^return RenderLayer.of(name, bufferSize, net.minecraft.client.gl.RenderPipelines.LINES, state.build(false));
        ^///?} else {
        return RenderLayer.of(name, net.minecraft.client.render.VertexFormats.LINES,
                net.minecraft.client.render.VertexFormat.DrawMode.LINES, bufferSize, state
                        .program(RenderPhase.LINES_PROGRAM)
                        .transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
                        .writeMaskState(RenderPhase.ALL_MASK)
                        .cull(RenderPhase.DISABLE_CULLING)
                        .build(false));
        //?}
    }
}
*///?}
