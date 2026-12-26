package io.github.pingisfun.hitboxplus.config;

import io.github.pingisfun.hitboxplus.runtime.ResolvedHitboxStyle;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PreviewGeometryTest {
    private static final PreviewGeometry.Bounds PANEL = new PreviewGeometry.Bounds(17, 29, 194, 210);
    private static final PreviewGeometry.Size PLAYER = PreviewGeometry.Size.of(0.6F, 1.8F, 1.62F);
    private final PreviewGeometry.View view = new PreviewGeometry.View();
    private final HitboxColorConfig config = new HitboxColorConfig(30, 255, 177);

    @Test
    void dragMustStartInsidePreviewAndReleaseKeepsAngle() {
        var initial = view.frame(PANEL, PLAYER);
        assertFalse(view.press(PANEL, 16, 29));
        assertFalse(view.press(PANEL, 211, 50));
        assertFalse(view.drag(40, 40));
        assertEquals(initial, view.frame(PANEL, PLAYER));

        assertTrue(view.press(PANEL, 17, 29));
        assertTrue(view.drag(80, 0));
        var turned = view.frame(PANEL, PLAYER);
        assertNotEquals(initial.rotation(), turned.rotation());
        assertTrue(view.drag(0, 300));
        var tilted = view.frame(PANEL, PLAYER);
        assertNotEquals(turned.rotation(), tilted.rotation());
        assertTrue(view.drag(0, 20));
        assertEquals(tilted, view.frame(PANEL, PLAYER));
        assertTrue(view.release());
        assertFalse(view.drag(50, 50));
        assertEquals(tilted.rotation(), view.frame(new PreviewGeometry.Bounds(0, 0, 140, 120), PLAYER).rotation());
    }

    @Test
    void rotatedCornersAndLookLineStayInPanelAndUseTheModelTransform() {
        assertEquals(PLAYER, PreviewGeometry.Size.of(0, Float.NaN, 0));
        view.press(PANEL, 40, 50);
        for (var size : List.of(PLAYER, PreviewGeometry.Size.of(0.5F, 0.5F, 0.1F),
                PreviewGeometry.Size.of(16, 8, 6))) {
            for (int i = 0; i < 12; i++) {
                view.drag(30, i % 2 == 0 ? 75 : -85);
                var frame = view.frame(PANEL, size);
                var corner = new Vector3f(size.width() / 2, size.height(), -size.width() / 2);
                var projected = frame.project(corner.x, corner.y, corner.z);
                var model = corner.rotate(frame.rotation()).add(frame.translation()).mul(frame.scale())
                        .add(PANEL.x() + PANEL.width() / 2F, PANEL.y() + PANEL.height() / 2F, 0);
                assertTrue(projected.equals(model, 0.0001F));
                for (var line : draw(frame)) {
                    assertTrue(PANEL.contains(line.x1, line.y1));
                    assertTrue(PANEL.contains(line.x2, line.y2));
                }
            }
        }
    }

    @Test
    void solidBoxRendersBehindAndInFrontOfModelWithConfiguredColorAndThickness() {
        config.showEyeLine = config.showLookDirection = false;
        config.hitboxThickness = 4;
        var lines = new ArrayList<Line>();
        view.frame(PANEL, PLAYER).draw(ResolvedHitboxStyle.fromConfig(config),
                (x1, y1, x2, y2, width, color) -> lines.add(new Line(x1, y1, x2, y2, width, color)),
                () -> assertEquals(3, lines.size()),
                (x1, y1, x2, y2, width, color) -> lines.add(new Line(x1, y1, x2, y2, width, color)));
        assertEquals(12, lines.size());
        assertTrue(lines.stream().allMatch(line -> line.width == 4 && line.color == 0xFF1EFFB1));
    }

    @Test
    void dottedBoxHasGapsAndEyeAndLookLinesAreIndependent() {
        var frame = view.frame(PANEL, PLAYER);
        config.hitboxPattern = HitboxPattern.DOTTED;
        config.hitboxThickness = 3.5F;
        config.showEyeLine = config.showLookDirection = false;
        var dotted = draw(frame);
        assertTrue(dotted.stream().allMatch(line -> line.width == 3.5F));
        assertEquals(8 * 2 + 4 * 6, dotted.size());
        assertTrue(dotted.get(0).x2 != dotted.get(1).x1 || dotted.get(0).y2 != dotted.get(1).y1);

        config.showHitbox = false;
        assertTrue(draw(frame).isEmpty());
        config.showEyeLine = true;
        var eyes = draw(frame);
        assertEquals(4, eyes.size());
        assertTrue(eyes.stream().allMatch(line -> line.color == 0xFFFF0000 && line.width == 2.5F));
        config.showEyeLine = false;
        config.showLookDirection = true;
        var look = draw(frame);
        assertEquals(1, look.size());
        assertEquals(0xFF0000FF, look.get(0).color);
        assertEquals(2.5F, look.get(0).width);
        assertEquals(frame.project(0, PLAYER.eyeHeight(), 0).y, look.get(0).y1);
    }

    private List<Line> draw(PreviewGeometry.Frame frame) {
        var lines = new ArrayList<Line>();
        PreviewGeometry.Stroke stroke = (x1, y1, x2, y2, width, color) ->
                lines.add(new Line(x1, y1, x2, y2, width, color));
        frame.draw(ResolvedHitboxStyle.fromConfig(config), stroke, () -> {}, stroke);
        return lines;
    }

    private record Line(float x1, float y1, float x2, float y2, float width, int color) {}
}
