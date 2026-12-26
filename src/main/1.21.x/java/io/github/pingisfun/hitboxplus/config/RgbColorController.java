//? if >=1.21.9 && <1.21.10 {
/*package io.github.pingisfun.hitboxplus.config;

import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ColorController;
import dev.isxander.yacl3.gui.controllers.ColorPickerWidget;

import java.awt.Color;

final class RgbColorController extends ColorController {
    RgbColorController(Option<Color> option) {
        super(option, false);
    }

    @Override
    public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> dimension) {
        return new ColorControllerElement(this, screen, dimension) {
            @Override
            public ColorPickerWidget createColorPicker() {
                return new RgbPicker(RgbColorController.this, screen, this);
            }
        };
    }

    private static final class RgbPicker extends ColorPickerWidget {
        private RgbPicker(ColorController controller, YACLScreen screen, ColorControllerElement entry) {
            super(controller, screen, entry.getDimension(), entry);
            // YACL 3.8.0 checks the hidden alpha slider for hover even with alpha disabled.
            alphaGradientDim = Dimension.ofInt(-1, -1, 0, 0);
        }
    }
}
*///?}
