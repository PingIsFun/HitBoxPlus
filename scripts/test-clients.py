#!/usr/bin/env python3
"""Launch real HitBox+ clients sequentially on a virtual X display."""

import argparse
import json
import os
from pathlib import Path
import re
import shutil
import signal
import subprocess
import tempfile
import time

import numpy as np
from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
GRADLE = ["./gradlew", "--console=plain", "--max-workers=4", "-Pdevauth.enabled=false"]
FRAMES = ("off", "solid", "dotted", "hidden", "vanilla", "indicators", "line")
THICKNESS = 4
STAGES = ("launch", "menu", "world", *FRAMES, "config", "preview", "shutdown")
OPTIONS = """onboardAccessibility:false
showAutosaveIndicator:false
pauseOnLostFocus:false
tutorialStep:none
renderDistance:4
simulationDistance:5
maxFps:60
guiScale:2
chatVisibility:2
"""


def targets():
    settings = (ROOT / "settings.gradle.kts").read_text()
    versions = re.search(r"\bversions\(([^)]*)\)", settings)
    names = re.findall(r'"(\d+(?:\.\d+)+)"', versions[1]) if versions else []
    if not names:
        raise ValueError("Cannot find Stonecutter versions in settings.gradle.kts")
    return names


def edge_widths(mask):
    """Measure each uninterrupted horizontal run, including runs at either end of a row."""
    padded = np.pad(np.atleast_2d(mask), ((0, 0), (1, 1)))
    transitions = np.flatnonzero(np.diff(padded, axis=1))
    return transitions[1::2] - transitions[::2]


def inspect_frame(path, baseline, version):
    with Image.open(path) as image:
        if image.size != (1280, 720):
            raise ValueError(f"Unexpected screenshot size {image.size}")
        if path.stem in ("indicators", "line"):
            rgb = np.asarray(image.convert("RGB").crop((340, 210, 940, 510)))
            r, g, b = rgb.transpose(2, 0, 1)
            eyes = (r < 60) & (g > 200) & (b > 200)
            look = (r > 200) & (g > 200) & (b < 60)
            metrics = {"eye_pixels": int(eyes.sum()), "look_pixels": int(look.sum()),
                       "look_rows": int(look.any(axis=1).sum())}
            # The stand looks horizontally across the screen. Only an arrowhead spans many rows.
            has_arrow = path.stem == "indicators" and tuple(map(int, version.split("."))) >= (1, 21, 11)
            shape = metrics["look_rows"] >= 40 if has_arrow else metrics["look_rows"] <= 5
            passed = shape and (eyes.sum() > 80 if path.stem == "indicators" else not eyes.any()) and look.sum() > 220
            return rgb, bool(passed), metrics
        # Keep the armor stand and gray wall, excluding chat, hand, hotbar and sky.
        rgb = np.asarray(image.convert("RGB").crop((550, 210, 730, 510)), dtype=np.int16)
    r, g, b = rgb.transpose(2, 0, 1)
    wood = (r > 65) & (r > g + 10) & (g > b + 15)
    if wood[30:265, 70:110].sum() < 1500:
        raise ValueError("Stationary armor stand not visible in the expected position")

    pink = (r > 160) & (b > 160) & (g < 95)
    white = (r > 190) & (g > 190) & (b > 190)
    changed = None if baseline is None else np.max(np.abs(rgb - baseline), axis=2) > 50

    # At four blocks and normal FOV, both projected front and back edges are
    # 28-37 pixels from the center. Count occupied rows and internal gaps per side.
    def edges(mask):
        result = []
        for strip in (mask[20:270, 46:68], mask[20:270, 112:134]):
            rows = strip.any(axis=1)
            filled = np.flatnonzero(rows)
            gaps = int((np.diff(filled) >= 6).sum())
            result.append((int(rows.sum()), gaps))
        return result

    magenta = edges(pink if changed is None else pink & changed)
    vanilla = edges(white if changed is None else white & changed)
    metrics = {"magenta": magenta, "white": vanilla}
    if changed is not None:
        metrics["changed"] = edges(changed)
    no_white = all(count < 10 for count, _ in vanilla)
    no_magenta = all(count < 10 for count, _ in magenta)
    checks = {
        "off": no_white and no_magenta,
        "solid": no_white and all(count >= 225 and gaps == 0 for count, gaps in magenta),
        "dotted": no_white and all(65 <= count <= 205 and gaps >= 3 for count, gaps in magenta),
        "hidden": changed is not None and all(count < 10 for count, _ in metrics["changed"]),
        "vanilla": no_magenta and all(count >= 210 for count, _ in vanilla),
    }
    passed = checks[path.stem]
    if path.stem in ("solid", "dotted"):
        # Front and back edges meet on some rows. Count isolated strokes on both sides.
        strips = (pink[40:245, 46:68], pink[40:245, 112:134])
        metrics["single_edges"] = [int((edge_widths(strip) == THICKNESS).sum()) for strip in strips]
        passed = passed and all(count >= 20 for count in metrics["single_edges"])
    return rgb, passed, metrics


def check_frames(directory, result):
    baseline = None
    for name in FRAMES:
        path = directory / "screenshots" / f"{name}.png"
        try:
            frame, passed, metrics = inspect_frame(path, baseline, result["version"])
        except (ValueError, OSError) as exc:
            result["checks"][name] = "inconclusive"
            result["errors"].append(f"{name} — {exc}")
            continue
        result["metrics"][name] = metrics
        if name == "off":
            if passed:
                baseline = frame
        elif baseline is None:
            result["checks"][name] = "inconclusive"
            continue
        result["checks"][name] = "pass" if passed else "fail"
        if not passed:
            result["errors"].append(f"{name} — unexpected outline, edge rows and gaps {metrics}")


def check_preview(directory, result):
    try:
        with Image.open(directory / "screenshots" / "preview.png") as image:
            # Only the description pane, excluding the color controller and buttons.
            rgb = np.asarray(image.convert("RGB").crop((860, 90, 1260, 510)))
    except OSError as exc:
        result["checks"]["preview"] = "inconclusive"
        result["errors"].append(f"preview — {exc}")
        return
    r, g, b = rgb.transpose(2, 0, 1)
    pink = (r > 200) & (b > 200) & (g < 60)
    rows = int(pink.any(axis=1).sum())
    # The upright edges cross the middle of the pane. GUI scale 2 must not double their width.
    edges = pink[165:255].all(axis=0)
    widths = edge_widths(edges).tolist()
    result["metrics"]["preview"] = {"magenta_rows": rows, "edge_widths": widths}
    passed = rows >= 200 and len(widths) >= 2 and all(width == THICKNESS for width in widths)
    result["checks"]["preview"] = "pass" if passed else "fail"
    if not passed:
        result["errors"].append(f"preview — expected {THICKNESS} px magenta edges, found {widths} across {rows} rows")


def prepare(versions, log):
    tasks = [f":{v}:{task}" for v in versions for task in ("clientTestJar", "configureClientLaunch")]
    with log.open("w") as stream:
        return subprocess.run([*GRADLE, "--continue", *tasks], cwd=ROOT, stdout=stream,
                              stderr=subprocess.STDOUT).returncode == 0


def launch(version, game, log):
    (game / "mods").mkdir()
    jar = ROOT / "versions" / version / "build/clientTest/hitboxplus-client-test.jar"
    shutil.copy2(jar, game / "mods")
    (game / "options.txt").write_text(OPTIONS)
    env = dict(os.environ, WAYLAND_DISPLAY="", XDG_SESSION_TYPE="x11",
               SDL_VIDEO_DRIVER="x11", LIBGL_ALWAYS_SOFTWARE="1", ALSOFT_DRIVERS="null")
    command = ["xvfb-run", "-a", "-e", "/dev/stderr", "-s", "-screen 0 1600x900x24", *GRADLE,
               f"-Phitboxplus.clientTestDir={game}", f":{version}:runClient"]
    with log.open("w") as stream:
        with subprocess.Popen(command, cwd=ROOT, env=env, stdout=stream, stderr=subprocess.STDOUT,
                              start_new_session=True) as process:
            try:
                return process.wait(timeout=180)
            except (subprocess.TimeoutExpired, KeyboardInterrupt) as exc:
                os.killpg(process.pid, signal.SIGTERM)
                try:
                    process.wait(timeout=10)
                except subprocess.TimeoutExpired:
                    os.killpg(process.pid, signal.SIGKILL)
                if isinstance(exc, KeyboardInterrupt):
                    raise
                return None


def first_error(console):
    for line in console.splitlines():
        if "status=401" in line or "Realms" in line or "InvalidCredentialsException" in line:
            continue
        if re.search(r"Caused by: |^\S+(?:Exception|Error): |: error: |^> Could not |/FATAL\]|^xvfb-run:", line):
            return line.strip()[:400]
    return "See console.log for details"


def assess(version, directory, code):
    console = (directory / "console.log").read_text(errors="replace")
    checks = dict.fromkeys(STAGES, "skipped")
    result = {"version": version, "checks": checks, "metrics": {}, "errors": [], "exit_code": code}
    stages = re.findall(r"HBP_TEST (\w+)", console)
    launch_info = re.search(r"Loading Minecraft (\S+) with Fabric Loader (\S+)", console)
    loaded_mod = re.search(r"^\s*- hitboxplus (\S+)", console, re.MULTILINE)
    mod_info = re.search(r"Initializing HitBoxPlus (\S+) for Minecraft (\S+)", console)
    if launch_info:
        result["loader"] = launch_info[2]
    if mod_info:
        result["mod"] = mod_info[1]
    for stage in ("launch", "menu", "world", "config"):
        checks[stage] = "pass" if stage in stages else "skipped"
    if code != 0 or stages != list(STAGES):
        last = stages[-1] if stages else "startup"
        cause = "180s timeout" if code is None else f"exit {code}"
        result["errors"].append(f"Stopped at {last} ({cause}) — {first_error(console)}")
        checks["shutdown"] = "fail"
        display_error = re.search(r"GLFW error 6554[23]|Failed to initialize GLFW|Failed to create window"
                                  r"|No supported graphics backend|^xvfb-run: error:", console, re.MULTILINE)
        result["status"] = "infrastructure" if display_error or not launch_info else "fail"
    else:
        checks["shutdown"] = "pass"
        if not launch_info or not mod_info or not loaded_mod or launch_info[1] != version or mod_info[2] != version:
            checks["launch"] = "fail"
            result["errors"].append("Could not verify the expected Minecraft and HitBox+ versions")
        elif mod_info[1] != loaded_mod[1]:
            checks["launch"] = "fail"
            result["errors"].append(f"HitBox+ reported {mod_info[1]} but Fabric loaded {loaded_mod[1]}")

    if "off" in stages:
        check_frames(directory, result)
    if "preview" in stages:
        check_preview(directory, result)
    if "status" not in result:
        result["status"] = next((s for s in ("fail", "inconclusive") if s in checks.values()), "pass")
    return result


def run_target(version, directory, prepared):
    directory.mkdir()
    log = directory / "console.log"
    if not prepared and not prepare([version], log):
        raise RuntimeError("Preparation failed — " + first_error(log.read_text(errors="replace")))

    with tempfile.TemporaryDirectory(prefix=f"hitboxplus-{version}-") as tmp:
        game = Path(tmp).resolve()
        try:
            code = launch(version, game, log)
        finally:
            for name in ("logs", "screenshots", "crash-reports"):
                if (game / name).is_dir():
                    shutil.copytree(game / name, directory / name)
    return assess(version, directory, code)


def report(output, results):
    (output / "summary.json").write_text(json.dumps(results, indent=2) + "\n")
    columns = ["Minecraft", "Result", *STAGES, "Logs"]
    passed = sum(result["status"] == "pass" for result in results)
    lines = ["# HitBox+ client tests", "", f"{passed} of {len(results)} completed targets passed.",
             "", "[Preparation log](prepare.log) · [Measurements](summary.json)", "",
             " | ".join(columns), " | ".join(["---"] * len(columns))]
    for result in results:
        version = result["version"]
        cells = [version, result["status"]]
        for stage, status in result["checks"].items():
            png = f"{version}/screenshots/{stage}.png"
            cells.append(f"[{status}]({png})" if (output / png).exists() else status)
        logs = []
        for path in ("console.log", "logs/latest.log", "crash-reports"):
            if (output / version / path).exists():
                logs.append(f"[{Path(path).name}]({version}/{path})")
        lines.append(" | ".join([*cells, " ".join(logs)]))
    for result in results:
        if result["errors"]:
            lines.extend(["", f"## {result['version']}", ""])
            lines.extend(f"- {error}" for error in result["errors"])
    (output / "report.md").write_text("\n".join(lines) + "\n")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    versions = targets()
    parser.add_argument("--version", choices=versions, help="Run one Stonecutter target (default: all)")
    args = parser.parse_args()
    if args.version:
        versions = [args.version]
    # Also support Xvfb unpacked locally without a system installation.
    os.environ["PATH"] += os.pathsep + str(ROOT / ".gradle/client-tests/usr/bin")
    for tool in ("xvfb-run", "Xvfb", "xauth"):
        if not shutil.which(tool):
            parser.error(f"{tool} missing from PATH. Install xvfb and xauth.")
    output = ROOT / "build/reports/client-tests" / time.strftime("%Y%m%d-%H%M%S")
    output.mkdir(parents=True)
    print(f"Preparing {len(versions)} target(s). Report at {output / 'report.md'}", flush=True)
    prepared = prepare(versions, output / "prepare.log")
    results = []
    for version in versions:
        print(f"Testing {version}", flush=True)
        try:
            result = run_target(version, output / version, prepared)
        except (OSError, RuntimeError) as exc:
            result = {"version": version, "status": "infrastructure", "errors": [str(exc)],
                      "checks": dict.fromkeys(STAGES, "skipped")}
        results.append(result)
        report(output, results)
        print(version, result["status"], *result["errors"], flush=True)
    passed = sum(result["status"] == "pass" for result in results)
    print(f"{passed}/{len(results)} passed. Report at {output / 'report.md'}")
    return int(passed != len(results))


if __name__ == "__main__":
    raise SystemExit(main())
