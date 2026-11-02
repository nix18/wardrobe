"""检查 R8 处理后的 APK 中，清单元数据登记的组件注册类（ML Kit / Firebase 的 ComponentRegistrar）都保留了无参构造函数。

这些类只通过清单里的类名反射创建，代码中没有直接引用：R8 完整模式下 `-keep class X` 不再隐式保留构造函数，
构造函数被删掉后组件全部缺失，运行到 ML Kit 时才空指针（v1.0.5～v1.0.8 的姿态检测因此在发布版中一直失败）。

  check_registrars.py 合并后的清单 APK

依赖 Android SDK build-tools 中的 dexdump（ANDROID_HOME / ANDROID_SDK_ROOT / LOCALAPPDATA 下的 Android/Sdk）。
"""
import glob
import os
import re
import subprocess
import sys
import tempfile
import zipfile

PREFIX = "com.google.firebase.components:"


def dexdump_path():
    roots = [os.environ.get("ANDROID_HOME"), os.environ.get("ANDROID_SDK_ROOT")]
    if os.environ.get("LOCALAPPDATA"):
        roots.append(os.path.join(os.environ["LOCALAPPDATA"], "Android", "Sdk"))
    for root in filter(None, roots):
        found = sorted(glob.glob(os.path.join(root, "build-tools", "*", "dexdump*")))
        if found:
            return found[-1]
    sys.exit("找不到 dexdump（Android SDK build-tools）")


def main():
    manifest, apk = sys.argv[1], sys.argv[2]
    names = sorted(set(re.findall(re.escape(PREFIX) + r"([A-Za-z0-9_.$]+)", open(manifest, encoding="utf-8").read())))
    if not names:
        print("清单中没有组件注册类，跳过")
        return
    dexdump = dexdump_path()
    dump = []
    with tempfile.TemporaryDirectory() as tmp, zipfile.ZipFile(apk) as z:
        for entry in z.namelist():
            if re.fullmatch(r"classes\d*\.dex", entry):
                path = z.extract(entry, tmp)
                dump.append(subprocess.run([dexdump, path], capture_output=True, text=True, check=True).stdout)
    text = "\n".join(dump)
    failed = []
    for name in names:
        descriptor = "L" + name.replace(".", "/") + ";"
        block = re.search(r"Class descriptor\s*: '" + re.escape(descriptor) + r"'(.*?)(?=\nClass #|\Z)", text, re.S)
        if block is None:
            failed.append(f"{name}：类不在 APK 中")
            continue
        direct = re.search(r"Direct methods\s*-(.*?)Virtual methods", block.group(1), re.S)
        if direct is None or "name          : '<init>'" not in direct.group(1):
            failed.append(f"{name}：缺少无参构造函数")
        else:
            print(f"OK  {name}")
    if failed:
        print("\n".join(f"BAD {f}" for f in failed))
        sys.exit("组件注册类被 R8 处理坏了：检查 app/proguard-rules.pro 中 ComponentRegistrar 的保留规则")


if __name__ == "__main__":
    main()
