extends Node2D
# In-game message banner — mirrors Letreiro.java exactly.
#
# FINITO (2):   auto-hides after tempoAparicao = 20 ticks.
# INFINITO (3): stays visible until desativar() is called.
#
# Text is centred in the canvas width at logical y = 70
# (cenario.getY() + 70 from the original).

const FINITO:         int = 2
const INFINITO:       int = 3
const MAX_CHARS:      int = 25             # letreiro had 25 columns
const TEMPO_APARICAO: int = 20             # ticks before FINITO hides
const CANVAS_W:       int = GameManager.CANVAS_W
const TILE_W:         int = 7              # from pixel_label

var _label: Node2D = null
var _exposicao: int   = FINITO
var _conta_tempo: int = 0

# ---------------------------------------------------------------------------
func _ready() -> void:
	_label = preload("res://scripts/ui/pixel_label.gd").new()
	add_child(_label)
	visible = false

# ---------------------------------------------------------------------------
# ativar() — matches Letreiro.java ativar(String, int)
func ativar(texto: String, exposicao: int) -> void:
	_exposicao = exposicao

	var t := texto.to_upper()
	if t.length() > MAX_CHARS:
		t = t.substr(0, MAX_CHARS)

	(_label as Node2D).call("set_text", t)

	# Centering logic from Letreiro.java posicionar()
	var text_w := t.length() * TILE_W
	var pos_x: float
	if t.length() % 2 == 0:   # PAR: shift right by half a tile
		pos_x = float(CANVAS_W - text_w) * 0.5 + float(TILE_W) * 0.5
	else:                      # IMPAR: plain centre
		pos_x = float(CANVAS_W - text_w) * 0.5

	position = Vector2(pos_x, 70.0)
	_conta_tempo = TEMPO_APARICAO
	visible = true

# ---------------------------------------------------------------------------
func desativar() -> void:
	visible = false

# ---------------------------------------------------------------------------
# tick() — call once per game step from game.gd (or hud.gd tick()).
func tick() -> void:
	if not visible:
		return
	if _exposicao == FINITO:
		if _conta_tempo > 0:
			_conta_tempo -= 1
		else:
			desativar()
