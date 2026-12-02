import os
import glob
import math
from PIL import Image, ImageDraw, ImageFilter


def lerp_color(c1, c2, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(len(c1)))


def create_ocean_gradient(size):
    """Creates a smooth Ocean Blue diagonal + atmospheric cyan glow background."""
    img = Image.new("RGBA", (size, size), (2, 56, 102, 255))
    px = img.load()
    c_top_left = (14, 165, 233)   # #0EA5E9 bright cyan-ocean
    c_mid = (2, 119, 189)         # #0277BD ocean blue
    c_bot_right = (2, 48, 92)     # #02305C deep ocean navy

    inv_denom = 1.0 / (2.0 * max(1, size - 1))
    for y in range(size):
        for x in range(size):
            diag = (x + y) * inv_denom
            if diag < 0.5:
                base = lerp_color(c_top_left, c_mid, diag * 2.0)
            else:
                base = lerp_color(c_mid, c_bot_right, (diag - 0.5) * 2.0)

            # Soft cyan radial highlight behind top-center pin area
            dx = (x - size * 0.44) / (size * 0.55)
            dy = (y - size * 0.34) / (size * 0.55)
            d2 = dx * dx + dy * dy
            glow = max(0.0, 1.0 - d2) ** 1.8 * 0.28
            col = lerp_color(base, (125, 211, 252), glow)
            px[x, y] = (col[0], col[1], col[2], 255)
    return img


def draw_skyline_and_road(canvas, cx, cy, unit):
    """Draws cyan/light-blue city skyline buildings and curved road/map waves."""
    sky_layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(sky_layer)

    c_bright = (186, 230, 253, 235)  # #BAE6FD
    c_mid = (103, 232, 249, 215)     # cyan-sky highlight
    c_soft = (56, 189, 248, 175)     # #38BDF8
    c_cut = (2, 62, 115, 200)        # dark ocean cutout for windows

    horizon_y = cy + unit * 0.165

    # Left skyline buildings (back to front)
    # Far-left short building
    bx0, by0 = cx - unit * 0.365, horizon_y - unit * 0.085
    bx1, by1 = cx - unit * 0.305, horizon_y + unit * 0.015
    d.polygon([(bx0, by0 + unit * 0.018), ((bx0 + bx1) / 2, by0), (bx1, by0 + unit * 0.018), (bx1, by1), (bx0, by1)], fill=c_mid)
    d.rectangle([bx0 + unit * 0.018, by0 + unit * 0.032, bx0 + unit * 0.028, by1 - unit * 0.02], fill=c_cut)
    d.rectangle([bx0 + unit * 0.036, by0 + unit * 0.032, bx0 + unit * 0.046, by1 - unit * 0.02], fill=c_cut)

    # Inner left slim building
    d.rectangle([cx - unit * 0.302, horizon_y - unit * 0.125, cx - unit * 0.258, horizon_y + unit * 0.01], fill=c_soft)

    # Tall signature left tower with stepped roof & spire
    tx0, ty0 = cx - unit * 0.255, horizon_y - unit * 0.205
    tx1, ty1 = cx - unit * 0.175, horizon_y + unit * 0.01
    d.rectangle([tx0, ty0 + unit * 0.022, tx1, ty1], fill=c_bright)
    d.rectangle([tx0 + unit * 0.016, ty0, tx1 - unit * 0.016, ty0 + unit * 0.024], fill=c_bright)
    d.rectangle([((tx0 + tx1) / 2) - unit * 0.004, ty0 - unit * 0.026, ((tx0 + tx1) / 2) + unit * 0.004, ty0], fill=c_bright)
    # Windows
    for wx in [0.020, 0.046]:
        d.rectangle([tx0 + unit * wx, ty0 + unit * 0.044, tx0 + unit * (wx + 0.014), ty0 + unit * 0.095], fill=c_cut)
    d.rectangle([tx0 + unit * 0.020, ty0 + unit * 0.112, tx0 + unit * 0.034, ty0 + unit * 0.155], fill=c_cut)

    # Inner-left lower building tucked behind pin
    d.rectangle([cx - unit * 0.170, horizon_y - unit * 0.115, cx - unit * 0.095, horizon_y + unit * 0.01], fill=c_soft)
    d.rectangle([cx - unit * 0.152, horizon_y - unit * 0.092, cx - unit * 0.136, horizon_y - unit * 0.030], fill=c_cut)

    # Right skyline buildings
    # Inner-right medium building
    d.rectangle([cx + unit * 0.090, horizon_y - unit * 0.125, cx + unit * 0.165, horizon_y + unit * 0.01], fill=c_soft)
    d.rectangle([cx + unit * 0.115, horizon_y - unit * 0.095, cx + unit * 0.135, horizon_y - unit * 0.035], fill=c_cut)

    # Tall signature right tower with spire
    rx0, ry0 = cx + unit * 0.168, horizon_y - unit * 0.220
    rx1, ry1 = cx + unit * 0.245, horizon_y + unit * 0.01
    d.polygon([
        (rx0, ry0 + unit * 0.036),
        (rx0 + unit * 0.022, ry0 + unit * 0.012),
        (rx1 - unit * 0.022, ry0 + unit * 0.012),
        (rx1, ry0 + unit * 0.036),
        (rx1, ry1),
        (rx0, ry1),
    ], fill=c_bright)
    d.rectangle([((rx0 + rx1) / 2) - unit * 0.0045, ry0 - unit * 0.026, ((rx0 + rx1) / 2) + unit * 0.0045, ry0 + unit * 0.014], fill=c_bright)
    d.rectangle([rx0 + unit * 0.020, ry0 + unit * 0.052, rx0 + unit * 0.036, ry0 + unit * 0.115], fill=c_cut)
    d.rectangle([rx0 + unit * 0.045, ry0 + unit * 0.052, rx0 + unit * 0.059, ry0 + unit * 0.115], fill=c_cut)

    # Far-right stepped building
    fx0, fy0 = cx + unit * 0.252, horizon_y - unit * 0.115
    fx1, fy1 = cx + unit * 0.345, horizon_y + unit * 0.015
    d.polygon([
        (fx0, fy0 + unit * 0.020),
        (fx0 + unit * 0.030, fy0),
        (fx1, fy0 + unit * 0.024),
        (fx1, fy1),
        (fx0, fy1),
    ], fill=c_mid)
    d.rectangle([fx0 + unit * 0.022, fy0 + unit * 0.038, fx0 + unit * 0.034, fy1 - unit * 0.02], fill=c_cut)
    d.rectangle([fx0 + unit * 0.048, fy0 + unit * 0.038, fx0 + unit * 0.060, fy1 - unit * 0.02], fill=c_cut)

    # Curved hill / horizon arc across bottom behind road
    road_layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    rd = ImageDraw.Draw(road_layer)

    # Smooth tapering cyan horizon wave ribbons left & right
    left_top, left_bot = [], []
    for i in range(41):
        t = i / 40.0
        px_x = cx - unit * 0.42 + t * unit * 0.41
        y_center = horizon_y + unit * (0.042 - 0.036 * math.sin(t * math.pi * 0.85))
        half_h = unit * 0.017 * (math.sin(t * math.pi * 0.92) ** 0.7)
        left_top.append((px_x, y_center - half_h))
        left_bot.append((px_x, y_center + half_h))
    rd.polygon(left_top + list(reversed(left_bot)), fill=(56, 189, 248, 185))

    right_top, right_bot = [], []
    for i in range(41):
        t = i / 40.0
        px_x = cx - unit * 0.02 + t * unit * 0.44
        y_center = horizon_y + unit * (0.036 + 0.022 * math.sin(t * math.pi * 1.05))
        half_h = unit * 0.016 * (math.sin(max(0.08, t) * math.pi * 0.95) ** 0.7)
        right_top.append((px_x, y_center - half_h))
        right_bot.append((px_x, y_center + half_h))
    rd.polygon(right_top + list(reversed(right_bot)), fill=(103, 232, 249, 200))

    # Sweeping curved S-road with smooth continuous tapering (no elbow/kink)
    outer_pts = []
    inner_pts = []
    steps = 64
    for i in range(steps + 1):
        t = i / float(steps)
        center_x = cx + unit * (0.31 * ((1 - t) ** 1.85) - 0.21 * math.sin(t * math.pi) * (1 - 0.35 * t))
        center_y = horizon_y + unit * (0.168 * ((1 - t) ** 1.15) - 0.004 * t)
        width = unit * (0.068 * (t ** 0.55) * ((1.0 - t) ** 0.85) * 2.15 + 0.003)

        nt = min(1.0, t + 0.015)
        nx = cx + unit * (0.31 * ((1 - nt) ** 1.85) - 0.21 * math.sin(nt * math.pi) * (1 - 0.35 * nt))
        ny = horizon_y + unit * (0.168 * ((1 - nt) ** 1.15) - 0.004 * nt)
        dx, dy = nx - center_x, ny - center_y
        mag = math.hypot(dx, dy) or 1.0
        perp_x, perp_y = -dy / mag, dx / mag
        outer_pts.append((center_x + perp_x * width * 0.5, center_y + perp_y * width * 0.5))
        inner_pts.append((center_x - perp_x * width * 0.5, center_y - perp_y * width * 0.5))

    road_poly = outer_pts + list(reversed(inner_pts))
    rd.polygon(road_poly, fill=(125, 211, 252, 235))
    rd.line(outer_pts, fill=(224, 242, 254, 245), width=max(2, int(unit * 0.0055)))
    rd.line(inner_pts, fill=(186, 230, 253, 230), width=max(2, int(unit * 0.0045)))

    # Dashed lane center markings along foreground curve
    for i in range(8, steps - 10, 8):
        seg = []
        for j in range(i, min(steps - 6, i + 4)):
            t = j / float(steps)
            mx = cx + unit * (0.31 * ((1 - t) ** 1.85) - 0.21 * math.sin(t * math.pi) * (1 - 0.35 * t))
            my = horizon_y + unit * (0.168 * ((1 - t) ** 1.15) - 0.004 * t)
            seg.append((mx, my))
        if len(seg) >= 2:
            rd.line(seg, fill=(3, 75, 128, 225), width=max(2, int(unit * 0.0065)))

    canvas.alpha_composite(sky_layer)
    canvas.alpha_composite(road_layer)


def draw_location_pin(canvas, cx, cy, unit):
    """Draws a large glowing white location pin with subtle depth & cyan/ocean inner accent."""
    pin_layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    pd = ImageDraw.Draw(pin_layer)

    pin_cy = cy - unit * 0.115
    pin_r = unit * 0.155
    tip_y = cy + unit * 0.172

    points = []
    for deg in range(152, 389, 2):
        rad = math.radians(deg)
        points.append((cx + pin_r * math.cos(rad), pin_cy + pin_r * math.sin(rad)))

    p_right = (cx + pin_r * math.cos(math.radians(388)), pin_cy + pin_r * math.sin(math.radians(388)))
    for i in range(1, 21):
        t = i / 20.0
        ctrl = (cx + pin_r * 0.68, pin_cy + pin_r * 1.18)
        x = (1 - t) ** 2 * p_right[0] + 2 * (1 - t) * t * ctrl[0] + t ** 2 * cx
        y = (1 - t) ** 2 * p_right[1] + 2 * (1 - t) * t * ctrl[1] + t ** 2 * tip_y
        points.append((x, y))

    p_left = (cx + pin_r * math.cos(math.radians(152)), pin_cy + pin_r * math.sin(math.radians(152)))
    for i in range(1, 21):
        t = i / 20.0
        ctrl = (cx - pin_r * 0.68, pin_cy + pin_r * 1.18)
        x = (1 - t) ** 2 * cx + 2 * (1 - t) * t * ctrl[0] + t ** 2 * p_left[0]
        y = (1 - t) ** 2 * tip_y + 2 * (1 - t) * t * ctrl[1] + t ** 2 * p_left[1]
        points.append((x, y))

    # Drop shadow
    shadow = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    offset_y = unit * 0.018
    sd.polygon([(p[0], p[1] + offset_y) for p in points], fill=(1, 24, 52, 135))
    shadow = shadow.filter(ImageFilter.GaussianBlur(radius=max(2, unit * 0.025)))
    canvas.alpha_composite(shadow)

    # White pin body
    pd.polygon(points, fill=(255, 255, 255, 255))

    # Deep Ocean Blue hole + soft cyan center circle
    inner_r = unit * 0.072
    pd.ellipse(
        [cx - inner_r, pin_cy - inner_r, cx + inner_r, pin_cy + inner_r],
        fill=(4, 72, 128, 255),
    )

    dot_r = unit * 0.032
    pd.ellipse(
        [cx - dot_r, pin_cy - dot_r, cx + dot_r, pin_cy + dot_r],
        fill=(56, 189, 248, 255),
    )
    glint_r = unit * 0.013
    pd.ellipse(
        [cx - glint_r - unit * 0.007, pin_cy - glint_r - unit * 0.007,
         cx + glint_r - unit * 0.007, pin_cy + glint_r - unit * 0.007],
        fill=(224, 242, 254, 230),
    )

    canvas.alpha_composite(pin_layer)


def generate_full_rounded_icon(size=512):
    ss = size * 3
    bg = create_ocean_gradient(ss)

    mask = Image.new("L", (ss, ss), 0)
    md = ImageDraw.Draw(mask)
    radius = int(ss * 0.235)
    md.rounded_rectangle([0, 0, ss - 1, ss - 1], radius=radius, fill=255)

    canvas = Image.new("RGBA", (ss, ss), (0, 0, 0, 0))
    canvas.paste(bg, (0, 0), mask)

    cx, cy = ss * 0.5, ss * 0.51
    unit = ss * 0.96
    draw_skyline_and_road(canvas, cx, cy, unit)
    draw_location_pin(canvas, cx, cy, unit)

    return canvas.resize((size, size), Image.Resampling.LANCZOS)


def generate_round_icon(size=512):
    ss = size * 3
    bg = create_ocean_gradient(ss)
    mask = Image.new("L", (ss, ss), 0)
    ImageDraw.Draw(mask).ellipse([0, 0, ss - 1, ss - 1], fill=255)

    canvas = Image.new("RGBA", (ss, ss), (0, 0, 0, 0))
    canvas.paste(bg, (0, 0), mask)
    cx, cy = ss * 0.5, ss * 0.51
    unit = ss * 0.90
    draw_skyline_and_road(canvas, cx, cy, unit)
    draw_location_pin(canvas, cx, cy, unit)
    return canvas.resize((size, size), Image.Resampling.LANCZOS)


def generate_adaptive_foreground(size=432):
    """Generates Android Adaptive Icon foreground (artwork safely inside inner 60% zone)."""
    ss = size * 3
    canvas = Image.new("RGBA", (ss, ss), (0, 0, 0, 0))
    cx, cy = ss * 0.5, ss * 0.505
    # 60% scale ensures zero clipping under circle, squircle, or Android 12+ splash mask
    unit = ss * 0.65
    draw_skyline_and_road(canvas, cx, cy, unit)
    draw_location_pin(canvas, cx, cy, unit)
    return canvas.resize((size, size), Image.Resampling.LANCZOS)


def create_ocean_gradient_fast(width, height):
    """Smooth Ocean Blue gradient without per-pixel Python loop for large splash sheets."""
    base = create_ocean_gradient(256)
    return base.resize((width, height), Image.Resampling.BICUBIC)


def create_splash_image(width, height):
    """Generates system splash fallback drawable with Ocean Blue gradient + centered logo."""
    base = create_ocean_gradient_fast(width, height)
    logo_size = max(120, int(min(width, height) * 0.30))
    logo = generate_full_rounded_icon(logo_size)
    base.paste(logo, ((width - logo_size) // 2, (height - logo_size) // 2), logo)
    return base.convert("RGB")


if __name__ == "__main__":
    logo_512 = generate_full_rounded_icon(512)
    os.makedirs("android/app/src/main/res/drawable-nodpi", exist_ok=True)
    logo_512.save("android/app/src/main/res/drawable-nodpi/lokify_logo.png")
    print("Saved drawable-nodpi/lokify_logo.png (512x512)")

    round_512 = generate_round_icon(512)
    fg_432 = generate_adaptive_foreground(432)

    android_sizes = {
        "android/app/src/main/res/mipmap-mdpi": (48, 108),
        "android/app/src/main/res/mipmap-hdpi": (72, 162),
        "android/app/src/main/res/mipmap-xhdpi": (96, 216),
        "android/app/src/main/res/mipmap-xxhdpi": (144, 324),
        "android/app/src/main/res/mipmap-xxxhdpi": (192, 432),
    }

    for folder, (icon_px, fg_px) in android_sizes.items():
        if os.path.exists(folder):
            logo_512.resize((icon_px, icon_px), Image.Resampling.LANCZOS).save(os.path.join(folder, "ic_launcher.png"))
            round_512.resize((icon_px, icon_px), Image.Resampling.LANCZOS).save(os.path.join(folder, "ic_launcher_round.png"))
            fg_432.resize((fg_px, fg_px), Image.Resampling.LANCZOS).save(os.path.join(folder, "ic_launcher_foreground.png"))
            print(f"Updated Android icons in {folder} ({icon_px}px / fg {fg_px}px)")

    for splash_path in sorted(glob.glob("android/app/src/main/res/drawable*/splash.png")):
        with Image.open(splash_path) as existing:
            w, h = existing.size
        create_splash_image(w, h).save(splash_path)
        print(f"Updated splash cover {splash_path} ({w}x{h})")

    print("All Ocean Blue Lokify visual assets generated!")
