package io.github.pingisfun.hitboxplus.runtime;

import io.github.pingisfun.hitboxplus.config.HitboxColorConfig;
import io.github.pingisfun.hitboxplus.config.HitboxPattern;

public record ResolvedHitboxStyle(
        int opaqueArgb,
        boolean showHitbox,
        float hitboxThickness,
        HitboxPattern hitboxPattern,
        boolean showEyeLine,
        int eyeLineArgb,
        boolean showLookDirection,
        int lookDirectionArgb,
        boolean showArrowhead
) {
    public ResolvedHitboxStyle {
        opaqueArgb |= 0xFF000000;
        eyeLineArgb |= 0xFF000000;
        lookDirectionArgb |= 0xFF000000;
        //? if <1.21.11
        /*showArrowhead = false;*/
    }

    public static ResolvedHitboxStyle fromConfig(HitboxColorConfig color) {
        return new ResolvedHitboxStyle(
                color.red << 16 | color.green << 8 | color.blue,
                color.showHitbox, color.hitboxThickness, color.hitboxPattern,
                color.showEyeLine, color.eyeLineColor,
                color.showLookDirection, color.lookDirectionColor, color.showArrowhead
        );
    }

    public ResolvedHitboxStyle withRgb(int rgb) {
        return new ResolvedHitboxStyle(rgb, showHitbox, hitboxThickness, hitboxPattern,
                showEyeLine, eyeLineArgb, showLookDirection, lookDirectionArgb, showArrowhead);
    }
}
