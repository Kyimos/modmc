"""
Texture épée kawaii + bande verticale animée (halo rose).
Relancer après édition : python tools/build_kawaii_sword_texture.py
"""
from __future__ import annotations

import math
from pathlib import Path

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/modmc/textures/item/kawaii_sword.png"
FRAMES = 6
W = H = 64


def draw_frame(frame_index: int) -> Image.Image:
	"""Une frame 64x64 : halo derrière, puis épée jaune/rose reliée (sans trou)."""
	pulse = 0.4 + 0.6 * (0.5 + 0.5 * math.sin(frame_index * (2 * math.pi / FRAMES)))
	img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
	px = img.load()

	# --- Halo rose (derrière), intensité selon frame ---
	cx, cy = 34, 34
	for r in range(26, 6, -1):
		base_a = int(55 * pulse * (26 - r) / 20)
		if base_a < 4:
			continue
		for dy in range(-r, r + 1):
			for dx in range(-r, r + 1):
				d2 = dx * dx + dy * dy
				if (r - 2) * (r - 2) < d2 <= r * r:
					x, y = cx + dx, cy + dy
					if 0 <= x < W and 0 <= y < H:
						a = min(255, base_a + r // 4)
						r0, g0, b0, a0 = px[x, y]
						nr, ng, nb = 255, 140, 195
						if a0 == 0:
							px[x, y] = (nr, ng, nb, a)
						else:
							t = a / 255.0
							px[x, y] = (
								int(r0 * (1 - t) + nr * t),
								int(g0 * (1 - t) + ng * t),
								int(b0 * (1 - t) + nb * t),
								min(255, a0 + a),
							)

	draw = ImageDraw.Draw(img)

	# Contour sombre (silhouette un peu plus épaisse derrière)
	blade_tip = (50, 12)
	blade_base = (33, 37)
	draw.line([blade_tip, blade_base], fill=(120, 50, 70, 255), width=18, joint="curve")

	# Lame jaune (grosse ligne = pas de « trou » avec la garde)
	draw.line([blade_tip, blade_base], fill=(255, 214, 60, 255), width=14, joint="curve")
	# Reflet clair
	draw.line([(48, 14), (35, 35)], fill=(255, 248, 180, 255), width=6, joint="curve")
	# Tranchant
	draw.line([(51, 13), (34, 36)], fill=(230, 180, 40, 255), width=3, joint="curve")

	# Garde rose (large, chevauche la base de lame)
	draw.rounded_rectangle([24, 35, 46, 45], radius=4, fill=(255, 105, 150, 255), outline=(170, 45, 95, 255), width=2)
	# Petits cœurs sur la garde (pixels)
	for sx, sy in [(27, 39), (40, 39)]:
		draw.rectangle([sx, sy, sx + 2, sy + 2], fill=(255, 230, 240, 255))

	# Manche (collé sous la garde, même largeur que trou central garde)
	draw.rounded_rectangle([31, 44, 39, 59], radius=3, fill=(255, 155, 185, 255), outline=(190, 70, 120, 255), width=2)
	# Spirale / grip (lignes)
	for yy in range(47, 58, 3):
		draw.line([(33, yy), (37, yy)], fill=(220, 90, 130, 255), width=1)

	# Pommeau boule rose
	draw.ellipse([29, 57, 41, 63], fill=(255, 95, 145, 255), outline=(150, 35, 85, 255), width=1)

	return img


def main() -> None:
	strip = Image.new("RGBA", (W, H * FRAMES), (0, 0, 0, 0))
	for f in range(FRAMES):
		strip.paste(draw_frame(f), (0, f * H))
	OUT.parent.mkdir(parents=True, exist_ok=True)
	strip.save(OUT, "PNG")
	print("OK", OUT, strip.size)


if __name__ == "__main__":
	main()
