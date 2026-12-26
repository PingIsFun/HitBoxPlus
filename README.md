# HitBoxPlus

[![Latest GitHub release](https://img.shields.io/github/v/release/PingIsFun/HitBoxPlus?logo=github&label=release&color=3584e4)](https://github.com/PingIsFun/HitBoxPlus/releases/latest)
[![Modrinth downloads](https://img.shields.io/modrinth/dt/nbkDyHgy?logo=modrinth&label=downloads&color=1bd96a)](https://modrinth.com/mod/hitboxplus)
[![Minecraft 1.21 through 26.4.1](https://img.shields.io/badge/Minecraft-1.21%E2%80%9326.4.1-62a34b)](#installation)
[![Fabric Loader](https://img.shields.io/badge/loader-Fabric-e0c99a)](https://fabricmc.net/use/installer/)
[![Release build status](https://img.shields.io/github/actions/workflow/status/PingIsFun/HitBoxPlus/build-release-artifacts.yml?label=build&logo=githubactions)](https://github.com/PingIsFun/HitBoxPlus/actions/workflows/build-release-artifacts.yml)
[![MIT license](https://img.shields.io/github/license/PingIsFun/HitBoxPlus?color=8267ce)](LICENSE)

HitBoxPlus is a client-side Fabric mod that lets you customize Minecraft’s debug hitboxes for players, groups, and individual entity types. Choose solid or dotted outlines, adjust their thickness, and set separate colors for the hitbox, eye line, and look direction.

![A cow with a dotted cyan hitbox, a creeper with a red hitbox, yellow eye line and cyan arrow, and a pig with a yellow hitbox](docs/screenshots/hitboxes.png)

## Installation

HitBoxPlus 1.0.2 builds a separate Fabric JAR for each supported Minecraft release.

| Minecraft | Game Java version |
| --- | --- |
| 1.21 through 1.21.11 | 21 |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 | 25 |

Install the JAR matching your Minecraft version with Fabric API and YetAnotherConfigLib (YACL).

## Customizing hitboxes

Press **B** in-game to open HitBox+ settings. To change the shortcut, go to **Options → Controls → Key Binds → HitBox+**. You can also open settings through Mod Menu if installed.

To give creepers their own style, open **Entities**, select **Add** beside **Creeper**, then choose **Edit** under **Active overrides**. Enable Minecraft’s debug hitboxes to see the result in your world.

| Choose an entity | Preview its style |
| --- | --- |
| ![Entities tab with Edit highlighted for Creeper](docs/screenshots/entities.png) | ![Style editor showing the creeper’s red outline, yellow eye line, and cyan look direction](docs/screenshots/style-editor.png) |

Drag the preview with the left mouse button to rotate it. In a world, the preview shows a sample entity. From the main menu or when the model is unavailable, it shows the wireframe alone.

**Eye line** marks eye height on living entities. **Look direction** shows where the entity is facing. On Minecraft 1.21.11 and later, turn off **Show arrowhead** to keep just the direction line.

## Building

Install JDK 25 for Gradle and Fabric Loom. Run `./gradlew buildAndCollect` to test and package every target, or `./gradlew :26.4.1:buildAndCollect` for one version. Installable JARs are in `build/libs/1.0.2/`. The `-sources.jar` files are for development.

Stonecutter uses 26.4.1 as the active development version. The 26.x targets share the sources under `src/main/26.1` and tests under `src/test/26.1`.

## Modrinth release notes

Before tagging a release, replace [CHANGELOG.md](CHANGELOG.md) with the Markdown notes for that release only. The build saves the tagged file with the release metadata. Each Minecraft build published to Modrinth displays those same notes.

## Local client tests

Run all Stonecutter targets sequentially or select one Minecraft release.

```sh
python3 scripts/test-clients.py
python3 scripts/test-clients.py --version 1.21.5
```

The runner uses the Gradle wrapper, JDK 25, Linux, Python 3.9+ with Pillow and NumPy, `xvfb-run`, Xvfb, and xauth. Install the graphics drivers needed to run Minecraft on the virtual display. On Ubuntu, `sudo apt install python3-pil python3-numpy xvfb xauth libgl1-mesa-dri mesa-vulkan-drivers` provides the test dependencies. The runner also searches `.gradle/client-tests/usr/bin` for a locally unpacked Xvfb package.

Each client starts on a virtual display with DevAuth disabled, a temporary game directory, and a test-only Fabric mod from `src/clientTest`. It reaches the title screen, creates a singleplayer world, and looks at a stationary armor stand from four blocks away. The test changes HitBox+ settings in memory and captures eight 1280×720 screenshots.

| Frame | Expected result |
| --- | --- |
| `off` | Debug hitboxes off, armor stand visible |
| `solid` | Continuous magenta edges on both sides |
| `dotted` | Repeated gaps in both magenta edges |
| `hidden` | Debug hitboxes on, outline hidden, edges match the off frame |
| `vanilla` | HitBox+ disabled, white vanilla outline restored |
| `indicators` | Cyan eye line and yellow look direction, with an arrowhead on 1.21.11 and later |
| `line` | Yellow look direction alone, with the eye line and arrowhead disabled |
| `preview` | The Style editor shows a pending magenta player outline in the right pane |

After the world screenshots, the test presses **B**, opens the default style, changes the color and thickness, rotates the preview, and captures it with the color picker open. It checks that solid, dotted, and preview edges are all four pixels wide at GUI scale 2 and that Cancel preserves the original settings.

After Gradle prepares the clients, each launch has a three-minute timeout. The runner continues to the next version after a failure. The command exits nonzero for failures, infrastructure errors, or inconclusive screenshots. Ordinary builds and `runClient` do not load the test mod.

Open `build/reports/client-tests/<timestamp>/report.md` for results and links to the screenshots, console output, game logs, and any crash reports. `summary.json` includes the checks and pixel measurements. Each edge measurement records the number of occupied rows and internal gaps on the left and right sides. Temporary worlds and configuration files are discarded.
