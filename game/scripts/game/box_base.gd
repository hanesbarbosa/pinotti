extends Area2D

# ---------------------------------------------------------------------------
# Shared box behaviour — mirrors Caixa.java
# Fall speed 4 px/tick. Random X each cycle. Wait → Fall → Break loop.
# ---------------------------------------------------------------------------
const STEP_Y:    int = 4
const ABYSS_Y:   int = GameManager.CANVAS_H

enum BoxState { WAITING, FALLING, BREAKING }

var _state:        BoxState = BoxState.WAITING
var _timer:        int = 0
var _break_frames: int = 0     # ticks to show break animation

@export var initial_delay: int = 5   # ticks before first fall (override per type)
@export var break_duration: int = 5  # ticks to display break anim

# Subclasses set this to control phase visibility
@export var required_phase: int = 1

signal box_hit(box: Area2D)   # game.gd listens to trigger effect

# ---------------------------------------------------------------------------
func _ready() -> void:
	visible = false
	_timer  = initial_delay


func activate() -> void:
	visible = true
	_state  = BoxState.WAITING
	_timer  = initial_delay
	_reposition()


func tick(frogs: Array) -> void:
	if not visible:
		return

	match _state:
		BoxState.WAITING:
			_tick_wait()
		BoxState.FALLING:
			_tick_fall(frogs)
		BoxState.BREAKING:
			_tick_break()


# ---------------------------------------------------------------------------
# State ticks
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
		if frog.is_dying():
			continue
		if overlaps_area(frog):
			box_hit.emit(self)
			_start_break()
			return


func _tick_break() -> void:
	if _break_frames > 0:
		_break_frames -= 1
	else:
		visible = false
		_state  = BoxState.WAITING
		_timer  = initial_delay


func _start_break() -> void:
	_state        = BoxState.BREAKING
	_break_frames = break_duration
	$Visual.color = Color(1, 1, 1, 0.5)   # flash white


# ---------------------------------------------------------------------------
func _reposition() -> void:
	var w: float = $CollisionShape2D.shape.size.x
	var rng := RandomNumberGenerator.new()
	rng.randomize()
	var area: float = rng.randf() * (GameManager.CANVAS_W - w)
	position = Vector2(w * 0.5 + area, -($CollisionShape2D.shape.size.y))
	$Visual.color = _box_color()


# Subclasses override to return their tint
func _box_color() -> Color:
	return Color(1, 1, 0)
