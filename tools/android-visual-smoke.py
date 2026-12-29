#!/usr/bin/env python3
"""Drive the real installed AEPro through its public UI. Never alter app state or billing."""
import json
import pathlib
import re
import subprocess
import struct
import sys
import time
import xml.etree.ElementTree as ET

OUT = pathlib.Path(sys.argv[1])
OUT.mkdir(parents=True, exist_ok=True)
APP = "com.purdydesign.audioequalizerpro"
DENSITY = 510 / 160
MODES = ["Playlist", "Folders", "Radio", "Web", "Settings", "Podcasts"]
report = {"result": "BLOCKED", "screens": []}
last_size = (1080, 1920)

def adb(*args, timeout=30):
    return subprocess.check_output(["adb", *args], timeout=timeout)

def rotate(value):
    # Force emulator rotation using WindowManager rather than just updating Settings.
    adb("shell", "settings", "put", "system", "accelerometer_rotation", "0")
    adb("shell", "settings", "put", "system", "user_rotation", str(value))
    command = subprocess.run(["adb", "shell", "cmd", "window", "user-rotation", "lock", str(value)],
                             timeout=15, capture_output=True, text=True)
    report.setdefault("rotation_commands", []).append({"rotation": value, "exit": command.returncode,
                                                       "output": (command.stdout + command.stderr).strip()})
    # Actual screenshot dimensions are the oracle; never pretend a settings write rotated the app.
    for _ in range(12):
        png = adb("exec-out", "screencap", "-p")
        if len(png) >= 24 and png[:8] == bytes.fromhex("89504e470d0a1a0a"):
            w, h = struct.unpack(">II", png[16:24])
            if (value == 1 and w > h) or (value == 0 and h > w):
                return
        time.sleep(1)

def snapshot(name):
    global last_size
    time.sleep(1)
    png = adb("exec-out", "screencap", "-p")
    (OUT / (name + ".png")).write_bytes(png)
    if png[:8] != bytes.fromhex("89504e470d0a1a0a"):
        raise RuntimeError("Invalid screenshot")
    width, height = struct.unpack(">II", png[16:24])
    last_size = (width, height)
    if ("portrait" in name and width >= height) or ("landscape" in name and height >= width):
        raise RuntimeError(f"Orientation not achieved: {name} {width}x{height}")
    for _ in range(5):
        try:
            # A failed uiautomator dump can leave the previous XML file with a successful
            # exit code. Do not mistake stale Volume-tab nodes for the new Player frame.
            adb("shell", "rm", "-f", "/sdcard/aepro-visual-smoke.xml")
            adb("shell", "uiautomator", "dump", "/sdcard/aepro-visual-smoke.xml", timeout=15)
            xml = adb("exec-out", "cat", "/sdcard/aepro-visual-smoke.xml")
            tree = ET.fromstring(xml)
            (OUT / (name + ".xml")).write_bytes(xml)
            nodes = list(tree.iter("node"))
            # A valid but empty hierarchy was seen during RC17's Podcasts transition.
            # Retry without treating the screenshot as proof of accessibility.
            if not nodes:
                time.sleep(1)
                continue
            report["screens"].append(name)
            return nodes
        except (subprocess.SubprocessError, ET.ParseError):
            time.sleep(1)
    raise RuntimeError("UI hierarchy inaccessible; screenshot saved: " + name)

def label(node):
    return " ".join(node.get(k, "") for k in ("text", "content-desc")).strip().lower()

def one(nodes, pred):
    return next((n for n in nodes if pred(label(n))), None)

def bounds(node):
    v = list(map(int, re.findall(r"\d+", node.get("bounds", ""))))
    if len(v) != 4 or v[2] <= v[0] or v[3] <= v[1]:
        raise RuntimeError("Invalid visible bounds: " + str(v))
    return v

def tap(node, i=0, cells=1, pad=0):
    x1, y1, x2, y2 = bounds(node)
    x = round(x1 + pad + (x2 - x1 - 2 * pad) * (i + .5) / cells)
    adb("shell", "input", "tap", str(x), str((y1+y2)//2))
    time.sleep(1)

def media_permission_if_present(nodes, name):
    # Fresh install: Playlist may raise the OS music/audio permission dialog after
    # the screenshot was captured. Only accept that exact prompt in this disposable
    # emulator; do not interact with billing or other permission dialogs.
    prompt = one(nodes, lambda s: "allow audio everything pro to access music and audio" in s)
    allow = one(nodes, lambda s: s == "allow")
    if prompt is not None and allow is not None and "permissioncontroller" in allow.get("package", ""):
        tap(allow)
        return snapshot(name + "-after-audio-permission")
    return nodes

def visible_tabs(nodes, name):
    tab = one(nodes, lambda s: s.startswith("tabs,"))
    if tab is None:
        expand = one(nodes, lambda s: s == "show the top bar")
        if expand is not None:
            tap(expand)
            nodes = snapshot(name + "-header")
            tab = one(nodes, lambda s: s.startswith("tabs,"))
    if tab is None:
        raise RuntimeError("Main navigation unavailable: " + name)
    return tab, nodes

def equalizer_layout(nodes, name, landscape):
    preset = next((n for n in nodes if n.get("content-desc", "").lower().startswith("preset ")), None)
    bank = one(nodes, lambda s: s.startswith("equalizer:") or s == "ten band equalizer")
    if preset is None or bank is None:
        raise RuntimeError("Equalizer selector or slider bank not visible: " + name)
    a, b = bounds(preset), bounds(bank)
    if landscape:
        if a[2] > b[0]:
            raise RuntimeError("Landscape preset selector overlaps the right EQ bank")
        if b[3] - b[1] > round(221 * DENSITY):
            raise RuntimeError("Landscape slider bank exceeds compact height")
    report.setdefault("eq_bounds", {})[name] = {"preset": a, "sliders": b}
    return a, b

def mode_row(nodes, name):
    row = one(nodes, lambda s: s.startswith("player sections,"))
    if row is None:
        raise RuntimeError("Player mode row not visible in " + name)
    b = bounds(row)
    height_dp = (b[3] - b[1]) / DENSITY
    if height_dp < 55:
        raise RuntimeError(f"Mode row clipped to {height_dp:.1f}dp in {name}")
    return row

def fixed_display(nodes, row, name, baseline=None):
    art = one(nodes, lambda s: s == "expand album artwork")
    if art is None:
        raise RuntimeError("Fixed artwork is not accessible in " + name)
    cover = bounds(art)
    controls = bounds(row)
    if cover[2] > controls[0]:
        raise RuntimeError(f"Artwork and right controls overlap in {name}: {cover}, {controls}")
    if baseline is not None and max(abs(a-b) for a,b in zip(cover, baseline)) > round(4 * DENSITY):
        raise RuntimeError(f"Fixed artwork moved while browsing in {name}: {cover} vs {baseline}")
    return cover

def main():
    component = adb("shell", "cmd", "package", "resolve-activity", "--brief", "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", APP).decode().strip().splitlines()[-1].strip()
    if not component.startswith(APP + "/"):
        raise RuntimeError("Installed APK has no expected launcher activity")
    adb("shell", "am", "start", "-W", "-n", component)
    time.sleep(3)
    nodes = snapshot("00-startup")
    # These are app's explicit optional-permission declines, not a subscription bypass.
    for idx in range(4):
        skip = one(nodes, lambda s: s == "not now")
        if skip is None:
            break
        tap(skip)
        nodes = snapshot(f"01-onboarding-{idx}")
    # An unavailable billing path is observed as-is. Never dismiss or modify a paywall.
    tab = one(nodes, lambda s: s.startswith("tabs,"))
    if tab is None:
        expand = one(nodes, lambda s: s == "show the top bar")
        if expand is not None:
            tap(expand)
            nodes = snapshot("02-show-top-bar")
            tab = one(nodes, lambda s: s.startswith("tabs,"))
    if tab is None:
        raise RuntimeError("Main navigation unavailable (possibly paywall or unhandled onboarding); no bypass attempted")
    # Observe the newly changed Equalizer first, before the broader Player smoke.
    tap(tab, 1, 4)
    nodes = snapshot("02-portrait-equalizer")
    equalizer_layout(nodes, "portrait", False)
    rotate(1)
    time.sleep(3)
    nodes = snapshot("02-landscape-equalizer")
    equalizer_layout(nodes, "landscape", True)
    rotate(0)
    time.sleep(3)
    nodes = snapshot("02-portrait-equalizer-return")
    equalizer_layout(nodes, "portrait-return", False)
    tab, nodes = visible_tabs(nodes, "02-portrait-equalizer-return")
    tap(tab, 3, 4)
    nodes = snapshot("03-portrait-player")
    for i in range(3):
        if one(nodes, lambda s: s.startswith("player sections,")) is not None:
            break
        # Let Android accessibility catch up before interpreting coordinates.
        nodes = snapshot(f"03-portrait-player-recheck-{i}")
    if one(nodes, lambda s: s.startswith("player sections,")) is None:
        if one(nodes, lambda s: s.startswith("tabs, player selected")) is None:
            raise RuntimeError("Player navigation not confirmed after tapping Player")
        # Never swipe from the device's navigation gesture bar: emulator may report
        # a different actual screen size than the wm size request.
        w, h = last_size
        adb("shell", "input", "swipe", str(w//2), str(round(h*.84)), str(w//2), str(round(h*.36)), "500")
        nodes = snapshot("03-portrait-player-scrolled")
    row = mode_row(nodes, "portrait-player")
    # Player sub-tabs are drawn in one custom View. Use the accessible row's *observed*
    # bounds and source-defined six equal cells, with 5dp halo padding on each side.
    for orientation in ("portrait", "landscape"):
        fixed = None
        if orientation == "landscape":
            rotate(1)
            time.sleep(3)
            nodes = snapshot("04-landscape-rotated-selector")
            row = mode_row(nodes, orientation)
            fixed_display(nodes, row, "landscape-rotated-selector")
            back_to_player = one(nodes, lambda s: s == "now playing view")
            if back_to_player is None:
                raise RuntimeError("Now Playing return chevron not visible")
            tap(back_to_player)
            nodes = snapshot("04-landscape-now-playing")
            row = mode_row(nodes, "landscape-now-playing")
            expand = one(nodes, lambda s: s == "show the top bar")
            if expand is not None:
                tap(expand)
                nodes = snapshot("04-landscape-header-expanded")
                row = mode_row(nodes, "landscape-header-expanded")
            tab = one(nodes, lambda s: s.startswith("tabs,"))
            if tab is None:
                raise RuntimeError("Landscape expanded top navigation not visible")
            fixed = fixed_display(nodes, row, "landscape-now-playing")
        for i, mode in enumerate(MODES):
            before_row = bounds(row)
            tap(row, i, len(MODES), round(5 * DENSITY))
            name = f"{orientation}-{i+1:02d}-{mode.lower()}"
            nodes = snapshot(name)
            nodes = media_permission_if_present(nodes, name)
            row = mode_row(nodes, name)
            if orientation == "landscape":
                fixed_display(nodes, row, name, fixed)
            if mode.lower() + " selected" not in label(row):
                raise RuntimeError(f"Tap did not select {mode}: {label(row)}")
            if max(abs(a-b) for a,b in zip(before_row,bounds(row))) > round(4*DENSITY):
                raise RuntimeError(f"Source tap moved the player in {name}: {before_row} -> {bounds(row)}")
            if orientation == "portrait" and i == 0:
                # Now the user scrolls to the selector manually; no tap may move the player.
                a,b,c,d = bounds(row)
                w,h = last_size
                if b > round(h*.5):
                    adb("shell", "input", "swipe", str((a+c)//2), str((b+d)//2),
                        str((a+c)//2), str(round(h*.14)), "650")
                    nodes = snapshot("portrait-playlist-manual-scroll")
                    row = mode_row(nodes, "portrait-playlist-manual-scroll")
            if orientation == "landscape" and mode == "Radio":
                # The source row is a navigation anchor, not the end of free scrolling.
                a,b,c,d = bounds(row)
                x = (a+c)//2
                w,h = last_size
                start = round(h*.82)
                finish = max(round(h*.12), min(b+24,start-round(h*.40)))
                adb("shell", "input", "swipe", str(x), str(start), str(x), str(finish), "450")
                nodes = snapshot("landscape-radio-full-scroll")
                for attempt in range(2):
                    if one(nodes, lambda s: s.startswith("player sections,")) is None:
                        break
                    adb("shell", "input", "swipe", str(x), str(round(h*.82)), str(x), str(round(h*.14)), "600")
                    nodes = snapshot(f"landscape-radio-full-scroll-{attempt}")
                if one(nodes, lambda s: s.startswith("player sections,")) is not None:
                    raise RuntimeError("Mode row did not scroll off the right pane")
                cover = one(nodes, lambda s: s == "expand album artwork")
                if cover is None or max(abs(a-b) for a,b in zip(bounds(cover),fixed))>round(4*DENSITY):
                    raise RuntimeError("Artwork moved during full right-pane scroll")
                fullscreen = one(nodes, lambda s: s == "full screen")
                if fullscreen is None:
                    raise RuntimeError("Radio Full screen control not visible")
                tap(fullscreen)
                nodes = snapshot("landscape-radio-expanded-list")
                if one(nodes, lambda s: s == "expand album artwork") is not None:
                    raise RuntimeError("Explicit Full screen list did not reclaim left pane")
                done = one(nodes, lambda s: s == "done")
                if done is None:
                    raise RuntimeError("Expanded list Done control not visible")
                tap(done)
                nodes = snapshot("landscape-radio-done")
                row = mode_row(nodes, "landscape-radio-done")
                fixed_display(nodes, row, "landscape-radio-done", fixed)
            if mode == "Podcasts":
                fullscreen = one(nodes, lambda s: s == "full screen")
                if fullscreen is None:
                    raise RuntimeError("Podcasts Full screen control not visible")
                tap(fullscreen)
                nodes = snapshot(orientation + "-podcasts-fullscreen")
                if one(nodes, lambda s: s.startswith("player sections,")) is not None:
                    raise RuntimeError("Podcast Full screen left the source row visible")
                if one(nodes, lambda s: s == "expand album artwork") is not None:
                    raise RuntimeError("Podcast Full screen left artwork visible")
                done = one(nodes, lambda s: s == "done")
                if done is None:
                    raise RuntimeError("Podcast Full screen Done not visible")
                tap(done)
                nodes = snapshot(orientation + "-podcasts-done")
                row = mode_row(nodes, orientation + "-podcasts-done")
        # Podcasts is a dedicated player destination. Selecting Playlist returns to music.
        tap(row, 0, len(MODES), round(5 * DENSITY))
        nodes = snapshot(orientation + "-playlist-return")
        row = mode_row(nodes, orientation + "-playlist-return")
    rotate(0)
    time.sleep(3)
    nodes = snapshot("05-portrait-after-rotation")
    mode_row(nodes, "portrait-after-rotation")
    report["result"] = "OBSERVED"
    report["note"] = "Actual APK opened every mode in both orientations; landscape fixed artwork stayed separate from and stationary beside the scrolling controls. Images need human visual review; no Samsung device or playback assertions."

try:
    main()
except Exception as e:
    report["reason"] = str(e)
    print(json.dumps(report, indent=2))
    raise
finally:
    (OUT / "report.json").write_text(json.dumps(report, indent=2) + "\n")
