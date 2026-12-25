package io.github.pingisfun.hitboxplus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientMixinTest {
    @Test
    void fabricAppliesBothClientMixins() {
        assertMixinApplied(EntityHitboxDebugRenderer.class, "EntityHitboxDebugRendererMixin");
        assertMixinApplied(Minecraft.class, "MinecraftClientMixin");
    }

    private static void assertMixinApplied(Class<?> target, String mixin) {
        String name = "io.github.pingisfun.hitboxplus.mixin." + mixin;
        assertTrue(Arrays.stream(target.getDeclaredMethods())
                .map(method -> method.getAnnotation(MixinMerged.class))
                .anyMatch(merged -> merged != null && merged.mixin().equals(name)),
                () -> name + " did not apply to " + target.getName());
    }
}
