extends Node2D
# Renders digits using algarismos.png — matches PlacarPontos.java / Pontuacao.java.
#
# algarismos.png: 120×12, tiles 12×12, single row of 10 digits.
# Tile n corresponds to digit n (0→col 0, 9→col 9).
# Java tile-index convention: setCell(col, 0, digit+1), so tile 1='0', tile 10='9'.
# Here we address the image directly: src_x = digit * TILE_W.

const TEXTURE: Texture2D = preload("res://assets/sprites/algarismos.png")
const TILE_W:  int       = 12
const TILE_H:  int       = 12

# Number of digit slots to always display (zero-padded to the left).
# PlacarPontos uses 4 digits; Pontuacao uses 3.
@export var digit_count: int = 4

var _value: int = 0

# ---------------------------------------------------------------------------
func set_value(v: int) -> void:
	_value = v
	queue_redraw()

func total_width() -> int:
	return digit_count * TILE_W

# ---------------------------------------------------------------------------
func _draw() -> void:
	var s := str(_value)
	# Right-align: pad with '0' on the left if shorter than digit_count
	while s.length() < digit_count:
		s = "0" + s
	# Clamp if longer (should not happen in normal gameplay)
	if s.length() > digit_count:
		s = s.right(digit_count)

	for i in s.length():
		var d   := int(s[i])
		var src := Rect2(d * TILE_W, 0, TILE_W, TILE_H)
		var dst := Rect2(i * TILE_W, 0, TILE_W, TILE_H)
		draw_texture_rect_region(TEXTURE, dst, src)
