"""生成用于本地调试 3D 试穿的“平铺拍摄”示例衣物图（纯色背景 + 衣物轮廓 + 图案）。"""
from PIL import Image, ImageDraw, ImageFilter
import random

random.seed(7)
BG = (236, 233, 228)


def canvas(w=600, h=760):
    img = Image.new("RGB", (w, h), BG)
    # 轻微噪点模拟真实照片
    px = img.load()
    for _ in range(9000):
        x, y = random.randrange(w), random.randrange(h)
        c = px[x, y]
        d = random.randint(-6, 6)
        px[x, y] = tuple(max(0, min(255, v + d)) for v in c)
    return img


def stripes(draw, box, colors, step):
    x0, y0, x1, y1 = box
    y = y0
    i = 0
    while y < y1:
        draw.rectangle([x0, y, x1, min(y1, y + step)], fill=colors[i % len(colors)])
        y += step
        i += 1


def masked(img, mask, pattern):
    img.paste(pattern, (0, 0), mask)


def tshirt():
    img = canvas()
    w, h = img.size
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    body = [(170, 150), (250, 110), (350, 110), (430, 150), (560, 260), (500, 330), (440, 280), (440, 690), (160, 690), (160, 280), (100, 330), (40, 260)]
    d.polygon(body, fill=255)
    d.ellipse([255, 85, 345, 145], fill=0)
    pattern = Image.new("RGB", (w, h))
    pd = ImageDraw.Draw(pattern)
    stripes(pd, (0, 0, w, h), [(30, 48, 92), (240, 240, 236)], 34)
    masked(img, mask.filter(ImageFilter.GaussianBlur(1)), pattern)
    return img


def jeans():
    img = canvas(560, 800)
    w, h = img.size
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    d.polygon([(140, 60), (420, 60), (450, 300), (470, 760), (310, 760), (285, 330), (275, 330), (250, 760), (90, 760), (110, 300)], fill=255)
    pattern = Image.new("RGB", (w, h), (52, 86, 140))
    pd = ImageDraw.Draw(pattern)
    for x in range(0, w, 3):
        pd.line([(x, 0), (x - 40, h)], fill=(60, 96, 152), width=1)
    pd.rectangle([140, 60, 420, 95], fill=(44, 72, 120))
    pd.line([(280, 95), (280, 300)], fill=(200, 160, 90), width=3)
    masked(img, mask.filter(ImageFilter.GaussianBlur(1)), pattern)
    return img


def dress():
    img = canvas(560, 820)
    w, h = img.size
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    d.polygon([(200, 60), (240, 60), (250, 130), (310, 130), (320, 60), (360, 60), (370, 300), (500, 780), (60, 780), (190, 300)], fill=255)
    pattern = Image.new("RGB", (w, h), (176, 38, 54))
    pd = ImageDraw.Draw(pattern)
    for _ in range(260):
        x, y = random.randrange(w), random.randrange(h)
        r = random.randint(5, 9)
        pd.ellipse([x - r, y - r, x + r, y + r], fill=(246, 226, 216))
    masked(img, mask.filter(ImageFilter.GaussianBlur(1)), pattern)
    return img


def coat():
    img = canvas(620, 880)
    w, h = img.size
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    d.polygon([(190, 90), (270, 60), (350, 60), (430, 90), (540, 200), (600, 640), (520, 650), (470, 300), (470, 840), (150, 840), (150, 300), (100, 650), (20, 640), (80, 200)], fill=255)
    pattern = Image.new("RGB", (w, h), (176, 132, 88))
    pd = ImageDraw.Draw(pattern)
    pd.line([(310, 120), (310, 840)], fill=(150, 108, 70), width=4)
    for y in range(220, 700, 110):
        pd.ellipse([330, y, 352, y + 22], fill=(60, 45, 35))
    pd.polygon([(270, 60), (310, 200), (350, 60)], fill=(150, 110, 72))
    masked(img, mask.filter(ImageFilter.GaussianBlur(1)), pattern)
    return img


def skirt():
    img = canvas(560, 600)
    w, h = img.size
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    d.polygon([(170, 60), (390, 60), (500, 560), (60, 560)], fill=255)
    pattern = Image.new("RGB", (w, h), (40, 70, 60))
    pd = ImageDraw.Draw(pattern)
    for x in range(0, w, 60):
        pd.rectangle([x, 0, x + 18, h], fill=(150, 40, 40))
    for y in range(0, h, 60):
        pd.rectangle([0, y, w, y + 18], fill=(170, 60, 50))
    masked(img, mask.filter(ImageFilter.GaussianBlur(1)), pattern)
    return img


for name, fn in [("tshirt", tshirt), ("jeans", jeans), ("dress", dress), ("coat", coat), ("skirt", skirt)]:
    fn().save(f"{name}.jpg", quality=88)
    print("saved", name)
