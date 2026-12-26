package io.github.pingisfun.hitboxplus.config;

import io.github.pingisfun.hitboxplus.runtime.ResolvedHitboxStyle;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class PreviewGeometry {
    static final String PLAYER = "minecraft:player";
    private static final float VANILLA_LINE_PIXELS = 2.5F;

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

    record Size(float width, float height, float eyeHeight) {
        static Size of(float width, float height, float eyeHeight) {
            if (!Float.isFinite(width) || !Float.isFinite(height) || width <= 0 || height <= 0) {
                return new Size(0.6F, 1.8F, 1.62F);
            }
            return new Size(width, height, Float.isFinite(eyeHeight) ? Math.clamp(eyeHeight, 0, height) : height / 2);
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

        Frame frame(Bounds bounds, Size size) {
            // GUI coordinates point down. A standing entity faces +Z at zero yaw.
            Quaternionf rotation = new Quaternionf()
                    .rotationX((float) Math.toRadians(pitch))
                    .rotateY((float) Math.toRadians(-yaw))
                    .rotateX((float) Math.PI);
            float diameter = (float) Math.hypot(size.height, Math.sqrt(2) * size.width);
            // Small entities such as arrows and evoker fangs extend well beyond their box.
            float scale = Math.max(1, Math.min(bounds.width, bounds.height) - 16) / Math.max(1.75F, diameter);
            return new Frame(bounds, size, rotation, scale);
        }
    }

    @FunctionalInterface
    interface Stroke {
        // Endpoints are GUI coordinates. Minecraft measures line widths in framebuffer pixels.
        void draw(float x1, float y1, float x2, float y2, float pixels, int argb);
    }

    record Frame(Bounds bounds, Size size, Quaternionf rotation, float scale) {
        Vector3f translation() {
            return new Vector3f(0, -size.height / 2, 0).rotate(rotation);
        }

        Vector3f project(float x, float y, float z) {
            return new Vector3f(x, y - size.height / 2, z).rotate(rotation).mul(scale)
                    .add(bounds.x + bounds.width / 2F, bounds.y + bounds.height / 2F, 0);
        }

        void draw(ResolvedHitboxStyle style, Stroke rear, Runnable renderModel, Stroke front) {
            Vector3f[] bottom = ring(0);
            Vector3f[] top = ring(size.height);
            Vector3f[] eyes = style.showEyeLine() ? ring(size.eyeHeight) : null;
            // The three edges meeting at the farthest corner sit behind the model.
            int far = 0;
            for (int i = 1; i < 4; i++) {
                if (bottom[i].z > bottom[far].z) far = i;
            }
            boolean topBehind = top[0].z > bottom[0].z;
            drawLayer(style, rear, bottom, top, eyes, far, topBehind, true);
            renderModel.run();
            drawLayer(style, front, bottom, top, eyes, far, topBehind, false);
        }

        private void drawLayer(ResolvedHitboxStyle style, Stroke stroke, Vector3f[] bottom, Vector3f[] top,
                               Vector3f[] eyes, int far, boolean topBehind, boolean behind) {
            for (int i = 0; i < 4; i++) {
                int next = (i + 1) % 4;
                boolean farSide = i == far || next == far;
                if (style.showHitbox()) {
                    if (behind == (farSide && !topBehind)) edge(bottom[i], bottom[next], size.width, style, stroke);
                    if (behind == (farSide && topBehind)) edge(top[i], top[next], size.width, style, stroke);
                    if (behind == (i == far)) edge(bottom[i], top[i], size.height, style, stroke);
                }
                if (eyes != null && behind == farSide) {
                    stroke.draw(eyes[i].x, eyes[i].y, eyes[next].x, eyes[next].y, VANILLA_LINE_PIXELS, 0xFFFF0000);
                }
            }
            if (style.showLookDirection()) {
                Vector3f start = project(0, size.eyeHeight, 0);
                Vector3f ray = project(0, size.eyeHeight, 2).sub(start);
                if (behind != (ray.z > 0)) return;
                float fraction = Math.min(1, Math.min(
                        limit(start.x - bounds.x, ray.x, bounds.width),
                        limit(start.y - bounds.y, ray.y, bounds.height)));
                stroke.draw(start.x, start.y, start.x + ray.x * fraction, start.y + ray.y * fraction,
                        VANILLA_LINE_PIXELS, 0xFF0000FF);
            }
        }

        private static float limit(float origin, float distance, int extent) {
            if (distance == 0) return 1;
            return ((distance > 0 ? extent - 5 : 5) - origin) / distance;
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
