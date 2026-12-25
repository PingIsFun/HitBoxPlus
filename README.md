# HitBoxPlus

A client-side Fabric mod for customizing Minecraft entity hitbox colors.

HitBoxPlus 1.0.1 builds a separate Fabric JAR for each supported Minecraft release.

| Minecraft | Game Java version |
| --- | --- |
| 1.21 through 1.21.11 | 21 |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 | 25 |

Install the JAR matching your Minecraft version with Fabric API and YetAnotherConfigLib (YACL). Mod Menu is optional and provides access to the settings screen.

## Building

Install JDK 25 for Gradle and Fabric Loom. Run `./gradlew buildAndCollect` to test and package every target, or `./gradlew :26.4.1:buildAndCollect` for one version. Installable JARs are in `build/libs/1.0.1/`. The `-sources.jar` files are for development.

Stonecutter uses 26.4.1 as the active development version. The 26.x targets share the sources under `src/main/26.1` and tests under `src/test/26.1`.
