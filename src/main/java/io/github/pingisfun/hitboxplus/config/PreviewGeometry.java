package io.github.pingisfun.hitboxplus.config;

import io.github.pingisfun.hitboxplus.runtime.ResolvedHitboxStyle;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class PreviewGeometry {
    static final String PLAYER = "minecraft:player";
    private static final float VANILLA_LINE_PIXELS = 2.5F;
    private static final float LOOK_LENGTH = 2;
    private static final float ARROW_SIZE = LOOK_LENGTH * 0.1F;
    private static final float EYE_HALF_HEIGHT = 0.01F;

    static String example(EntityGroup group) {
        return "minecraft:" + switch (group) {
            case PASSIVE -> "cow";
            case HOSTILE -> "zombie";
            case BOSS -> "wither";
            case PROJECTILE -> "arrow";
            case EFFECT -> "evoker_fangs";
            case VEHICLE -> "minecart";
            case MISC -> "armor_stand";
        };
    }

    record Size(float width, float height, float eyeHeight, boolean living) {
        static Size of(float width, float height, float eyeHeight) {
            return of(width, height, eyeHeight, true);
        }

        static Size of(float width, float height, float eyeHeight, boolean living) {
            if (!Float.isFinite(width) || !Float.isFinite(height) || width <= 0 || height <= 0) {
                return new Size(0.6F, 1.8F, 1.62F, living);
            }
            return new Size(width, height, Float.isFinite(eyeHeight) ? eyeHeight : height / 2, living);
        }

        static boolean hasEyes(String id, EntityGroup group) {
            return switch (group) {
                case PROJECTILE, EFFECT, VEHICLE -> false;
                case MISC -> id.equals("minecraft:armor_stand") || id.equals("minecraft:mannequin");
                case null, default -> true;
            };
        }
    }

    record Bounds(int x, int y, int width, int height) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }
    }

    static final class View {
        private float yaw = 32;
        private float pitch = 14;
        private boolean dragging;

        boolean press(Bounds bounds, double x, double y) {
            dragging = bounds != null && bounds.contains(x, y);
            return dragging;
        }

        boolean drag(double dx, double dy) {
            if (!dragging) return false;
            yaw = (yaw + (float) dx) % 360;
            pitch = Math.clamp(pitch + (float) dy, -80, 80);
            return true;
        }

        boolean release() {
            if (!dragging) return false;
            dragging = false;
            return true;
        }

        Frame frame(Bounds bounds, Size size, ResolvedHitboxStyle style) {
            // GUI coordinates point down. A standing entity faces +Z at zero yaw.
            Quaternionf rotation = new Quaternionf()
                    .rotationX((float) Math.toRadians(pitch))
                    .rotateY((float) Math.toRadians(-yaw))
                    .rotateX((float) Math.PI);
            float diameter = (float) Math.hypot(size.height, Math.sqrt(2) * size.width);
            // Small entities such as arrows and evoker fangs extend well beyond their box.
            float radius = Math.max(1.75F, diameter) / 2;
            var translation = new Vector3f(0, -size.height / 2, 0).rotate(rotation);
            // Fit the whole two-block look vector, moving the model and wireframe together.
            float extraX = 0;
            float extraY = 0;
            if (style.showLookDirection()) {
                var tip = new Vector3f(0, size.eyeHeight - size.height / 2, LOOK_LENGTH).rotate(rotation);
                float margin = style.showArrowhead() ? ARROW_SIZE : 0;
                extraX = Math.copySign(Math.max(0, Math.abs(tip.x) + margin - radius), tip.x);
                extraY = Math.copySign(Math.max(0, Math.abs(tip.y) + margin - radius), tip.y);
                translation.add(-extraX / 2, -extraY / 2, 0);
            }
            float scale = Math.min(Math.max(1, bounds.width - 16) / (radius * 2 + Math.abs(extraX)),
                    Math.max(1, bounds.height - 16) / (radius * 2 + Math.abs(extraY)));
            return new Frame(bounds, size, rotation, translation, scale);
        }
    }

    @FunctionalInterface
    interface Stroke {
        // Endpoints are GUI coordinates. Minecraft measures line widths in framebuffer pixels.
        void draw(float x1, float y1, float x2, float y2, float pixels, int argb);
    }

    record Frame(Bounds bounds, Size size, Quaternionf rotation, Vector3f translation, float scale) {
        Vector3f project(float x, float y, float z) {
            return new Vector3f(x, y, z).rotate(rotation).add(translation).mul(scale)
                    .add(bounds.x + bounds.width / 2F, bounds.y + bounds.height / 2F, 0);
        }

        void draw(ResolvedHitboxStyle style, Stroke rear, Runnable renderModel, Stroke front) {
            Vector3f[] bottom = ring(0);
            Vector3f[] top = ring(size.height);
            boolean eyes = style.showEyeLine() && size.living;
            Vector3f[] eyeBottom = eyes ? ring(size.eyeHeight - EYE_HALF_HEIGHT) : null;
            Vector3f[] eyeTop = eyes ? ring(size.eyeHeight + EYE_HALF_HEIGHT) : null;
            // The three edges meeting at the farthest corner sit behind the model.
            int far = 0;
            for (int i = 1; i < 4; i++) {
                if (bottom[i].z > bottom[far].z) far = i;
            }
            boolean topBehind = top[0].z > bottom[0].z;
            drawLayer(style, rear, bottom, top, eyeBottom, eyeTop, far, topBehind, true);
            renderModel.run();
            drawLayer(style, front, bottom, top, eyeBottom, eyeTop, far, topBehind, false);
        }

        private void drawLayer(ResolvedHitboxStyle style, Stroke stroke, Vector3f[] bottom, Vector3f[] top,
                               Vector3f[] eyeBottom, Vector3f[] eyeTop, int far, boolean topBehind, boolean behind) {
            for (int i = 0; i < 4; i++) {
                int next = (i + 1) % 4;
                boolean farSide = i == far || next == far;
                if (style.showHitbox()) {
                    if (behind == (farSide && !topBehind)) edge(bottom[i], bottom[next], size.width, style, stroke);
                    if (behind == (farSide && topBehind)) edge(top[i], top[next], size.width, style, stroke);
                    if (behind == (i == far)) edge(bottom[i], top[i], size.height, style, stroke);
                }
                if (eyeBottom != null) {
                    if (behind == farSide) {
                        line(stroke, eyeBottom[i], eyeBottom[next], style.eyeLineArgb());
                        line(stroke, eyeTop[i], eyeTop[next], style.eyeLineArgb());
                    }
                    if (behind == (i == far)) line(stroke, eyeBottom[i], eyeTop[i], style.eyeLineArgb());
                }
            }
            if (style.showLookDirection()) {
                Vector3f start = project(0, size.eyeHeight, 0);
                Vector3f tip = project(0, size.eyeHeight, LOOK_LENGTH);
                if (behind != (tip.z > start.z)) return;
                int color = style.lookDirectionArgb();
                line(stroke, start, tip, color);
                if (style.showArrowhead()) {
                    float z = LOOK_LENGTH - ARROW_SIZE;
                    line(stroke, project(ARROW_SIZE, size.eyeHeight, z), tip, color);
                    line(stroke, project(-ARROW_SIZE, size.eyeHeight, z), tip, color);
                    line(stroke, project(0, size.eyeHeight + ARROW_SIZE, z), tip, color);
                    line(stroke, project(0, size.eyeHeight - ARROW_SIZE, z), tip, color);
                }
            }
        }

        private static void line(Stroke stroke, Vector3f start, Vector3f end, int color) {
            stroke.draw(start.x, start.y, end.x, end.y, VANILLA_LINE_PIXELS, color);
        }

        private Vector3f[] ring(float y) {
            float r = size.width / 2;
            return new Vector3f[]{project(-r, y, -r), project(r, y, -r), project(r, y, r), project(-r, y, r)};
        }

        private static void edge(Vector3f start, Vector3f end, float length, ResolvedHitboxStyle style, Stroke stroke) {
            float thickness = style.hitboxThickness();
            int color = style.opaqueArgb();
            if (style.hitboxPattern() == HitboxPattern.FULL) {
                stroke.draw(start.x, start.y, end.x, end.y, thickness, color);
                return;
            }
            // Match the in-world dash spacing while keeping gaps legible on small previews.
            int count = Math.clamp(Math.round(length / 0.30F), 2, 32);
            float dx = (end.x - start.x) / count;
            float dy = (end.y - start.y) / count;
            for (int i = 0; i < count; i++) {
                stroke.draw(start.x + dx * i, start.y + dy * i,
                        start.x + dx * (i + 0.6F), start.y + dy * (i + 0.6F), thickness, color);
            }
        }
    }
}
