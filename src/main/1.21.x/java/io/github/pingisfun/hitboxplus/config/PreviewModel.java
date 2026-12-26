package io.github.pingisfun.hitboxplus.config;

import io.github.pingisfun.hitboxplus.HitBoxPlus;
import io.github.pingisfun.hitboxplus.data.EntityGroupData;
//? if <1.21.11
/*import io.github.pingisfun.hitboxplus.runtime.HitboxLineLayers;*/
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.EvokerFangsEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;

final class PreviewModel {
    private final String id;
    private final EntityType<?> type;
    private final PreviewGeometry.Size fallback;
    private ClientWorld world;
    private Entity entity;

    PreviewModel(String id) {
        this.id = id;
        var key = Identifier.tryParse(id);
        type = key != null && Registries.ENTITY_TYPE.containsId(key)
                ? Registries.ENTITY_TYPE.get(key) : null;
        var dimensions = type == null ? null : type.getDimensions();
        fallback = dimensions == null ? PreviewGeometry.Size.of(0, 0, 0)
                : PreviewGeometry.Size.of(dimensions.width(), dimensions.height(), dimensions.eyeHeight(),
                        PreviewGeometry.Size.hasEyes(id, EntityGroupData.ENTITY_GROUPS.get(type)));
    }

    PreviewGeometry.Size size() {
        var client = MinecraftClient.getInstance();
        if (world != client.world) {
            close();
            world = client.world;
            if (world != null && type != null) {
                try {
                    entity = create(client);
                    if (entity != null) {
                        // Constructors can randomize head yaw. Match the preview's +Z look vector.
                        entity.setYaw(0);
                        entity.setPitch(0);
                        entity.setBodyYaw(0);
                        entity.setHeadYaw(0);
                    }
                } catch (RuntimeException e) {
                    unavailable(e);
                }
            }
        }
        return entity == null ? fallback
                : PreviewGeometry.Size.of(entity.getWidth(), entity.getHeight(), entity.getStandingEyeHeight(),
                        entity instanceof LivingEntity);
    }

    private Entity create(MinecraftClient client) {
        if (id.equals(PreviewGeometry.PLAYER)) {
            return client.player == null ? null : new OtherClientPlayerEntity(world, client.player.getGameProfile());
        }
        if (id.equals("minecraft:evoker_fangs")) {
            // The default pose is invisible until the server triggers an attack.
            return new EvokerFangsEntity(EntityType.EVOKER_FANGS, world) {
                @Override
                public float getAnimationProgress(float delta) {
                    return 0.4F;
                }
            };
        }
        //? if >=1.21.2 {
        return type.create(world, net.minecraft.entity.SpawnReason.LOAD);
        //?} else {
        /*return type.create(world);*/
        //?}
    }

    void draw(DrawContext context, PreviewGeometry.Frame frame) {
        if (entity == null) return;
        try {
            var dispatcher = MinecraftClient.getInstance().getEntityRenderDispatcher();
            var bounds = frame.bounds();
            //? if >=1.21.6 {
            var state = dispatcher.getRenderer(entity).getAndUpdateRenderState(entity, 1);
            state.displayName = null;
            //? if <1.21.11
            /*state.hitbox = null;*/
            //? if >=1.21.9 {
            state.light = 0xF000F0;
            state.shadowPieces.clear();
            state.outlineColor = 0;
            //?}
            context.addEntity(state, frame.scale(), frame.translation(), frame.rotation(), new Quaternionf(),
                    bounds.x(), bounds.y(), bounds.x() + bounds.width(), bounds.y() + bounds.height());
            //?} else {
            /*var matrices = context.getMatrices();
            matrices.push();
            try {
                matrices.translate(bounds.x() + bounds.width() / 2F, bounds.y() + bounds.height() / 2F, 150);
                matrices.scale(frame.scale(), frame.scale(), -frame.scale());
                var translation = frame.translation();
                matrices.translate(translation.x, translation.y, translation.z);
                matrices.multiply(frame.rotation());
                context.draw();
                //? if >=1.21.5 {
                /^net.minecraft.client.render.DiffuseLighting.enableGuiShaderLighting();
                ^///?} else {
                net.minecraft.client.render.DiffuseLighting.method_34742();
                //?}
                //? if >=1.21.2 {
                /^context.draw(vertices -> renderLegacy(dispatcher.getRenderer(entity), matrices, vertices));
                ^///?} else {
                dispatcher.getRenderer(entity).render(entity, 0, 1, matrices, context.getVertexConsumers(), 0xF000F0);
                //?}
                context.draw();
            } finally {
                matrices.pop();
                net.minecraft.client.render.DiffuseLighting.enableGuiDepthLighting();
            }
            *///?}
        } catch (RuntimeException e) {
            unavailable(e);
        }
    }

    //? if >=1.21.2 && <1.21.6 {
    /*private <S extends net.minecraft.client.render.entity.state.EntityRenderState> void renderLegacy(
            net.minecraft.client.render.entity.EntityRenderer<? super Entity, S> renderer,
            net.minecraft.client.util.math.MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider vertices) {
        S state = renderer.getAndUpdateRenderState(entity, 1);
        state.displayName = null;
        renderer.render(state, matrices, vertices, 0xF000F0);
    }
    *///?}

    private void unavailable(RuntimeException exception) {
        HitBoxPlus.LOGGER.debug("Using a wireframe preview for {}", id, exception);
        entity = null;
    }

    void close() {
        entity = null;
        world = null;
    }

    static PreviewGeometry.Stroke stroke(DrawContext context, boolean behind) {
        float guiScale = (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
        return (x1, y1, x2, y2, pixels, color) -> {
            //? if <1.21.11
            /*pixels = HitboxLineLayers.pixelWidth(pixels);*/
            float width = pixels / guiScale;
            float length = (float) Math.hypot(x2 - x1, y2 - y1);
            if (length < 0.01F) return;
            float angle = (float) Math.atan2(y2 - y1, x2 - x1);
            var matrices = context.getMatrices();
            //? if >=1.21.6 {
            matrices.pushMatrix();
            matrices.translate(x1, y1).rotate(angle).translate(0, -width / 2).scale(length, width);
            context.fill(0, 0, 1, 1, color);
            matrices.popMatrix();
            //?} else {
            /*matrices.push();
            matrices.translate(x1, y1, behind ? 1 : 350);
            matrices.multiply(new Quaternionf().rotateZ(angle));
            matrices.translate(0, -width / 2, 0);
            matrices.scale(length, width, 1);
            context.fill(0, 0, 1, 1, color);
            matrices.pop();
            *///?}
        };
    }

    static void hint(DrawContext context, int x, int y, int width) {
        var font = MinecraftClient.getInstance().textRenderer;
        String hint = "Drag to rotate";
        if (font.getWidth(hint) <= width) {
            context.drawCenteredTextWithShadow(font, hint, x, y, 0xFFB4BDC8);
        }
    }
}
