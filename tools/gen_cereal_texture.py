"""Génère assets/modmc/textures/item/cereal_box.png (32x32, style boîte kawaii)."""
from __future__ import annotations

import struct
import zlib
from pathlib import Path


def _chunk(tag: bytes, data: bytes) -> bytes:
	crc = zlib.crc32(tag + data) & 0xFFFFFFFF
	return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", crc)


def write_png_rgba(path: Path, width: int, height: int, rgba: bytes) -> None:
	if len(rgba) != width * height * 4:
		raise ValueError("rgba size mismatch")
	sig = b"\x89PNG\r\n\x1a\n"
	ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
	raw = b""
	for y in range(height):
		raw += b"\x00" + rgba[y * width * 4 : (y + 1) * width * 4]
	comp = zlib.compress(raw, 9)
	png = sig + _chunk(b"IHDR", ihdr) + _chunk(b"IDAT", comp) + _chunk(b"IEND", b"")
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_bytes(png)


def rgba(r: int, g: int, b: int, a: int = 255) -> tuple[int, int, int, int]:
	return (r, g, b, a)


def draw_pixel(buf: bytearray, w: int, x: int, y: int, c: tuple[int, int, int, int]) -> None:
	if 0 <= x < w and 0 <= y < len(buf) // (w * 4):
		i = (y * w + x) * 4
		buf[i : i + 4] = bytes(c)


def fill_rect(buf: bytearray, w: int, x0: int, y0: int, x1: int, y1: int, c: tuple[int, int, int, int]) -> None:
	for y in range(y0, y1):
		for x in range(x0, x1):
			draw_pixel(buf, w, x, y, c)


def main() -> None:
	w = h = 32
	buf = bytearray(w * h * 4)
	# fond transparent
	for i in range(0, len(buf), 4):
		buf[i : i + 4] = b"\x00\x00\x00\x00"

	# Boîte (perspective simple)
	light = rgba(255, 170, 205)
	mid = rgba(235, 140, 185)
	dark = rgba(190, 90, 140)
	outline = rgba(90, 40, 65)
	white = rgba(255, 255, 255)
	red = rgba(230, 60, 95)
	bow_dark = rgba(180, 30, 70)

	# face avant
	fill_rect(buf, w, 6, 8, 25, 28, light)
	# côté droit (ombre)
	fill_rect(buf, w, 25, 10, 30, 26, mid)
	# haut de la boîte
	for x in range(7, 26):
		for y in range(6, 9):
			t = (x + y) % 3
			c = light if t != 0 else rgba(255, 185, 215)
			draw_pixel(buf, w, x, y, c)

	# bordures
	for x in range(6, 26):
		draw_pixel(buf, w, x, 8, outline)
		draw_pixel(buf, w, x, 27, outline)
	for y in range(8, 28):
		draw_pixel(buf, w, 6, y, outline)
		draw_pixel(buf, w, 25, y, outline)
	for y in range(10, 26):
		draw_pixel(buf, w, 30, y, outline)
	for x in range(25, 30):
		draw_pixel(buf, w, x, 9, outline)
		draw_pixel(buf, w, x, 25, outline)

	# bandeau "MEOW"
	fill_rect(buf, w, 8, 10, 24, 15, bow_dark)
	for x in range(9, 23):
		draw_pixel(buf, w, x, 11, white)
		draw_pixel(buf, w, x, 12, white)
		draw_pixel(buf, w, x, 13, white)

	# texte mini "CRUNCH"
	fill_rect(buf, w, 9, 17, 22, 18, rgba(255, 240, 250))

	# Nœud kawaii
	for (x, y) in [
		(14, 19),
		(15, 19),
		(16, 19),
		(13, 20),
		(14, 20),
		(15, 20),
		(16, 20),
		(17, 20),
		(12, 21),
		(13, 21),
		(14, 21),
		(15, 21),
		(16, 21),
		(17, 21),
		(18, 21),
	]:
		draw_pixel(buf, w, x, y, red)
	for (x, y) in [(14, 22), (15, 22), (16, 22), (15, 23)]:
		draw_pixel(buf, w, x, y, bow_dark)

	# petit visage mignon (original, pas de marque)
	fill_rect(buf, w, 13, 22, 18, 26, white)
	draw_pixel(buf, w, 14, 23, outline)
	draw_pixel(buf, w, 17, 23, outline)
	draw_pixel(buf, w, 15, 25, outline)
	draw_pixel(buf, w, 14, 24, rgba(255, 160, 180))
	draw_pixel(buf, w, 17, 24, rgba(255, 160, 180))

	# coeurs décoratifs
	for (x, y) in [(10, 21), (20, 21), (11, 26)]:
		draw_pixel(buf, w, x, y, white)

	out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/modmc/textures/item/cereal_box.png"
	write_png_rgba(out, w, h, bytes(buf))
	print("Ecrit:", out, out.stat().st_size, "octets")


if __name__ == "__main__":
	main()
