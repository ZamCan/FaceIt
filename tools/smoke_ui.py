#!/usr/bin/env python3
"""Exercise the production pillars on a disposable Android emulator, retaining real screenshots."""
import json
import re
import subprocess
import time
from pathlib import Path
from xml.etree import ElementTree as ET

OUTPUT = Path("work/ui-smoke")
PACKAGE = "com.zamcan.faceit.debug"
TABS = ("Wallpapers", "Widgets", "Icons")


def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=30, stderr=subprocess.STDOUT)


def hierarchy():
    adb("shell", "uiautomator", "dump", "/sdcard/faceit-ui.xml")
    return ET.fromstring(adb("shell", "cat", "/sdcard/faceit-ui.xml"))


def nodes(tree, text=None, description=None):
    return [n for n in tree.iter("node") if (text is None or n.get("text") == text)
            and (description is None or n.get("content-desc") == description)]


def selected(tree, label):
    return any((n.get("selected") == "true" or n.get("checked") == "true") and any(child.get("text") == label for child in n.iter("node"))
               for n in tree.iter("node"))


def wait_for(predicate, message):
    deadline = time.monotonic() + 50
    while time.monotonic() < deadline:
        try:
            tree = hierarchy()
            if predicate(tree):
                return tree
        except (subprocess.CalledProcessError, ET.ParseError):
            pass
        time.sleep(1)
    raise AssertionError(message)


def tap(text=None, description=None):
    tree = wait_for(lambda t: bool(nodes(t, text, description)), "Missing control: " + str(text or description))
    node = nodes(tree, text, description)[-1]
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
    adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))


def scroll_to(text=None, description=None, upward=False):
    width, height = list(map(int, re.findall(r"\d+", adb("shell", "wm", "size").decode())))[-2:]
    for _ in range(24):
        tree = hierarchy()
        if nodes(tree, text, description):
            return
        regions = [list(map(int, re.findall(r"\d+", n.get("bounds", ""))))
                   for n in tree.iter("node") if n.get("scrollable") == "true"]
        regions = [r for r in regions if len(r) == 4 and r[3] - r[1] > height * .2]
        x1, y1, x2, y2 = max(regions, key=lambda r: (r[2]-r[0])*(r[3]-r[1])) if regions else (0, 0, width, height)
        a, b = ((.2, .85) if upward else (.85, .2))
        x = str((x1 + x2) // 2)
        adb("shell", "input", "swipe", x, str(int(y1 + (y2-y1)*a)), x, str(int(y1 + (y2-y1)*b)), "400")
    raise AssertionError("Control not reachable: " + str(text or description))


def capture(name):
    (OUTPUT / (name + ".png")).write_bytes(adb("exec-out", "screencap", "-p"))
    (OUTPUT / (name + ".xml")).write_bytes(ET.tostring(hierarchy()))


def restart():
    adb("shell", "am", "force-stop", PACKAGE)
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/com.zamcan.faceit.MainActivity")
    wait_for(lambda t: selected(t, "Wallpapers"), "Wallpapers did not open")


def preference(file, key):
    try:
        root = ET.fromstring(adb("shell", "run-as", PACKAGE, "cat", "shared_prefs/" + file + ".xml"))
        entry = root.find("string[@name='" + key + "']")
        return json.loads(entry.text) if entry is not None else None
    except subprocess.CalledProcessError:
        return None


def sweep(mode):
    restart()
    for label in TABS:
        tap(text=label)
        wait_for(lambda t: selected(t, label), "Pillar reset: " + label)
        time.sleep(2)
        tree = hierarchy()
        assert selected(tree, label)
        assert not any(nodes(tree, retired) for retired in ("Discover", "Themes", "Create", "Library", "Tools"))
        capture(mode + "-" + label.lower())
    print("PASS: exactly three production pillars in " + mode, flush=True)


def wallpapers():
    tap(text="Wallpapers")
    tap(text="Search wallpapers")
    adb("shell", "input", "text", "zzzz_no_matches_777")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    wait_for(lambda t: any("No wallpapers match" in n.get("text", "") for n in t.iter("node")), "Search did not filter")
    restart()
    scroll_to(description="Add favourite")
    tap(description="Add favourite")
    scroll_to(text="Favourites", upward=True)
    tap(text="Favourites")
    wait_for(lambda t: bool(nodes(t, description="Remove favourite")), "Favourite not saved")
    restart()
    tap(text="Favourites")
    scroll_to(description="Remove favourite")
    tap(description="Remove favourite")
    wait_for(lambda t: any("No wallpapers match" in n.get("text", "") for n in t.iter("node")), "Favourite not removed")
    tap(text="Favourites")
    scroll_to(text="Use")
    tap(text="Use")
    wait_for(lambda t: bool(nodes(t, "Wallpaper preview")), "Full preview not opened")
    capture("wallpaper-preview")
    before = set(re.findall(r"(?:mWallpaperId|\bid)\s*=\s*(\d+)", adb("shell", "dumpsys", "wallpaper").decode()))
    assert before
    tap(text="Apply wallpaper")
    tap(text="Home screen")
    deadline = time.monotonic() + 60
    while time.monotonic() < deadline:
        dump = adb("shell", "dumpsys", "wallpaper").decode()
        (OUTPUT / "wallpaper-state.txt").write_text(dump)
        if set(re.findall(r"(?:mWallpaperId|\bid)\s*=\s*(\d+)", dump)) - before:
            break
        time.sleep(1)
    else:
        raise AssertionError("Android wallpaper id did not change")
    tap(text="Crop & compose")
    scroll_to(text="Scene lighting")
    tap(description="Enable scene lighting")
    scroll_to(text="Upper right")
    tap(text="Upper right")
    scroll_to(text="Scene name", upward=True)
    tap(text="Undo"); tap(text="Redo")
    tap(text="Save")
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        scenes = preference("faceit_saved_scenes", "items")
        if scenes:
            assert scenes[0]["environment"]["lighting"]["direction"] == "UPPER_RIGHT"
            break
        time.sleep(1)
    else:
        raise AssertionError("Scene was not saved")
    restart()
    tap(text="Saved designs")
    wait_for(lambda t: bool(nodes(t, "Restore scene")), "Saved scene did not survive restart")
    tap(text="Duplicate")
    wait_for(lambda t: len(nodes(t, "Restore scene")) == 2, "Duplicate failed")
    capture("saved-designs")
    print("PASS: offline search, favourites, real wallpaper application and scene persistence", flush=True)


def icons():
    restart(); tap(text="Icons"); tap(text="Edit pack")
    scroll_to(text="Crystal"); tap(text="Crystal")
    scroll_to(text="Save icon design"); tap(text="Save icon design")
    assert preference("faceit_icon_styles", "defaults")["material"] == "CRYSTAL"
    restart(); tap(text="Icons")
    assert preference("faceit_icon_styles", "defaults")["material"] == "CRYSTAL"
    role = adb("shell", "cmd", "role", "get-role-holders", "android.app.role.HOME")
    tap(text="Apply in Home")
    wait_for(lambda t: bool(nodes(t, "Search apps")), "Optional Home did not open")
    assert adb("shell", "cmd", "role", "get-role-holders", "android.app.role.HOME") == role
    capture("optional-home-icons")
    print("PASS: icon pack persists and optional Home opens without silently taking the role", flush=True)


def widgets():
    restart(); tap(text="Widgets")
    scroll_to(text="Analog"); tap(text="Analog")
    scroll_to(text="Eastern Arabic"); tap(text="Eastern Arabic")
    scroll_to(text="Save widget design"); tap(text="Save widget design")
    profile = preference("faceit_clock_studio", "profile")
    assert profile["kind"] == "ANALOG" and profile["numerals"] == "EASTERN"
    restart(); tap(text="Widgets")
    scroll_to(text="Place widget"); tap(text="Place widget")
    tree = wait_for(lambda t: any(n.get("text", "").casefold() == "add" or "add to" in n.get("text", "").casefold() for n in t.iter("node")), "Native pin confirmation did not open")
    capture("native-widget-confirmation")
    label = next(n.get("text") for n in tree.iter("node") if n.get("text", "").casefold() == "add" or "add to" in n.get("text", "").casefold())
    tap(text=label)
    deadline = time.monotonic() + 40
    saved = None
    while time.monotonic() < deadline:
        names = adb("shell", "run-as", PACKAGE, "ls", "shared_prefs").decode().split()
        files = [f[:-4] for f in names if re.fullmatch(r"faceit_clock_widget_\d+\.xml", f)]
        if files:
            saved = preference(files[0], "profile")
            if saved:
                break
        time.sleep(1)
    assert saved and saved["kind"] == "ANALOG" and saved["numerals"] == "EASTERN", "Native placed widget profile missing"
    adb("shell", "input", "keyevent", "KEYCODE_HOME")
    time.sleep(3)
    assert not any("Problem loading widget" in n.get("text", "") for n in hierarchy().iter("node"))
    capture("native-clock-widget")
    print("PASS: analog/numeral settings survive restart and apply to a genuinely placed Android widget", flush=True)
    widget_id = files[0].rsplit("_", 1)[1]
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/com.zamcan.faceit.widget.FaceItClockWidgetConfigActivity", "--ei", "appWidgetId", widget_id)
    scroll_to(text="Hybrid"); tap(text="Hybrid")
    assert selected(hierarchy(), "Hybrid"), "Hybrid clock choice did not select"
    scroll_to(text="Africa/Dar_es_Salaam"); tap(text="Africa/Dar_es_Salaam")
    assert selected(hierarchy(), "Africa/Dar_es_Salaam"), "Timezone choice did not select"
    scroll_to(text="Save widget design"); tap(text="Save widget design")
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        instance = preference(files[0], "profile")
        (OUTPUT / "configured-widget-profile.json").write_text(json.dumps(instance, indent=2))
        if instance and instance["kind"] == "HYBRID" and instance["zone"] == "Africa/Dar_es_Salaam":
            break
        time.sleep(1)
    else:
        raise AssertionError("Widget reconfiguration was not saved: " + str(instance))
    adb("shell", "input", "keyevent", "KEYCODE_HOME")
    def shows_native_zone(tree):
        import datetime
        from zoneinfo import ZoneInfo
        timestamp = int(adb("shell", "date", "+%s").decode().strip())
        allowed = {datetime.datetime.fromtimestamp(timestamp + offset, ZoneInfo("Africa/Dar_es_Salaam")).strftime("%H:%M") for offset in (-60, 0, 60)}
        return any(n.get("resource-id", "").endswith("/faceit_widget_time") and n.get("text") in allowed for n in tree.iter("node"))
    wait_for(shows_native_zone, "Placed native clock did not display current Dar es Salaam time")
    instance = preference(files[0], "profile")
    assert instance["zone"] == "Africa/Dar_es_Salaam" and instance["kind"] == "HYBRID"
    assert preference("faceit_clock_studio", "profile")["kind"] == "ANALOG", "Instance edit changed the studio default"
    capture("native-clock-widget-timezone")
    print("PASS: per-instance configuration is independent and placed native time agrees with the selected timezone", flush=True)


def main():
    OUTPUT.mkdir(parents=True, exist_ok=True)
    font = adb("shell", "settings", "get", "system", "font_scale").decode().strip()
    night = adb("shell", "cmd", "uimode", "night").decode().strip().split()[-1]
    try:
        for mode, setting, scale in (("light", "no", "1.0"), ("dark", "yes", "1.0"), ("large-type", "yes", "1.5")):
            adb("shell", "cmd", "uimode", "night", setting)
            adb("shell", "settings", "put", "system", "font_scale", scale)
            sweep(mode)
        adb("shell", "settings", "put", "system", "font_scale", "1.0")
        wallpapers(); icons(); widgets()
    finally:
        if font == "null": adb("shell", "settings", "delete", "system", "font_scale")
        else: adb("shell", "settings", "put", "system", "font_scale", font)
        adb("shell", "cmd", "uimode", "night", night if night in ("yes", "no", "auto") else "auto")


if __name__ == "__main__":
    try:
        main()
    except BaseException:
        try: capture("failure")
        except Exception: pass
        try: (OUTPUT / "failure-logcat.txt").write_bytes(adb("logcat", "-d", "-t", "2000"))
        except Exception: pass
        raise
