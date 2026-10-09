"""
把界面截图发布为检查运行（check run）的输出：每张图压缩成 JPEG 后以 base64 写入 output 的 summary/text 字段，
便于在无法下载 Actions 产物的环境里通过 GitHub API 取回（GET /repos/{repo}/commits/{sha}/check-runs）。
"""
import base64
import io
import json
import os
import sys
import urllib.request

from PIL import Image

LIMIT = 65000  # 每个字段的长度上限（API 限制 65535）


def post(payload):
    req = urllib.request.Request(
        f"https://api.github.com/repos/{os.environ['GITHUB_REPOSITORY']}/check-runs",
        data=json.dumps(payload).encode(),
        headers={
            "Authorization": f"Bearer {os.environ['GH_TOKEN']}",
            "Accept": "application/vnd.github+json",
            "Content-Type": "application/json",
        },
        method="POST",
    )
    with urllib.request.urlopen(req) as resp:
        resp.read()


def encode(path, width):
    image = Image.open(path).convert("RGB")
    if image.width > width:
        image = image.resize((width, round(image.height * width / image.width)), Image.LANCZOS)
    for quality in (75, 65, 55, 45):
        buf = io.BytesIO()
        image.save(buf, "JPEG", quality=quality, optimize=True)
        data = base64.b64encode(buf.getvalue()).decode()
        if len(data) <= LIMIT * 2:
            return data
    return data


def main(directory):
    sha = os.environ["GITHUB_SHA"]
    for name in sorted(f for f in os.listdir(directory) if f.endswith(".png")):
        data = encode(os.path.join(directory, name), 540)
        parts = [data[i:i + LIMIT] for i in range(0, len(data), LIMIT)]
        for index in range(0, len(parts), 2):
            chunk = parts[index:index + 2]
            post({
                "name": f"screenshot {name[:-4]} {index // 2 + 1}/{(len(parts) + 1) // 2}",
                "head_sha": sha,
                "status": "completed",
                "conclusion": "neutral",
                "output": {
                    "title": f"{name} (jpeg base64)",
                    "summary": chunk[0],
                    "text": chunk[1] if len(chunk) > 1 else "",
                },
            })
        print(f"{name}: {len(data)} chars in {len(parts)} parts")


if __name__ == "__main__":
    main(sys.argv[1])
