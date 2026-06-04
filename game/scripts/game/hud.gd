extends CanvasLayer

# ---------------------------------------------------------------------------
# HUD — wired to GameManager signals
# Score popup: floating "+N" label tweened upward (Pontuacao.java)
# ---------------------------------------------------------------------------
@onready var _score_label:   Label = $Score
@onready var _hearts:        HBoxContainer = $Hearts
@onready var _popup_label:   Label = $ScorePopup

const HEART_FULL:  Color = Color(1.0, 0.2, 0.3)
const HEART_EMPTY: Color = Color(0.3, 0.3, 0.3)
const MAX_LIVES:   int   = GameManager.MAX_LIVES
const POPUP_TICKS: int   = 15   # ciclosSubida from Pontuacao.java
const POPUP_STEP:  int   = 2    # passoY from Pontuacao.java

var _popup_ticks_left: int = 0

func _ready() -> void:
	GameManager.score_changed.connect(_on_score_changed)
	GameManager.lives_changed.connect(_on_lives_changed)
	_on_score_changed(0)
	_on_lives_changed(GameManager.MAX_LIVES)
	_popup_label.visible = false


func _on_score_changed(new_score: int) -> void:
	_score_label.text = str(new_score)


func _on_lives_changed(new_lives: int) -> void:
	var hearts: Array = _hearts.get_children()
	for i in hearts.size():
		(hearts[i] as ColorRect).color = HEART_FULL if i < new_lives else HEART_EMPTY


# Called by game.gd after a mosquito catch, passing box world position
func show_popup(points: int, world_pos: Vector2) -> void:
	_popup_label.text    = "+" + str(points)
	# Convert world position to canvas-layer local position (HUD is at layer 1)
	_popup_label.position = world_pos - Vector2(16, 8)
	_popup_label.visible  = true
	_popup_ticks_left     = POPUP_TICKS


# Called every physics tick by game.gd
func tick() -> void:
	if _popup_ticks_left > 0:
		_popup_label.position.y -= POPUP_STEP
		_popup_ticks_left       -= 1
		if _popup_ticks_left == 0:
			_popup_label.visible = false
