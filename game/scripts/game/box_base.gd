extends Area2D

# ---------------------------------------------------------------------------
# Shared box behaviour — mirrors Caixa.java
#   caixa.png: 130×50 → 5 hframes × 2 vframes = 10 frames
#   Row 0 frames: 0=mosquito  1=heart  2=fire  3=piranha  4=cloud
#   Row 1 frames: 5=mine  6=break1  7=break2  8=break3  9=break4
# ---------------------------------------------------------------------------
const STEP_Y:    int = 4
const ABYSS_Y:   int = GameManager.CANVAS_H
const SEQ_BREAK: Array[int] = [6, 7, 8, 9]  # sequenciaQuebrar (break frames)

enum BoxState { WAITING, FALLING, BREAKING }

var _state:    BoxState = BoxState.WAITING
var _timer:    int = 0
var _break_idx: int = 0

@export var initial_delay:   int = 5
@export var break_duration:  int = SEQ_BREAK.size()
@export var frame_principal: int = 0   # which row-0 frame represents this box type
@export var required_phase:  int = 1

signal box_hit(box: Area2D)

# ---------------------------------------------------------------------------
func _ready() -> void:
	visible = false
	_timer  = initial_delay


func activate() -> void:
	visible = true
	_state  = BoxState.WAITING
	_timer  = initial_delay
	$Sprite2D.frame = frame_principal
	_reposition()


func tick(frogs: Array) -> void:
	if not visible:
		return
	match _state:
		BoxState.WAITING:  _tick_wait()
		BoxState.FALLING:  _tick_fall(frogs)
		BoxState.BREAKING: _tick_break()


# ---------------------------------------------------------------------------
func _tick_wait() -> void:
	if _timer > 0:
		_timer -= 1
	else:
		_state = BoxState.FALLING
		_reposition()


func _tick_fall(frogs: Array) -> void:
	position.y += STEP_Y

	if position.y > ABYSS_Y:
		_start_break()
		return

	for frog in frogs:
		if not (frog as Area2D).is_dying() and overlaps_area(frog):
			box_hit.emit(self)
			_start_break()
			return


func _tick_break() -> void:
	if _break_idx < SEQ_BREAK.size():
		$Sprite2D.frame = SEQ_BREAK[_break_idx]
		_break_idx += 1
	else:
		visible = false
		_state   = BoxState.WAITING
		_timer   = initial_delay
		$Sprite2D.frame = frame_principal


func _start_break() -> void:
	# Original: colidir() sets sequenciaQuebrar then atualizarEstado() calls quebrar()
	# in the SAME tick, which calls nextFrame() → advances from blank(tile 0) to frame 6.
	# Net result: frame 6 appears immediately on the break tick, no pre-flash.
	_state     = BoxState.BREAKING
	_break_idx = 0
	_tick_break()   # run first step immediately to match original same-tick advance


# ---------------------------------------------------------------------------
func _reposition() -> void:
	var w: float = $CollisionShape2D.shape.size.x
	var rng := RandomNumberGenerator.new()
	rng.randomize()
	var area: float = rng.randf() * (GameManager.CANVAS_W - w)
	position = Vector2(w * 0.5 + area, -13.0)   # cenario.getY() - box_height
