#!/usr/bin/env python3
"""Generate Wood Floor's mod menu icon: floors laid across part of a stone block.

An isometric close-up of a 2x2 platform of stone with the mod's two pixel
boards laid on three quarters of it, a different wood in each: cherry log ends
(the end grain, rings inside the bark), birch planks and dark oak planks. The
front quarter is still bare stone, so the boards' own thin edges stand up out
of it on both sides, the same two texels the block models give them.

Pure stdlib PNG reader and writer (zlib + struct) so it runs without Pillow,
the same script generated art approach as the rest of the suite. Deterministic:
re-running produces identical bytes. Every texel is cut from the vanilla
Minecraft jar and sampled nearest neighbour, never smoothed, and every face is
mapped the way the mod's block models map it (a plank floor's edge is the
bottom two rows of its planks, a log floor's edge the bottom two rows of the
log's bark).

Usage: python3 generate_icon.py [path/to/minecraft.jar]
"""

import glob
import os
import struct
import sys
import zipfile
import zlib

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "src/main/resources/assets/wood-floor-justfatlard/icon.png")
SIZE = 128

CLEAR = (0, 0, 0, 0)
_JAR = None
_TEXTURES = {}


def minecraft_version():
    """The version this mod targets, so the icon is cut from the same jar the
    mod is built against rather than whatever happens to be cached."""
    path = os.path.join(HERE, "gradle.properties")
    if not os.path.exists(path):
        return None
    for line in open(path):
        key, sep, value = line.partition("=")
        if sep and key.strip() == "minecraft_version":
            return value.strip()
    return None


def find_jar():
    """Loom caches the remapped Minecraft jars after a build; that is where the
    vanilla art comes from. Override with an argument or $MINECRAFT_JAR."""
    global _JAR
    if _JAR:
        return _JAR
    if len(sys.argv) > 1:
        _JAR = sys.argv[1]
        return _JAR
    if os.environ.get("MINECRAFT_JAR"):
        _JAR = os.environ["MINECRAFT_JAR"]
        return _JAR
    cache = os.path.expanduser("~/.gradle/caches/fabric-loom")
    names = ("minecraft-merged.jar", "minecraft-client.jar")
    found = []
    version = minecraft_version()
    if version:
        for name in names:
            found += glob.glob(os.path.join(cache, version, name))
    if not found:
        for name in names:
            found += glob.glob(os.path.join(cache, "*", name))
    if not found:
        sys.exit("no cached Minecraft jar found: build the mod once, "
                 "or pass a jar path as the first argument")
    _JAR = max(found, key=os.path.getmtime)
    return _JAR


def vanilla(name):
    """Read assets/minecraft/textures/block/<name>.png out of the vanilla jar."""
    if name not in _TEXTURES:
        with zipfile.ZipFile(find_jar()) as jar:
            _TEXTURES[name] = decode_png(jar.read("assets/minecraft/textures/block/%s.png" % name))
    return _TEXTURES[name]


def decode_png(data):
    """Minimal PNG reader: no interlacing, every colour type and bit depth
    vanilla actually ships. Returns rows of RGBA tuples."""
    pos = 8
    idat = b""
    width = height = depth = ctype = None
    palette = trns = None
    while pos < len(data):
        (length,) = struct.unpack(">I", data[pos:pos + 4])
        tag = data[pos + 4:pos + 8]
        body = data[pos + 8:pos + 8 + length]
        pos += 12 + length
        if tag == b"IHDR":
            width, height, depth, ctype, _, _, interlace = struct.unpack(">IIBBBBB", body)
            assert interlace == 0, "interlaced PNG not supported"
        elif tag == b"PLTE":
            palette = body
        elif tag == b"tRNS":
            trns = body
        elif tag == b"IDAT":
            idat += body
        elif tag == b"IEND":
            break

    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[ctype]
    stride = (width * channels * depth + 7) // 8
    step = max(1, (channels * depth) // 8)
    raw = zlib.decompress(idat)
    out = bytearray(stride * height)
    prev = bytearray(stride)
    p = 0
    for y in range(height):
        filt = raw[p]
        p += 1
        line = bytearray(raw[p:p + stride])
        p += stride
        if filt == 1:
            for i in range(step, stride):
                line[i] = (line[i] + line[i - step]) & 0xFF
        elif filt == 2:
            for i in range(stride):
                line[i] = (line[i] + prev[i]) & 0xFF
        elif filt == 3:
            for i in range(stride):
                a = line[i - step] if i >= step else 0
                line[i] = (line[i] + ((a + prev[i]) >> 1)) & 0xFF
        elif filt == 4:
            for i in range(stride):
                a = line[i - step] if i >= step else 0
                b = prev[i]
                c = prev[i - step] if i >= step else 0
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - 2 * c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[i] = (line[i] + pr) & 0xFF
        out[y * stride:(y + 1) * stride] = line
        prev = line

    pixels = []
    if depth < 8:
        per = 8 // depth
        mask = (1 << depth) - 1
        for y in range(height):
            base = y * stride
            row = []
            for x in range(width):
                i = x * channels
                value = (out[base + i // per] >> (8 - depth * (i % per + 1))) & mask
                if ctype == 3:
                    r, g, b = palette[value * 3:value * 3 + 3]
                    a = trns[value] if trns and value < len(trns) else 255
                    row.append((r, g, b, a))
                else:
                    v = value * 255 // mask
                    row.append((v, v, v, 255))
            pixels.append(row)
        return pixels

    for y in range(height):
        base = y * stride
        row = []
        for x in range(width):
            i = base + x * channels
            if ctype == 6:
                row.append(tuple(out[i:i + 4]))
            elif ctype == 2:
                row.append((out[i], out[i + 1], out[i + 2], 255))
            elif ctype == 4:
                row.append((out[i], out[i], out[i], out[i + 1]))
            elif ctype == 0:
                row.append((out[i], out[i], out[i], 255))
            else:
                r, g, b = palette[out[i] * 3:out[i] * 3 + 3]
                a = trns[out[i]] if trns and out[i] < len(trns) else 255
                row.append((r, g, b, a))
        pixels.append(row)
    return pixels


def write_png(path, pixels):
    """pixels: rows of RGBA tuples."""
    height = len(pixels)
    width = len(pixels[0])
    raw = b"".join(b"\x00" + b"".join(bytes(px) for px in row) for row in pixels)

    def chunk(tag, body):
        c = tag + body
        return struct.pack(">I", len(body)) + c + struct.pack(">I", zlib.crc32(c))

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    png = (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr)
           + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)
    print("wrote %s (%dx%d)" % (path, width, height))


def shade(px, factor):
    return (min(255, int(px[0] * factor)), min(255, int(px[1] * factor)),
            min(255, int(px[2] * factor)), px[3])


# The view: 2:1 pixel isometric. One texel along x or z is A pixels across and
# A / 2 down; one texel up is B pixels. A = B = 4 puts every texel on whole
# pixels and a block's top in a 128 x 64 diamond: close enough in that the
# boards' two texel edges stand 8 pixels tall, so the frame holds the corner
# where three floors meet rather than the whole platform.
A = 4
B = 4
# The game's own face shading (tops full, north/south 0.8, east/west 0.6),
# taken a step darker on the sides so the boards' edges stay crisp against
# their own tops once the icon is shrunk.
LIGHT = {"up": 1.0, "south": 0.7, "east": 0.55}
# Wood floors are 2 of a block's 16 texels thick, as in the mod's models.
FLOOR = 2
# What the floors are laid on: plain stone, a cool grey that every wood
# stands out from, the dark woods as much as the pale.
BASE = "stone"


def floor_board(cx, cz, top, side):
    """One of the mod's floor blocks lying on the platform in cell (cx, cz):
    the top texture over the whole board, and on its edges the bottom two rows
    of the side texture (uv 0 14 16 16), as the block models have it."""
    x0, z0 = cx * 16, cz * 16
    edge = (side, (0, 14, 16, 16))
    return ((x0, 16, z0, x0 + 16, 16 + FLOOR, z0 + 16),
            {"up": (top, (0, 0, 16, 16)), "south": edge, "east": edge})


def stone_block(cx, cz):
    x0, z0 = cx * 16, cz * 16
    face = (BASE, (0, 0, 16, 16))
    return ((x0, 0, z0, x0 + 16, 16, z0 + 16),
            {"up": face, "south": face, "east": face})


def scene():
    """A 2x2 platform of stone, one block tall, and three floors on it:
    cherry log ends at the back (the end grain, rings inside the bark), birch
    planks to the west, dark oak planks to the east. The front cell, nearest
    the viewer, is left bare, so the edges of the birch and dark oak boards
    stand up off the stone on either side of it."""
    boxes = [stone_block(cx, cz) for cx in (0, 1) for cz in (0, 1)]
    boxes.append(floor_board(0, 0, "cherry_log_top", "cherry_log"))
    boxes.append(floor_board(0, 1, "birch_planks", "birch_planks"))
    boxes.append(floor_board(1, 0, "dark_oak_planks", "dark_oak_planks"))
    return boxes


def sample(name, uv, s, t):
    """The texel at fractions s, t across uv rectangle uv (in 1/16 of the
    texture, as in model JSON)."""
    tex = vanilla(name)
    n = len(tex)
    u1, v1, u2, v2 = uv
    u = (u1 + s * (u2 - u1)) * n / 16.0
    v = (v1 + t * (v2 - v1)) * n / 16.0
    return tex[min(n - 1, max(0, int(v)))][min(n - 1, max(0, int(u)))]


def render(boxes, ox, oy):
    """Cast each pixel centre along the view onto every visible face; the
    nearest hit wins. Screen: u = ox + (x - z) * A, v = oy + (x + z) * A / 2
    - y * B, so the viewer looks along -(1, A / B, 1). Returns the pixels and,
    for each, which (box, face) it shows, for the edge pass."""
    pixels = [[CLEAR] * SIZE for _ in range(SIZE)]
    owner = [[None] * SIZE for _ in range(SIZE)]
    eps = 1e-9
    for v in range(SIZE):
        for u in range(SIZE):
            p = (u + 0.5 - ox) / A          # x - z
            best = None
            for i, ((x0, y0, z0, x1, y1, z1), faces) in enumerate(boxes):
                # Top, at y1.
                q = (v + 0.5 - oy + y1 * B) / (A / 2.0)   # x + z
                x, z = (p + q) / 2, (q - p) / 2
                if x0 - eps <= x < x1 and z0 - eps <= z < z1:
                    hit = (x + z + y1 * A / B, i, "up", (x - x0) / (x1 - x0), (z - z0) / (z1 - z0))
                    if best is None or hit[0] > best[0]:
                        best = hit
                # South face, at z1.
                x = p + z1
                y = (oy + (x + z1) * A / 2.0 - (v + 0.5)) / B
                if x0 <= x < x1 and y0 < y <= y1:
                    hit = (x + z1 + y * A / B, i, "south", (x - x0) / (x1 - x0), (y1 - y) / (y1 - y0))
                    if best is None or hit[0] > best[0]:
                        best = hit
                # East face, at x1.
                z = x1 - p
                y = (oy + (x1 + z) * A / 2.0 - (v + 0.5)) / B
                if z0 <= z < z1 and y0 < y <= y1:
                    hit = (x1 + z + y * A / B, i, "east", (z1 - z) / (z1 - z0), (y1 - y) / (y1 - y0))
                    if best is None or hit[0] > best[0]:
                        best = hit
            if best:
                _, i, face, s, t = best
                name, uv = boxes[i][1][face]
                pixels[v][u] = shade(sample(name, uv, s, t), LIGHT[face])
                owner[v][u] = (i, face)
    return pixels, owner


# The edge pass: a lit rim (the top's own colour taken RIM of the way to
# white) along every top face's front edges, where it turns
# down into a side, and a dark line round the silhouette and along the foot of
# every board where it meets the stone, so the two pixel edge reads as a thing
# lying on the block and not a stripe painted on it.
RIM = 0.3
OUTLINE = (0x1E, 0x17, 0x12, 0xFF)


def edges(pixels, owner, boxes):
    out = [row[:] for row in pixels]
    for v in range(SIZE):
        for u in range(SIZE):
            here = owner[v][u]
            if here is None:
                near = [owner[v + dv][u + du] for du, dv in ((1, 0), (-1, 0), (0, 1), (0, -1))
                        if 0 <= u + du < SIZE and 0 <= v + dv < SIZE]
                if any(n is not None for n in near):
                    out[v][u] = OUTLINE
                continue
            i, face = here
            below = owner[v + 1][u] if v + 1 < SIZE else None
            if face == "up" and below is not None and below[1] != "up" and below[0] == i:
                p = pixels[v][u]
                out[v][u] = tuple(int(c + (255 - c) * RIM) for c in p[:3]) + (255,)
            # The foot of a board's edge, where the stone's top shows below it.
            board = boxes[i][0][4] - boxes[i][0][1] == FLOOR
            if board and face != "up" and below is not None and below[0] != i:
                out[v + 1][u] = OUTLINE
    return out


def build_icon():
    boxes = scene()
    # Origin: the corner where the three floors and the bare cell meet, (16,
    # 18, 16), at the centre column and 70 pixels down; that leaves the tip of
    # the cherry board's back corner just inside the top edge, and the stone
    # running off the bottom.
    ox, oy = SIZE // 2, 78
    pixels, owner = render(boxes, ox, oy)
    return edges(pixels, owner, boxes)


if __name__ == "__main__":
    icon = build_icon()
    assert len(icon) == SIZE and len(icon[0]) == SIZE, "mod menu icons are 128x128"
    write_png(OUT, icon)
