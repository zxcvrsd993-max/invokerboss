"""Procedural placeholder textures for Invoker Boss.

Every PNG under src/main/resources/assets/invokerboss/textures is generated here, so the mod ships no third-party
art. Replace any file with real art of the same size (or change the size in the code/json that references it).

    python3 tools/gen_textures.py
"""
import math
import os
import random

from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "invokerboss", "textures")

QUAS = (79, 195, 255)
WEX = (211, 107, 255)
EXORT = (255, 138, 43)
SUN = (255, 211, 77)
WHITE = (255, 255, 255)


def save(img, rel):
    path = os.path.join(ROOT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def noise(w, h, seed, scale=4):
    """Tileable value noise in 0..1."""
    rnd = random.Random(seed)
    gw, gh = max(1, w // scale), max(1, h // scale)
    grid = [[rnd.random() for _ in range(gw)] for _ in range(gh)]
    out = [[0.0] * w for _ in range(h)]
    for y in range(h):
        for x in range(w):
            fx, fy = x / scale, y / scale
            x0, y0 = int(fx) % gw, int(fy) % gh
            x1, y1 = (x0 + 1) % gw, (y0 + 1) % gh
            tx, ty = fx - int(fx), fy - int(fy)
            tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
            a = grid[y0][x0] + (grid[y0][x1] - grid[y0][x0]) * tx
            b = grid[y1][x0] + (grid[y1][x1] - grid[y1][x0]) * tx
            out[y][x] = a + (b - a) * ty
    return out


# ---------------------------------------------------------------- block

def ice_wall():
    n = noise(16, 16, 7, 4)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            v = n[y][x]
            edge = x in (0, 15) or y in (0, 15)
            r, g, b = mix((120, 200, 250), (225, 248, 255), v)
            a = 110 + int(60 * v)
            if edge:
                r, g, b, a = 215, 245, 255, 210
            elif abs((x - y) % 9) == 0 and v > 0.4:
                r, g, b, a = 240, 252, 255, 190
            img.putpixel((x, y), (r, g, b, a))
    save(img, "block/ice_wall.png")


# ---------------------------------------------------------------- fx (entity renderers)

def fx():
    save(Image.new("RGBA", (16, 16), (255, 255, 255, 255)), "fx/white.png")
    # radial glow
    s = 64
    img = Image.new("RGBA", (s, s))
    for y in range(s):
        for x in range(s):
            d = math.hypot(x - s / 2 + 0.5, y - s / 2 + 0.5) / (s / 2)
            a = max(0.0, 1 - d) ** 2
            img.putpixel((x, y), (255, 255, 255, int(255 * a)))
    save(img, "fx/glow.png")
    # swirl streaks, tileable in both directions (u = around, v = up)
    w, h = 64, 64
    n = noise(w, h, 11, 8)
    img = Image.new("RGBA", (w, h))
    for y in range(h):
        for x in range(w):
            streak = 0.5 + 0.5 * math.sin((x / w) * math.tau * 3 + (y / h) * math.tau * 2 + n[y][x] * 4)
            v = streak ** 3 * 0.8 + n[y][x] * 0.3
            img.putpixel((x, y), (255, 255, 255, int(255 * min(1, v))))
    save(img, "fx/swirl.png")
    # beam: soft vertical streaks
    w, h = 32, 64
    n = noise(w, h, 5, 4)
    img = Image.new("RGBA", (w, h))
    for y in range(h):
        for x in range(w):
            v = 0.55 + 0.45 * n[y][(x * 2) % w]
            img.putpixel((x, y), (255, 255, 255, int(255 * v)))
    save(img, "fx/beam.png")
    # molten rock for the meteor
    s = 64
    n = noise(s, s, 3, 6)
    n2 = noise(s, s, 9, 3)
    img = Image.new("RGBA", (s, s))
    for y in range(s):
        for x in range(s):
            v = n[y][x] * 0.7 + n2[y][x] * 0.3
            crack = abs(v - 0.5) < 0.05
            if crack:
                c = mix((255, 120, 20), (255, 230, 120), n2[y][x])
            else:
                c = mix((40, 22, 18), (110, 50, 30), v)
            img.putpixel((x, y), c + (255,))
    save(img, "fx/meteor.png")


# ---------------------------------------------------------------- particles

def particle(name, frames, color, shape):
    for i in range(frames):
        big = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        d = ImageDraw.Draw(big)
        t = i / max(1, frames - 1)
        shape(d, t, color)
        img = big.resize((8, 8), Image.LANCZOS)
        save(img, f"particle/{name}_{i}.png")
    return [f"invokerboss:{name}_{i}" for i in range(frames)]


def p_frost(d, t, c):
    r = 14 - 6 * t
    for k in range(3):
        a = k * math.pi / 3
        d.line([(16 - r * math.cos(a), 16 - r * math.sin(a)), (16 + r * math.cos(a), 16 + r * math.sin(a))], fill=c + (255,), width=4)
    d.ellipse([12, 12, 20, 20], fill=WHITE + (255,))


def p_storm(d, t, c):
    pts = [(18, 2), (9, 17), (16, 17), (12, 30), (24, 12), (17, 12), (21, 2)]
    if t > 0.5:
        pts = [(x, 32 - y) for x, y in pts]
    d.polygon(pts, fill=mix(c, WHITE, 0.5) + (255,))


def p_ember(d, t, c):
    r = 12 - 8 * t
    d.ellipse([16 - r, 16 - r, 16 + r, 16 + r], fill=mix(SUN, c, t) + (255,))
    d.ellipse([16 - r / 2, 16 - r / 2, 16 + r / 2, 16 + r / 2], fill=(255, 245, 200, 255))


def p_sun(d, t, c):
    r = 10 - 5 * t
    d.ellipse([16 - r, 16 - r, 16 + r, 16 + r], fill=c + (255,))
    for k in range(4):
        a = k * math.pi / 2 + t
        d.line([(16, 16), (16 + 15 * math.cos(a), 16 + 15 * math.sin(a))], fill=c + (200,), width=3)


def p_wisp(d, t, c):
    r = 8 + 6 * t
    d.ellipse([16 - r, 16 - r, 16 + r, 16 + r], fill=c + (int(220 * (1 - t * 0.6)),))


def particles():
    defs = {
        "frost": (3, (180, 235, 255), p_frost),
        "storm": (2, WEX, p_storm),
        "ember": (4, EXORT, p_ember),
        "sun": (3, SUN, p_sun),
        "wisp": (3, (225, 235, 245), p_wisp),
    }
    out = {}
    for name, (frames, color, fn) in defs.items():
        out[name] = particle(name, frames, color, fn)
    return out


# ---------------------------------------------------------------- icons (abilities + mob effects)

def icon_bg(d, s, colors):
    """Diagonal gradient across the recipe colors + dark vignette frame."""
    for y in range(s):
        for x in range(s):
            t = (x + y) / (2 * s - 2)
            if len(colors) == 1:
                c = colors[0]
            else:
                seg = min(len(colors) - 2, int(t * (len(colors) - 1)))
                c = mix(colors[seg], colors[seg + 1], t * (len(colors) - 1) - seg)
            dark = 0.35 + 0.35 * (1 - math.hypot(x - s / 2, y - s / 2) / (s * 0.75))
            d.point((x, y), fill=tuple(int(v * dark) for v in c) + (255,))


def snowflake(d, cx, cy, r, w, fill):
    for k in range(6):
        a = k * math.pi / 3
        ex, ey = cx + r * math.cos(a), cy + r * math.sin(a)
        d.line([(cx, cy), (ex, ey)], fill=fill, width=w)
        for side in (-1, 1):
            b = a + side * 0.6
            mx, my = cx + r * 0.6 * math.cos(a), cy + r * 0.6 * math.sin(a)
            d.line([(mx, my), (mx + r * 0.3 * math.cos(b), my + r * 0.3 * math.sin(b))], fill=fill, width=w)


def bolt(d, s, fill):
    k = s / 128
    pts = [(74, 8), (34, 70), (60, 70), (46, 120), (96, 50), (68, 50), (86, 8)]
    d.polygon([(x * k, y * k) for x, y in pts], fill=fill)


def flame(d, s, fill, inner):
    k = s / 128
    d.ellipse([34 * k, 54 * k, 94 * k, 114 * k], fill=fill)
    d.polygon([(34 * k, 84 * k), (64 * k, 6 * k), (94 * k, 84 * k)], fill=fill)
    d.ellipse([48 * k, 74 * k, 80 * k, 106 * k], fill=inner)
    d.polygon([(48 * k, 90 * k), (64 * k, 44 * k), (80 * k, 90 * k)], fill=inner)


def spiral(d, s, fill, w):
    k = s / 128
    pts = []
    for i in range(120):
        a = i * 0.16
        r = 4 + i * 0.42
        pts.append((64 * k + r * k * math.cos(a), 64 * k + r * k * math.sin(a)))
    d.line(pts, fill=fill, width=int(w * k))


def ghost(d, s, fill):
    k = s / 128
    d.ellipse([34 * k, 18 * k, 94 * k, 78 * k], fill=fill)
    d.rectangle([34 * k, 48 * k, 94 * k, 100 * k], fill=fill)
    for i in range(4):
        x = 34 + i * 15
        d.polygon([(x * k, 100 * k), ((x + 7.5) * k, 116 * k), ((x + 15) * k, 100 * k)], fill=fill)
    d.ellipse([48 * k, 44 * k, 58 * k, 58 * k], fill=(20, 30, 60, 255))
    d.ellipse([70 * k, 44 * k, 80 * k, 58 * k], fill=(20, 30, 60, 255))


def chevrons(d, s, fill):
    k = s / 128
    for i in range(3):
        y = 22 + i * 30
        d.line([(30 * k, (y + 28) * k), (64 * k, y * k), (98 * k, (y + 28) * k)], fill=fill, width=int(12 * k))


def rings(d, s, fill, n=3):
    k = s / 128
    for i in range(n):
        r = 14 + i * 16
        d.ellipse([(64 - r) * k, (64 - r) * k, (64 + r) * k, (64 + r) * k], outline=fill, width=int(7 * k))


def ability_icons():
    S = 128
    icons = {}

    def make(name, colors, draw_fn):
        img = Image.new("RGBA", (S, S))
        d = ImageDraw.Draw(img)
        icon_bg(d, S, colors)
        draw_fn(d)
        if name == "invoke":
            img.save(os.path.join(ROOT, "..", "icon.png"))  # mod icon
        img = img.resize((32, 32), Image.LANCZOS)
        fr = ImageDraw.Draw(img)
        fr.rectangle([0, 0, 31, 31], outline=(0, 0, 0, 255))
        icons[name] = img

    W = (255, 255, 255, 255)
    make("quas", [QUAS], lambda d: snowflake(d, 64, 64, 46, 9, W))
    make("wex", [WEX], lambda d: bolt(d, S, W))
    make("exort", [EXORT], lambda d: flame(d, S, (255, 230, 160, 255), W))

    def invoke(d):
        for i, c in enumerate((QUAS, WEX, EXORT)):
            a = -math.pi / 2 + i * math.tau / 3
            x, y = 64 + 32 * math.cos(a), 64 + 32 * math.sin(a)
            d.ellipse([x - 18, y - 18, x + 18, y + 18], fill=mix(c, WHITE, 0.3) + (255,), outline=W, width=4)
        d.ellipse([18, 18, 110, 110], outline=W, width=5)
    make("invoke", [(60, 60, 90), (120, 90, 160)], invoke)

    def cold_snap(d):
        snowflake(d, 64, 64, 50, 7, W)
        d.polygon([(64, 30), (82, 64), (64, 98), (46, 64)], fill=(200, 245, 255, 255))
    make("cold_snap", [QUAS, (30, 80, 160)], cold_snap)
    make("ghost_walk", [QUAS, WEX], lambda d: ghost(d, S, (230, 240, 255, 230)))

    def ice_wall(d):
        for i in range(4):
            for j in range(2):
                x, y = 12 + i * 27, 40 + j * 30
                d.rectangle([x, y, x + 24, y + 26], fill=(190, 240, 255, 255), outline=(90, 170, 230, 255), width=3)
    make("ice_wall", [QUAS, QUAS, EXORT], ice_wall)
    make("emp", [WEX, (60, 20, 90)], lambda d: (rings(d, S, W), d.ellipse([56, 56, 72, 72], fill=W)))
    make("tornado", [WEX, QUAS], lambda d: spiral(d, S, W, 9))
    make("alacrity", [WEX, EXORT], lambda d: chevrons(d, S, W))

    def sun_strike(d):
        d.rectangle([52, 0, 76, 100], fill=(255, 245, 190, 255))
        d.ellipse([22, 86, 106, 122], outline=W, width=6)
        d.ellipse([44, 92, 84, 116], fill=(255, 250, 220, 255))
    make("sun_strike", [SUN, EXORT], sun_strike)

    def forge_spirit(d):
        flame(d, S, (255, 150, 60, 255), (255, 220, 120, 255))
        d.rectangle([50, 74, 58, 84], fill=(40, 10, 0, 255))
        d.rectangle([70, 74, 78, 84], fill=(40, 10, 0, 255))
    make("forge_spirit", [EXORT, QUAS], forge_spirit)

    def meteor(d):
        d.polygon([(10, 10), (60, 58), (76, 42)], fill=(255, 200, 80, 200))
        d.polygon([(20, 6), (66, 52), (54, 64), (6, 20)], fill=(255, 120, 40, 180))
        d.ellipse([48, 48, 112, 112], fill=(80, 40, 30, 255), outline=(255, 140, 40, 255), width=6)
        d.line([(62, 70), (80, 84), (96, 74)], fill=(255, 180, 60, 255), width=5)
    make("chaos_meteor", [EXORT, WEX], meteor)

    def blast(d):
        for i in range(3):
            r = 24 + i * 22
            d.arc([30 - r, 64 - r, 30 + r, 64 + r], -55, 55, fill=W, width=9)
    make("deafening_blast", [QUAS, WEX, EXORT], blast)

    for name, img in icons.items():
        save(img, f"gui/ability/{name}.png")
    return icons


def effect_icons(icons):
    """18x18 mob effect icons (status effect HUD + inventory)."""
    S = 72
    W = (255, 255, 255, 255)

    def make(name, fn):
        img = Image.new("RGBA", (S, S))
        fn(ImageDraw.Draw(img))
        save(img.resize((18, 18), Image.LANCZOS), f"mob_effect/{name}.png")

    def stun(d):
        for i in range(3):
            a = i * math.tau / 3
            x, y = 36 + 22 * math.cos(a), 30 + 12 * math.sin(a)
            d.regular_polygon((x, y, 9), 5, fill=(255, 230, 80, 255))
        d.ellipse([10, 40, 62, 60], outline=(255, 230, 80, 255), width=4)

    def disarm(d):
        d.line([(14, 58), (58, 14)], fill=(220, 220, 230, 255), width=8)
        d.line([(10, 10), (62, 62)], fill=(230, 40, 40, 255), width=7)

    def slow(d):
        d.polygon([(36, 64), (10, 34), (26, 34), (26, 8), (46, 8), (46, 34), (62, 34)], fill=(120, 180, 255, 255))

    def empower(d):
        d.rectangle([30, 8, 42, 64], fill=(255, 150, 60, 255))
        d.rectangle([8, 30, 64, 42], fill=(255, 150, 60, 255))

    make("stun", stun)
    make("disarm", disarm)
    make("slow", slow)
    make("empower", empower)
    make("cold_snap", lambda d: snowflake(d, 36, 36, 30, 6, (170, 230, 255, 255)))
    make("ghost_walk", lambda d: ghost(d, S, (220, 230, 255, 230)))
    make("chaos_burn", lambda d: flame(d, S, (255, 110, 30, 255), (255, 220, 120, 255)))
    make("cyclone", lambda d: spiral(d, S, (200, 240, 220, 255), 12))
    make("alacrity", lambda d: chevrons(d, S, (255, 160, 220, 255)))


# ---------------------------------------------------------------- forge spirit

def forge_spirit():
    w, h = 64, 64
    n = noise(w, h, 21, 4)
    n2 = noise(w, h, 22, 2)
    base = Image.new("RGBA", (w, h))
    glow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for y in range(h):
        for x in range(w):
            v = n[y][x] * 0.75 + n2[y][x] * 0.25
            base.putpixel((x, y), mix((45, 25, 20), (120, 55, 30), v) + (255,))
            if abs(v - 0.5) < 0.06:
                glow.putpixel((x, y), mix((255, 110, 20), (255, 220, 110), n2[y][x]) + (255,))
    # head 6x6x6 at (0,0): front face at (6,6) size 6x6 -> eyes
    for (ex, ey) in ((7, 8), (10, 8)):
        for dx in range(2):
            base.putpixel((ex + dx, ey), (255, 240, 160, 255))
            glow.putpixel((ex + dx, ey), (255, 250, 200, 255))
    # floating chunks fully molten
    for y in range(0, 4):
        for x in range(48, 56):
            c = mix((255, 120, 30), (255, 210, 100), n2[y][x])
            base.putpixel((x, y), c + (255,))
            glow.putpixel((x, y), c + (255,))
    save(base, "entity/forge_spirit.png")
    save(glow, "entity/forge_spirit_glow.png")


if __name__ == "__main__":
    import json
    ice_wall()
    fx()
    parts = particles()
    pdir = os.path.join(ROOT, "..", "particles")
    os.makedirs(pdir, exist_ok=True)
    for name, tex in parts.items():
        with open(os.path.join(pdir, name + ".json"), "w") as f:
            json.dump({"textures": tex}, f, indent=2)
            f.write("\n")
    icons = ability_icons()
    effect_icons(icons)
    forge_spirit()
    print("textures generated")
