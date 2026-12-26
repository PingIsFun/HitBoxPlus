//? if <1.21.11 {
/*package io.github.pingisfun.hitboxplus.runtime;

import io.github.pingisfun.hitboxplus.config.HitboxPattern;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class LegacyHitboxRenderer {
    private LegacyHitboxRenderer() {}

    public static void draw(MatrixStack matrices, Box box, ResolvedHitboxStyle style) {
        drawBox(matrices.peek(), HitboxLineLayers.vertices(style.hitboxThickness()), box,
                style.opaqueArgb(), style.hitboxPattern());
    }

    public static void drawBox(MatrixStack.Entry entry, VertexConsumer vertices, Box box, int color, HitboxPattern pattern) {
        Vec3d minMinMin = new Vec3d(box.minX, box.minY, box.minZ);
        Vec3d minMinMax = new Vec3d(box.minX, box.minY, box.maxZ);
        Vec3d minMaxMin = new Vec3d(box.minX, box.maxY, box.minZ);
        Vec3d minMaxMax = new Vec3d(box.minX, box.maxY, box.maxZ);
        Vec3d maxMinMin = new Vec3d(box.maxX, box.minY, box.minZ);
        Vec3d maxMinMax = new Vec3d(box.maxX, box.minY, box.maxZ);
        Vec3d maxMaxMin = new Vec3d(box.maxX, box.maxY, box.minZ);
        Vec3d maxMaxMax = new Vec3d(box.maxX, box.maxY, box.maxZ);

        edge(entry, vertices, minMinMin, maxMinMin, color, pattern);
        edge(entry, vertices, minMinMax, maxMinMax, color, pattern);
        edge(entry, vertices, minMaxMin, maxMaxMin, color, pattern);
        edge(entry, vertices, minMaxMax, maxMaxMax, color, pattern);
        edge(entry, vertices, minMinMin, minMinMax, color, pattern);
        edge(entry, vertices, maxMinMin, maxMinMax, color, pattern);
        edge(entry, vertices, minMaxMin, minMaxMax, color, pattern);
        edge(entry, vertices, maxMaxMin, maxMaxMax, color, pattern);
        edge(entry, vertices, minMinMin, minMaxMin, color, pattern);
        edge(entry, vertices, maxMinMin, maxMaxMin, color, pattern);
        edge(entry, vertices, minMinMax, minMaxMax, color, pattern);
        edge(entry, vertices, maxMinMax, maxMaxMax, color, pattern);
    }

    private static void edge(MatrixStack.Entry entry, VertexConsumer vertices, Vec3d start, Vec3d end,
                             int color, HitboxPattern pattern) {
        Vec3d delta = end.subtract(start);
        double length = delta.length();
        if (length == 0) return;
        Vec3d direction = delta.multiply(1 / length);
        if (pattern == HitboxPattern.FULL) {
            line(entry, vertices, start, end, direction, color);
            return;
        }

        for (double distance = 0; distance < length; distance += 0.30D) {
            Vec3d from = start.add(direction.multiply(distance));
            Vec3d to = start.add(direction.multiply(Math.min(distance + 0.18D, length)));
            line(entry, vertices, from, to, direction, color);
        }
    }

    private static void line(MatrixStack.Entry entry, VertexConsumer vertices, Vec3d start, Vec3d end,
                             Vec3d direction, int color) {
        float x = (float) direction.x;
        float y = (float) direction.y;
        float z = (float) direction.z;
        vertices.vertex(entry, (float) start.x, (float) start.y, (float) start.z).color(color).normal(entry, x, y, z);
        vertices.vertex(entry, (float) end.x, (float) end.y, (float) end.z).color(color).normal(entry, x, y, z);
    }
}
*///?}
