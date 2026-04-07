"""
Rend vraiment transparents les pixels de fond (blanc / gris type « damier »)
en partant des bords de l'image — évite le damier visible en jeu.

Usage : python tools/fix_item_transparency.py
"""
from __future__ import annotations

from collections import deque
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/modmc/textures/item"
# L’épée est générée en PIL avec alpha correcte ; le damier vient surtout des PNG exportés (céréales).
FILES = ["cereal_box.png"]


def is_seed_background(r: int, g: int, b: int, a: int) -> bool:
	"""Pixel « vide » typique (export sans alpha) : blanc, gris clair, damier."""
	if a < 8:
		return True
	# ne pas manger les roses/magentas de la boîte ou de l’épée
	if r > 150 and g < 220 and b > 130 and (r - g) > 15:
		return False
	if r > 180 and b > 160 and g < 200 and (r + b) > 2 * g + 40:
		return False
	mx, mn = max(r, g, b), min(r, g, b)
	if mx - mn > 55:
		return False
	if mx < 95:
		return False
	if mn > 175:
		return True
	return False


def flood_transparent(img: Image.Image) -> Image.Image:
	img = img.convert("RGBA")
	w, h = img.size
	px = img.load()
	seen = [[False] * w for _ in range(h)]
	q: deque[tuple[int, int]] = deque()

	for x in range(w):
		for y in (0, h - 1):
			if not seen[y][x] and is_seed_background(*px[x, y]):
				seen[y][x] = True
				q.append((x, y))
	for y in range(h):
		for x in (0, w - 1):
			if not seen[y][x] and is_seed_background(*px[x, y]):
				seen[y][x] = True
				q.append((x, y))

	while q:
		x, y = q.popleft()
		px[x, y] = (0, 0, 0, 0)
		for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
			nx, ny = x + dx, y + dy
			if 0 <= nx < w and 0 <= ny < h and not seen[ny][nx]:
				r, g, b, a = px[nx, ny]
				if is_seed_background(r, g, b, a):
					seen[ny][nx] = True
					q.append((nx, ny))
	return img


def main() -> None:
	for name in FILES:
		p = ROOT / name
		if not p.exists():
			print("skip (absent):", p)
			continue
		im = Image.open(p)
		out = flood_transparent(im)
		out.save(p, "PNG")
		print("OK", p)


if __name__ == "__main__":
	main()
