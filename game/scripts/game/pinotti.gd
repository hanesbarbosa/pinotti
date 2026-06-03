extends Area2D

# ---------------------------------------------------------------------------
# Physics constants — preserved from Sapo.java
# ---------------------------------------------------------------------------
const STEP_X:       int = 5
const STEP_Y_ANGEL: int = 5    # upward speed during angel-fly death sequence
const GROUND_Y:     int = GameManager.GROUND_Y
const JUMP_STEPS:   Array[int] = [25, 10, 5, 2, 1]  # passosYPulo from Sapo.java

# ---------------------------------------------------------------------------
# State flags
# ---------------------------------------------------------------------------
var _facing_right: bool = true
var _jumping:      bool = false
var _ascending:    bool = false
var _descending:   bool = false
var _jump_idx:     int  = 0

var _dying:   bool = false   # playing death frames
var _flying:  bool = false   # angel phase: moving off-screen upward
var _death_counter: int = 0

# ---------------------------------------------------------------------------
# Signals
# ---------------------------------------------------------------------------
signal life_subtracted()   # emitted after angel exits screen

# ---------------------------------------------------------------------------
# Spawn
# ---------------------------------------------------------------------------
func spawn(spawn_x: float) -> void:
	position = Vector2(spawn_x, GROUND_Y)
	visible  = true
	_reset_state()


func _reset_state() -> void:
	_facing_right  = true
	_jumping       = false
	_ascending     = false
	_descending    = false
	_jump_idx      = 0
	_dying         = false
	_flying        = false
	_death_counter = 0
	$Visual.color  = Color(0.18, 0.80, 0.44)  # alive: green


# ---------------------------------------------------------------------------
# Per-tick update — called by game.gd at 12 FPS
# ---------------------------------------------------------------------------
func tick(left: bool, right: bool, jump: bool) -> void:
	if not visible:
		return

	if _dying:
		_tick_death()
	else:
		_tick_movement(left, right, jump)
		if _jumping:
			_tick_jump()


# ---------------------------------------------------------------------------
# Input → movement
# ---------------------------------------------------------------------------
func _tick_movement(left: bool, right: bool, jump: bool) -> void:
	if left:
		position.x = maxf(GameManager.LIMIT_LEFT + get_half_w(), position.x - STEP_X)
		_facing_right = false
	elif right:
		position.x = minf(GameManager.LIMIT_RIGHT - get_half_w(), position.x + STEP_X)
		_facing_right = true

	if jump and not _jumping:
		_jumping   = true
		_ascending = true
		_jump_idx  = 0


func _tick_jump() -> void:
	if _ascending:
		if _jump_idx < JUMP_STEPS.size():
			position.y -= JUMP_STEPS[_jump_idx]
			_jump_idx  += 1
		else:
			_ascending = false
			_descending = true
	elif _descending:
		if _jump_idx > 0:
			_jump_idx  -= 1
			position.y += JUMP_STEPS[_jump_idx]
		else:
			_jumping    = false
			_descending = false
			position.y  = GROUND_Y


# ---------------------------------------------------------------------------
# Death sequence (Sapo.java morrer())
#   1. Play death animation for DEATH_CYCLES ticks  → _dying=true, _flying=false
#   2. Fly upward off-screen                         → _dying=true, _flying=true
#   3. Subtract life, respawn                        → back to normal
# ---------------------------------------------------------------------------
func cause_damage() -> void:
	if _dying:
		return
	_dying         = true
	_flying        = false
	_death_counter = GameManager.DEATH_CYCLES
	$Visual.color  = Color(1, 0.2, 0.2)   # red while dying


func _tick_death() -> void:
	if not _flying:
		if _death_counter > 0:
			_death_counter -= 1
		else:
			_flying = true
	else:
		position.y -= STEP_Y_ANGEL
		if position.y < -64:
			# Off-screen: subtract life then respawn
			life_subtracted.emit()
			_reset_state()
			position.y = GROUND_Y


# ---------------------------------------------------------------------------
# Queries
# ---------------------------------------------------------------------------
func is_dying() -> bool:
	return _dying

func facing_right() -> bool:
	return _facing_right

func get_half_w() -> float:
	return $CollisionShape2D.shape.size.x * 0.5
