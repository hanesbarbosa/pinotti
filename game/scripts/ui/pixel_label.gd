extends Node2D
# Renders a string using alfabeto.png — matches Letreiro.java's indiceImagem() exactly.
#
# alfabeto.png: 70×48, tiles 7×12, 10 per row, 4 rows.
# Tile index 0 = blank (J2ME convention). Characters start at index 1.
#
# Row layout (10 tiles per row):
#   Row 0 (idx 1–10):  '0'–'9'
#   Row 1 (idx 11–20): 'A'–'J'
#   Row 2 (idx 21–30): 'K'–'T'
#   Row 3 (idx 31–40): 'U','V','X','W','Y','Z','.','?','!', ' '
#                         ↑ note: X(33) before W(34), matching original

const TEXTURE:       Texture2D = preload("res://assets/sprites/alfabeto.png")
const TILE_W:        int       = 7
const TILE_H:        int       = 12
const TILES_PER_ROW: int       = 10

var _text: String = ""

# ---------------------------------------------------------------------------
func set_text(t: String) -> void:
	_text = t.to_upper()
	queue_redraw()

func text_width() -> int:
	return _text.length() * TILE_W

# ---------------------------------------------------------------------------
func _draw() -> void:
	for i in _text.length():
		var idx := _char_to_tile(_text[i])
		if idx <= 0:
			continue   # blank tile — skip drawing
		var tile_col := (idx - 1) % TILES_PER_ROW
		var tile_row := (idx - 1) / TILES_PER_ROW
		var src := Rect2(tile_col * TILE_W, tile_row * TILE_H, TILE_W, TILE_H)
		var dst := Rect2(i * TILE_W,        0,                  TILE_W, TILE_H)
		draw_texture_rect_region(TEXTURE, dst, src)

# ---------------------------------------------------------------------------
# Character → tile index mapping, faithful to Letreiro.java indiceImagem().
# Unrecognised chars fall back to '?' (index 38).
static func _char_to_tile(ch: String) -> int:
	match ch:
		'0': return 1;  '1': return 2;  '2': return 3;  '3': return 4
		'4': return 5;  '5': return 6;  '6': return 7;  '7': return 8
		'8': return 9;  '9': return 10
		'A': return 11; 'B': return 12; 'C': return 13; 'D': return 14
		'E': return 15; 'F': return 16; 'G': return 17; 'H': return 18
		'I': return 19; 'J': return 20; 'K': return 21; 'L': return 22
		'M': return 23; 'N': return 24; 'O': return 25; 'P': return 26
		'Q': return 27; 'R': return 28; 'S': return 29; 'T': return 30
		'U': return 31; 'V': return 32
		'X': return 33  # X precedes W in the sprite sheet (original quirk)
		'W': return 34
		'Y': return 35; 'Z': return 36
		'.': return 37; '?': return 38; '!': return 39; ' ': return 40
	return 38  # default to '?' for unknown chars
