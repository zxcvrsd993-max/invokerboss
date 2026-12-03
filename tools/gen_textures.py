"""Procedural placeholder textures for Invoker Boss. Re-run to regenerate; replace the PNGs with real art freely."""
import math, os, random
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "invokerboss", "textures")


def save(img, rel):
    path = os.path.join(ROOT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def ice_wall():
    rnd = random.Random(7)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            crack = abs((x + y) % 7 - 3) == 0 and rnd.random() < 0.6
            base = 0.75 + 0.25 * math.sin((x * 0.7 + y * 0.4))
            r, g, b = int(150 * base), int(215 * base), 255
            a = 120
            if edge:
                r, g, b, a = 210, 245, 255, 200
            elif crack:
                r, g, b, a = 235, 250, 255, 170
            img.putpixel((x, y), (r, g, b, a))
    save(img, "block/ice_wall.png")


if __name__ == "__main__":
    ice_wall()
