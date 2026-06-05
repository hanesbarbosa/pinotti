extends CanvasLayer

# vida.png: 30×15 → 2 hframes × 1 vframe
#   frame 0 = full heart  (encherVidas → setCell(i, 0, 1) — 1-indexed, so frame 0)
#   frame 1 = empty heart (esvaziarVidas → setCell(i, 0, 2) — frame 1)
const FRAME_HEART_FULL:  int = 0
const FRAME_HEART_EMPTY: int = 1

const POPUP_TICKS: int = 15   # ciclosSubida from Pontuacao.java
const POPUP_STEP:  int = 2    # passoY from Pontuacao.java

@onready var _score_label:  Label = $Score
@onready var _popup_label:  Label = $ScorePopup
@onready var _heart_nodes:  Array = []   # populated in _ready from Hearts children

var _popup_ticks_left: int = 0

func _ready() -> void:
	for child in $Hearts.get_children():
		_heart_nodes.append(child)

	GameManager.score_changed.connect(_on_score_changed)
	GameManager.lives_changed.connect(_on_lives_changed)
	_on_score_changed(0)
	_on_lives_changed(GameManager.MAX_LIVES)
	_popup_label.visible = false


func _on_score_changed(new_score: int) -> void:
	_score_label.text = str(new_score)


func _on_lives_changed(new_lives: int) -> void:
	for i in _heart_nodes.size():
		(_heart_nodes[i] as Sprite2D).frame = \
			FRAME_HEART_FULL if i < new_lives else FRAME_HEART_EMPTY


func show_popup(points: int, world_pos: Vector2) -> void:
	_popup_label.text     = "+" + str(points)
	_popup_label.position = world_pos - Vector2(16, 8)
	_popup_label.visible  = true
	_popup_ticks_left     = POPUP_TICKS


func tick() -> void:
	if _popup_ticks_left > 0:
		_popup_label.position.y -= POPUP_STEP
		_popup_ticks_left       -= 1
		if _popup_ticks_left == 0:
			_popup_label.visible = false
