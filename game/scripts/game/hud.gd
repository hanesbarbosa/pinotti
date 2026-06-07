extends CanvasLayer

# vida.png: 30×15 → 2 hframes × 1 vframe
#   frame 0 = full heart   (encherVidas  → setCell(i, 0, 1))
#   frame 1 = empty heart  (esvaziarVidas → setCell(i, 0, 2))
const FRAME_HEART_FULL:  int = 0
const FRAME_HEART_EMPTY: int = 1

# Pontuacao.java constants
const POPUP_TICKS: int = 15   # ciclosSubida
const POPUP_STEP:  int = 2    # passoY

@onready var _heart_nodes: Array = []   # Sprite2D list from Hearts children

# Pixel-font score display (algarismos.png, 12×12 tiles, 4 digits)
# Original PlacarPontos(DIREITA): x = 176-(4*12+5) = 123, y = 5
var _pixel_score:  Node2D = null

# Popup (Pontuacao.java): 3-digit score that rises after a mosquito catch
# Original: 3 digits, 12×12, positioned at the box collision point
var _pixel_popup:  Node2D = null
var _popup_ticks_left: int = 0

# In-game message banner (Letreiro.java)
var _letreiro: Node2D = null

# ---------------------------------------------------------------------------
func _ready() -> void:
	# Hearts — already in game.tscn as Sprite2D children of HBoxContainer
	for child in $Hearts.get_children():
		_heart_nodes.append(child)

	# PixelScore — replaces the Label node; added programmatically so no tscn edit needed.
	# Position matches PlacarPontos(DIREITA): top-right, 5px margins.
	_pixel_score = preload("res://scripts/ui/pixel_score.gd").new()
	_pixel_score.set("digit_count", 4)
	# CanvasLayer children live in logical canvas space (176×208).
	# x = 176 - (4*12 + 5) = 123;  y = 5  (from PlacarPontos.ativar DIREITA)
	_pixel_score.position = Vector2(123.0, 5.0)
	add_child(_pixel_score)

	# PixelPopup — 3 digits, hidden until a mosquito box is caught.
	# Pontuacao: super(imagem, 3, 0, cerebro) → 3 digit columns.
	_pixel_popup = preload("res://scripts/ui/pixel_score.gd").new()
	_pixel_popup.set("digit_count", 3)
	_pixel_popup.visible = false
	add_child(_pixel_popup)

	# Letreiro — message banner at y=70, created once here.
	_letreiro = preload("res://scripts/ui/letreiro.gd").new()
	add_child(_letreiro)

	# Connect GameManager signals
	GameManager.score_changed.connect(_on_score_changed)
	GameManager.lives_changed.connect(_on_lives_changed)

	# Initialise display
	_on_score_changed(0)
	_on_lives_changed(GameManager.MAX_LIVES)

	# Show "go!" on game start — mirrors PlacarPontos.ativar() calling letreiro
	_letreiro.call("ativar", "go!", 2)   # 2 = FINITO

	# Remove the old Label nodes from the scene (they are no longer needed)
	if has_node("Score"):
		$Score.queue_free()
	if has_node("ScorePopup"):
		$ScorePopup.queue_free()


# ---------------------------------------------------------------------------
func _on_score_changed(new_score: int) -> void:
	_pixel_score.call("set_value", new_score)


func _on_lives_changed(new_lives: int) -> void:
	# Original atribuirVidas() fills from RIGHT (cell getColumns()-1 first).
	# Result: the k rightmost cells are full; leftmost (n-k) are empty.
	# i >= (n - new_lives) ↔ rightmost new_lives cells are FULL.
	var n := _heart_nodes.size()
	for i in n:
		(_heart_nodes[i] as Sprite2D).frame = \
			FRAME_HEART_FULL if i >= (n - new_lives) else FRAME_HEART_EMPTY


# ---------------------------------------------------------------------------
# show_popup() — called by game.gd on mosquito catch.
# Mirrors Pontuacao.java: position at box centre, display score, rise for POPUP_TICKS.
func show_popup(points: int, world_pos: Vector2) -> void:
	_pixel_popup.call("set_value", points)
	# Centre the popup on the box (Pontuacao: x - getWidth()/2, y - getHeight()/2)
	_pixel_popup.position = world_pos - Vector2(18.0, 6.0)  # 3*12/2=18, 12/2=6
	_pixel_popup.visible   = true
	_popup_ticks_left      = POPUP_TICKS


# ---------------------------------------------------------------------------
# show_message() — expose Letreiro to game.gd for "game over!", "be carefull", etc.
func show_message(text: String, mode: int = 2) -> void:
	_letreiro.call("ativar", text, mode)


# ---------------------------------------------------------------------------
# tick() — called every physics tick from game.gd.
func tick() -> void:
	# Popup rises (Pontuacao.java subir())
	if _popup_ticks_left > 0:
		_pixel_popup.position.y -= POPUP_STEP
		_popup_ticks_left       -= 1
		if _popup_ticks_left == 0:
			_pixel_popup.visible = false

	# Letreiro auto-hide countdown (FINITO mode)
	_letreiro.call("tick")
