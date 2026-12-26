package io.github.pingisfun.hitboxplus.config;

import io.github.pingisfun.hitboxplus.HitBoxPlus;
import io.github.pingisfun.hitboxplus.data.EntityGroupData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.EvokerFangs;
//? if >=26.2 {
import static net.minecraft.world.entity.EntityTypes.EVOKER_FANGS;
//?} else {
/*import static net.minecraft.world.entity.EntityType.EVOKER_FANGS;*/
//?}
import org.joml.Quaternionf;

final class PreviewModel {
    private final String id;
    private final EntityType<?> type;
    private final PreviewGeometry.Size fallback;
    private ClientLevel world;
    private Entity entity;

    PreviewModel(String id) {
        this.id = id;
        var key = Identifier.tryParse(id);
        type = key != null && BuiltInRegistries.ENTITY_TYPE.containsKey(key)
                ? BuiltInRegistries.ENTITY_TYPE.getValue(key) : null;
        var dimensions = type == null ? null : type.getDimensions();
        fallback = dimensions == null ? PreviewGeometry.Size.of(0, 0, 0)
                : PreviewGeometry.Size.of(dimensions.width(), dimensions.height(), dimensions.eyeHeight(),
                        PreviewGeometry.Size.hasEyes(id, EntityGroupData.ENTITY_GROUPS.get(type)));
    }

    PreviewGeometry.Size size() {
        var client = Minecraft.getInstance();
        if (world != client.level) {
            close();
            world = client.level;
            if (world != null && type != null) {
                try {
                    entity = create(client);
                    if (entity != null) {
                        // Detached entities never receive a network ID from the level.
                        entity.setId(-1);
                        // Constructors can randomize head yaw. Match the preview's +Z look vector.
                        entity.setYRot(0);
                        entity.setXRot(0);
                        entity.setYBodyRot(0);
                        entity.setYHeadRot(0);
                    }
                } catch (RuntimeException e) {
                    unavailable(e);
                }
            }
        }
        return entity == null ? fallback
                : PreviewGeometry.Size.of(entity.getBbWidth(), entity.getBbHeight(), entity.getEyeHeight(),
                        entity instanceof LivingEntity);
    }

    private Entity create(Minecraft client) {
        if (id.equals(PreviewGeometry.PLAYER)) {
            return client.player == null ? null : new RemotePlayer(world, client.player.getGameProfile());
        }
        if (id.equals("minecraft:evoker_fangs")) {
            // The default pose is invisible until the server triggers an attack.
            return new EvokerFangs(EVOKER_FANGS, world) {
                @Override
                public float getAnimationProgress(float delta) {
                    return 0.4F;
                }
            };
        }
        return type.create(world, EntitySpawnReason.LOAD);
    }

    void draw(GuiGraphicsExtractor context, PreviewGeometry.Frame frame) {
        if (entity == null) return;
        try {
            var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
            var bounds = frame.bounds();
            var state = dispatcher.getRenderer(entity).createRenderState(entity, 1);
            state.lightCoords = 0xF000F0;
            state.shadowPieces.clear();
            state.outlineColor = 0;
            state.nameTag = null;
            context.entity(state, frame.scale(), frame.translation(), frame.rotation(), new Quaternionf(),
                    bounds.x(), bounds.y(), bounds.x() + bounds.width(), bounds.y() + bounds.height());
        } catch (RuntimeException e) {
            unavailable(e);
        }
    }

    private void unavailable(RuntimeException exception) {
        HitBoxPlus.LOGGER.debug("Using a wireframe preview for {}", id, exception);
        entity = null;
    }

    void close() {
        entity = null;
        world = null;
    }

    static PreviewGeometry.Stroke stroke(GuiGraphicsExtractor context, boolean behind) {
        int guiScale = Minecraft.getInstance().getWindow().getGuiScale();
        return (x1, y1, x2, y2, pixels, color) -> {
            float width = pixels / guiScale;
            float length = (float) Math.hypot(x2 - x1, y2 - y1);
            if (length < 0.01F) return;
            float angle = (float) Math.atan2(y2 - y1, x2 - x1);
            var matrices = context.pose();
            matrices.pushMatrix();
            matrices.translate(x1, y1).rotate(angle).translate(0, -width / 2).scale(length, width);
            context.fill(0, 0, 1, 1, color);
            matrices.popMatrix();
        };
    }

    static void hint(GuiGraphicsExtractor context, int x, int y, int width) {
        var font = Minecraft.getInstance().font;
        String hint = "Drag to rotate";
        if (font.width(hint) <= width) {
            context.centeredText(font, hint, x, y, 0xFFB4BDC8);
        }
    }
}
