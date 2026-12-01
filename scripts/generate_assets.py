import os
import glob
import math
from PIL import Image, ImageDraw


def draw_pin_mark(draw, cx, cy, scale, with_shield=True, size=512):
    if with_shield:
        pad = int(24 * scale)
        r = int(116 * scale)
        draw.rounded_rectangle(
            [pad, pad, size - pad, size - pad],
            radius=r,
            fill=(79, 70, 229, 255),
            outline=(129, 140, 248, 255),
            width=max(2, int(6 * scale)),
        )
        draw.ellipse(
            [cx - int(146 * scale), cy - int(146 * scale), cx + int(146 * scale), cy + int(146 * scale)],
            outline=(199, 210, 254, 115),
            width=max(1, int(4 * scale)),
        )
        draw.ellipse(
            [cx - int(116 * scale), cy - int(116 * scale), cx + int(116 * scale), cy + int(116 * scale)],
            outline=(224, 231, 255, 145),
            width=max(1, int(3 * scale)),
        )
    else:
        for radius, col, w in [
            (int(142 * scale), (199, 210, 254, 110), 4),
            (int(104 * scale), (224, 231, 255, 145), 4),
        ]:
            draw.ellipse(
                [cx - radius, cy - radius, cx + radius, cy + radius],
                outline=col,
                width=max(1, int(w * scale)),
            )

    pin_r = int(102 * scale)
    tip_y = cy + int(172 * scale)
    points = []
    for deg in range(155, 386):
        rad = math.radians(deg)
        points.append((cx + pin_r * math.cos(rad), cy + pin_r * math.sin(rad)))
    points.append((cx, tip_y))
    draw.polygon(points, fill=(255, 255, 255, 255))

    inner_r = int(46 * scale)
    draw.ellipse(
        [cx - inner_r, cy - inner_r, cx + inner_r, cy + inner_r],
        fill=(49, 46, 129, 255),
    )

    dot_r = int(24 * scale)
    draw.ellipse(
        [cx - dot_r, cy - dot_r, cx + dot_r, cy + dot_r],
        fill=(16, 185, 129, 255),
    )
    center_r = int(9 * scale)
    draw.ellipse(
        [cx - center_r, cy - center_r, cx + center_r, cy + center_r],
        fill=(255, 255, 255, 255),
    )

    pulse_y = cy + int(202 * scale)
    draw.ellipse(
        [cx - int(62 * scale), pulse_y - int(14 * scale), cx + int(62 * scale), pulse_y + int(14 * scale)],
        outline=(52, 211, 153, 220),
        width=max(1, int(5 * scale)),
    )
    draw.ellipse(
        [cx - int(32 * scale), pulse_y - int(7 * scale), cx + int(32 * scale), pulse_y + int(7 * scale)],
        outline=(255, 255, 255, 230),
        width=max(1, int(4 * scale)),
    )


def generate_png_logo(size=512):
    ss = size * 2
    img = Image.new('RGBA', (ss, ss), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    scale = ss / 512.0
    draw_pin_mark(draw, ss // 2, int(216 * scale), scale, with_shield=True, size=ss)
    return img.resize((size, size), Image.Resampling.LANCZOS)


def generate_adaptive_foreground(size=512):
    ss = size * 2
    img = Image.new('RGBA', (ss, ss), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    scale = (ss * 0.66) / 512.0
    draw_pin_mark(draw, ss // 2, int(ss * 0.45), scale, with_shield=False, size=ss)
    return img.resize((size, size), Image.Resampling.LANCZOS)


def create_splash_image(width, height):
    img = Image.new('RGBA', (width, height), (248, 250, 252, 255))
    draw = ImageDraw.Draw(img)

    cx, cy = width // 2, height // 2
    min_dim = min(width, height)

    max_r = int(min_dim * 0.62)
    for r in range(max_r, 0, -max(4, max_r // 40)):
        t = 1.0 - (r / max_r)
        col = (
            int(248 - 10 * t),
            int(250 - 8 * t),
            int(252 + 3 * t),
            255,
        )
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=col)

    logo_size = max(112, int(min_dim * 0.32))
    logo = generate_png_logo(logo_size)
    img.paste(logo, (cx - logo_size // 2, cy - logo_size // 2), logo)
    return img.convert('RGB')


logo_512 = generate_png_logo(512)
fg_512 = generate_adaptive_foreground(512)

android_sizes = {
    'android/app/src/main/res/mipmap-mdpi': 48,
    'android/app/src/main/res/mipmap-hdpi': 72,
    'android/app/src/main/res/mipmap-xhdpi': 96,
    'android/app/src/main/res/mipmap-xxhdpi': 144,
    'android/app/src/main/res/mipmap-xxxhdpi': 192,
}

for folder, s in android_sizes.items():
    if os.path.exists(folder):
        resized = logo_512.resize((s, s), Image.Resampling.LANCZOS)
        resized.save(os.path.join(folder, 'ic_launcher.png'))
        resized.save(os.path.join(folder, 'ic_launcher_round.png'))
        fg_resized = fg_512.resize((int(s * 1.5), int(s * 1.5)), Image.Resampling.LANCZOS)
        fg_resized.save(os.path.join(folder, 'ic_launcher_foreground.png'))
        print(f"Updated Android icons in {folder} ({s}x{s})")

for splash_path in sorted(glob.glob('android/app/src/main/res/drawable*/splash.png')):
    with Image.open(splash_path) as existing:
        w, h = existing.size
    splash = create_splash_image(w, h)
    splash.save(splash_path)
    print(f"Updated splash cover {splash_path} ({w}x{h})")

print("Android visual assets successfully generated!")
