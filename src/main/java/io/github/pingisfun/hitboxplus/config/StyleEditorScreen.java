package io.github.pingisfun.hitboxplus.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.gui.DescriptionWithName;
import dev.isxander.yacl3.gui.OptionDescriptionWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.image.ImageRenderer;
import io.github.pingisfun.hitboxplus.runtime.ResolvedHitboxStyle;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import static net.minecraft.network.chat.Component.literal;
//?} else {
/*import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import static net.minecraft.text.Text.literal;
*///?}

import java.awt.Color;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class StyleEditorScreen extends YACLScreen {
    //? if >=26.1 {
    private static final int LEFT_BUTTON = com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
    //?} else {
    /*private static final int LEFT_BUTTON = org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;*/
    //?}

    private final Preview preview;

    private StyleEditorScreen(YetAnotherConfigLib config, Screen parent, Preview preview) {
        super(config, parent);
        this.preview = preview;
    }

    static Screen create(Screen parent, String name, HitboxColorConfig defaults, HitboxColorConfig config, String entityId) {
        Preview preview = new Preview(entityId, defaults, config);
        var yacl = YetAnotherConfigLib.createBuilder()
                .title(literal("HitBox+ - " + name))
                .save(HitBoxPlusConfigManager::save)
                .category(ConfigCategory.createBuilder()
                        .name(literal("Style"))
                        .group(OptionGroup.createBuilder()
                                .name(literal(name))
                                .description(preview.description)
                                .option(preview.color)
                                .option(preview.hitbox)
                                .option(preview.thickness)
                                .option(preview.pattern)
                                .option(preview.eyeLine)
                                .option(preview.eyeLineColor)
                                .option(preview.lookDirection)
                                .option(preview.lookDirectionColor)
                                //? if >=1.21.11
                                .option(preview.arrowhead)
                                .build())
                        .build())
                .build();
        return new StyleEditorScreen(yacl, parent, preview);
    }

    @Override
    protected void init() {
        super.init();
        preview.bounds = null;
        preview.view.release();
        // YACL normally leaves the description pane empty until the first hover.
        for (var child : children()) {
            if (child instanceof OptionDescriptionWidget panel) {
                preview.panel = panel;
                panel.setOptionDescription(DescriptionWithName.of(literal("Preview"), preview.description));
                break;
            }
        }
    }

    private boolean startDrag(double x, double y, int button) {
        return button == LEFT_BUTTON && !popupControllerVisible && preview.view.press(preview.bounds, x, y);
    }

    //? if >=1.21.9 {
    @Override
    //? if >=26.1 {
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
    //?} else {
    /*public boolean mouseClicked(net.minecraft.client.gui.Click event, boolean doubleClick) {*/
    //?}
        return startDrag(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    //? if >=26.1 {
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
    //?} else {
    /*public boolean mouseDragged(net.minecraft.client.gui.Click event, double dx, double dy) {*/
    //?}
        return (event.button() == LEFT_BUTTON && preview.view.drag(dx, dy))
                || super.mouseDragged(event, dx, dy);
    }

    @Override
    //? if >=26.1 {
    public boolean mouseReleased(MouseButtonEvent event) {
    //?} else {
    /*public boolean mouseReleased(net.minecraft.client.gui.Click event) {*/
    //?}
        return (event.button() == LEFT_BUTTON && preview.view.release()) || super.mouseReleased(event);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double x, double y, int button) {
        return startDrag(x, y, button) || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return (button == LEFT_BUTTON && preview.view.drag(dx, dy))
                || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return (button == LEFT_BUTTON && preview.view.release()) || super.mouseReleased(x, y, button);
    }
    *///?}

    @Override
    public void removed() {
        preview.close();
        super.removed();
    }

    private static final class Preview implements ImageRenderer {
        private final PreviewGeometry.View view = new PreviewGeometry.View();
        private final PreviewModel model;
        private final OptionDescription description;
        private final Option<Color> color;
        private final Option<Boolean> hitbox;
        private final Option<Float> thickness;
        private final Option<HitboxPattern> pattern;
        private final Option<Boolean> eyeLine;
        private final Option<Color> eyeLineColor;
        private final Option<Boolean> lookDirection;
        private final Option<Color> lookDirectionColor;
        private final Option<Boolean> arrowhead;
        private OptionDescriptionWidget panel;
        private PreviewGeometry.Bounds bounds;

        private Preview(String entityId, HitboxColorConfig defaults, HitboxColorConfig config) {
            model = new PreviewModel(entityId);
            description = OptionDescription.createBuilder().customImage(this).build();
            color = colorOption("Color", defaults.toAwtColor(), config::toAwtColor, config::setAwtColor);
            hitbox = Option.<Boolean>createBuilder()
                    .name(literal("Show hitbox"))
                    .description(description)
                    .binding(defaults.showHitbox, () -> config.showHitbox, value -> config.showHitbox = value)
                    .controller(TickBoxControllerBuilder::create)
                    .build();
            thickness = Option.<Float>createBuilder()
                    .name(literal("Thickness"))
                    .description(description)
                    .binding(defaults.hitboxThickness, () -> config.hitboxThickness, value -> config.hitboxThickness = value)
                    .controller(option -> FloatSliderControllerBuilder.create(option)
                            .range(HitboxColorConfig.MIN_HITBOX_THICKNESS, HitboxColorConfig.MAX_HITBOX_THICKNESS)
                            .step(HitboxColorConfig.HITBOX_THICKNESS_STEP)
                            .formatValue(value -> literal(String.format(Locale.ROOT, "%.1f", value))))
                    .build();
            pattern = Option.<HitboxPattern>createBuilder()
                    .name(literal("Pattern"))
                    .description(description)
                    .binding(defaults.hitboxPattern, () -> config.hitboxPattern, value -> config.hitboxPattern = value)
                    .controller(option -> EnumControllerBuilder.create(option)
                            .enumClass(HitboxPattern.class)
                            .formatValue(value -> literal(value.displayName())))
                    .build();
            eyeLine = Option.<Boolean>createBuilder()
                    .name(literal("Eye line"))
                    .description(description)
                    .binding(defaults.showEyeLine, () -> config.showEyeLine, value -> config.showEyeLine = value)
                    .controller(TickBoxControllerBuilder::create)
                    .build();
            eyeLineColor = colorOption("Eye line color", new Color(defaults.eyeLineColor),
                    () -> new Color(config.eyeLineColor), value -> config.eyeLineColor = value.getRGB() & 0xFFFFFF);
            lookDirection = Option.<Boolean>createBuilder()
                    .name(literal("Look direction"))
                    .description(description)
                    .binding(defaults.showLookDirection, () -> config.showLookDirection, value -> config.showLookDirection = value)
                    .controller(TickBoxControllerBuilder::create)
                    .build();
            lookDirectionColor = colorOption("Look direction color", new Color(defaults.lookDirectionColor),
                    () -> new Color(config.lookDirectionColor), value -> config.lookDirectionColor = value.getRGB() & 0xFFFFFF);
            arrowhead = Option.<Boolean>createBuilder()
                    .name(literal("Show arrowhead"))
                    .description(description)
                    .binding(defaults.showArrowhead, () -> config.showArrowhead, value -> config.showArrowhead = value)
                    .controller(TickBoxControllerBuilder::create)
                    .build();
        }

        private Option<Color> colorOption(String name, Color defaultColor, Supplier<Color> get, Consumer<Color> set) {
            return Option.<Color>createBuilder()
                    .name(literal(name))
                    .description(description)
                    .binding(defaultColor, get, set)
                    //? if >=1.21.9 && <1.21.10 {
                    /*.customController(RgbColorController::new)
                    *///?} else {
                    .controller(option -> ColorControllerBuilder.create(option).allowAlpha(false))
                    //?}
                    .build();
        }

        private ResolvedHitboxStyle pendingStyle() {
            return new ResolvedHitboxStyle(color.pendingValue().getRGB(), hitbox.pendingValue(),
                    thickness.pendingValue(), pattern.pendingValue(), eyeLine.pendingValue(),
                    eyeLineColor.pendingValue().getRGB(), lookDirection.pendingValue(),
                    lookDirectionColor.pendingValue().getRGB(), arrowhead.pendingValue());
        }

        @Override
        //? if >=26.1 {
        public int render(GuiGraphicsExtractor context, int x, int y, int width, float delta) {
        //?} else {
        /*public int render(DrawContext context, int x, int y, int width, float delta) {*/
        //?}
            int height = panel == null ? 0 : panel.getY() + panel.getHeight() - y - 10;
            if (width < 24 || height < 36) {
                bounds = null;
                return 0;
            }
            bounds = new PreviewGeometry.Bounds(x, y + 3, width, height - 15);
            var style = pendingStyle();
            var frame = view.frame(bounds, model.size(), style);
            int bottom = bounds.y() + bounds.height();
            context.fill(x, bounds.y(), x + width, bottom, 0xA012151C);
            context.enableScissor(x, bounds.y(), x + width, bottom);
            try {
                frame.draw(style, PreviewModel.stroke(context, true),
                        () -> model.draw(context, frame), PreviewModel.stroke(context, false));
            } finally {
                context.disableScissor();
            }
            PreviewModel.hint(context, x + width / 2, bottom + 3, width);
            return height;
        }

        @Override
        public void close() {
            view.release();
            bounds = null;
            model.close();
        }
    }
}
