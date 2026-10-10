"""
模拟器冒烟测试用的界面操作（见 smoke_test.sh）：用 uiautomator 导出当前界面层级，按文字找控件。

  device_ui.py wait 文字 [超时秒数]      等到界面出现含该文字的控件，超时则失败
  device_ui.py tap 文字 [first|last]     点击显示该文字的控件；有多个时取最上面（first，默认）或最下面（last）的
  device_ui.py scroll-to 文字            向上滑动页面直到出现该文字
  device_ui.py checked 文字 true|false   检查显示该文字的开关（如“只看收藏”）处于选中 / 未选中状态
  device_ui.py shot 名称                 截图保存到 build/device-shots/名称.png
  device_ui.py alive 包名                检查应用进程仍在运行、没有崩溃记录

点击时文字按整段或逗号、换行分隔的片段完全匹配：Compose 合并语义后的控件文字形如“0, 收藏”。
"""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

SHOTS = "build/device-shots"


def adb(*args, check=True):
    result = subprocess.run(["adb", *args], capture_output=True, text=True)
    if check and result.returncode != 0:
        raise RuntimeError(f"adb {' '.join(args)} failed: {result.stderr.strip()}")
    return result.stdout


def dump():
    """当前界面的节点：(文字片段集合, 中心坐标, 是否选中)"""
    for _ in range(5):
        adb("shell", "rm", "-f", "/sdcard/window.xml", check=False)
        adb("shell", "uiautomator", "dump", "/sdcard/window.xml", check=False)
        raw = adb("shell", "cat", "/sdcard/window.xml", check=False)
        if raw.strip().startswith("<?xml"):
            break
        time.sleep(1)
    else:
        raise RuntimeError("uiautomator dump failed")
    root = ET.fromstring(raw)
    parent = {child: node for node in root.iter() for child in node}
    nodes = []
    for node in root.iter("node"):
        labels = set()
        for key in ("text", "content-desc"):
            value = (node.get(key) or "").strip()
            if value:
                labels.add(value)
                labels.update(part.strip() for part in re.split(r"[,，\n]", value) if part.strip())
        # 完整导出里图标等子节点也会单独列出：开关的选中状态记在外层的按钮节点上，向上找几层
        checked, up = False, node
        for _ in range(4):
            if up is None:
                break
            checked = checked or up.get("checked") == "true"
            up = parent.get(up)
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.get("bounds", ""))
        if labels and m:
            x1, y1, x2, y2 = map(int, m.groups())
            if x2 > x1 and y2 > y1:
                nodes.append((labels, ((x1 + x2) // 2, (y1 + y2) // 2), checked))
    return nodes


def find(text, partial=False):
    if partial:
        return [center for labels, center, _ in dump() if any(text in label for label in labels)]
    return [center for labels, center, _ in dump() if text in labels]


def wait(text, timeout=30):
    deadline = time.time() + float(timeout)
    while time.time() < deadline:
        if find(text, partial=True):
            print(f"found: {text}")
            return
        time.sleep(1)
    shot(f"fail-{text}")
    sys.exit(f"timed out waiting for: {text}")


def tap(text, which="first"):
    for _ in range(10):
        hits = sorted(find(text), key=lambda c: c[1])
        if hits:
            x, y = hits[0] if which == "first" else hits[-1]
            adb("shell", "input", "tap", str(x), str(y))
            print(f"tapped: {text} at {x},{y}")
            time.sleep(1.5)
            return
        time.sleep(1)
    shot(f"fail-{text}")
    sys.exit(f"not found: {text}")


def scroll_to(text):
    size = re.search(r"(\d+)x(\d+)", adb("shell", "wm", "size")).groups()
    width, height = map(int, size)
    for _ in range(12):
        if find(text):
            print(f"found: {text}")
            return
        adb("shell", "input", "swipe", str(width // 2), str(height * 3 // 4), str(width // 2), str(height // 3), "300")
        time.sleep(1)
    shot(f"fail-{text}")
    sys.exit(f"not found after scrolling: {text}")


def checked(text, expected):
    want = expected == "true"
    for _ in range(10):
        states = [state for labels, _, state in dump() if text in labels]
        if states and states[0] == want:
            print(f"checked={expected}: {text}")
            return
        time.sleep(1)
    shot(f"fail-{text}")
    print(adb("shell", "cat", "/sdcard/window.xml", check=False))
    sys.exit(f"expected {text} checked={expected}, got {states}")


def shot(name):
    os.makedirs(SHOTS, exist_ok=True)
    png = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout
    with open(os.path.join(SHOTS, f"{name}.png"), "wb") as f:
        f.write(png)
    print(f"screenshot: {name}")


def alive(package):
    crashes = adb("logcat", "-d", "-b", "crash", check=False)
    if package in crashes:
        print(crashes)
        sys.exit(f"{package} crashed")
    if not adb("shell", "pidof", package, check=False).strip():
        print(adb("logcat", "-d", "-t", "300", check=False))
        sys.exit(f"{package} is not running")
    print(f"alive: {package}")


if __name__ == "__main__":
    command, *args = sys.argv[1:]
    {"wait": wait, "tap": tap, "scroll-to": scroll_to, "checked": checked, "shot": shot, "alive": alive}[command](*args)
