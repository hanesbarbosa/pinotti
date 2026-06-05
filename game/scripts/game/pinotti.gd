extends Area2D

# ---------------------------------------------------------------------------
# Frame sequences — preserved from Sapo.java
#   sapo.png: 351×30 → 9 frames of 39×30 (hframes=9, vframes=1)
# ---------------------------------------------------------------------------
const SEQ_WALK:  Array[int] = [0, 1, 2]   # sequenciaAndar
const SEQ_JUMP:  Array[int] = [3, 4]       # sequenciaPular
const SEQ_DIE:   Array[int] = [5, 6]       # sequenciaMorrer
const SEQ_ANGEL: Array[int] = [7, 8]       # sequenciaVoar (angel fly upward)

# ---------------------------------------------------------------------------
# Physics constants — preserved from Sapo.java
# ---------------------------------------------------------------------------
const STEP_X:       int = 5
const STEP_Y_ANGEL: int = 5
const GROUND_Y:     int = GameManager.GROUND_Y
const JUMP_STEPS:   Array[int] = [25, 10, 5, 2, 1]

# ---------------------------------------------------------------------------
# State
# ---------------------------------------------------------------------------
var _facing_right:  bool = true
var _jumping:       bool = false
var _ascending:     bool = false
var _descending:    bool = false
var _jump_idx:      int  = 0

var _dying:         bool = false
var _flying:        bool = false
var _death_counter: int  = 0

var _anim_seq:  Array[int] = SEQ_WALK
var _anim_idx:  int = 0

signal life_subtracted()

# ---------------------------------------------------------------------------
func spawn(spawn_x: float) -> void:
	position = Vector2(spawn_x, GROUND_Y)
	visible   = true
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
	_set_sequence(SEQ_WALK)
	$Sprite2D.flip_h = false


# ---------------------------------------------------------------------------
# Tick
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
		else:
			_next_frame()   # walk/idle cycle


func _tick_movement(left: bool, right: bool, jump: bool) -> void:
	if left:
		position.x  = maxf(GameManager.LIMIT_LEFT + 19.0, position.x - STEP_X)
		$Sprite2D.flip_h = false   # original faces left; mirror = facing right
		if not _jumping:
			_set_sequence(SEQ_WALK)
		_facing_right = false
	elif right:
		position.x  = minf(GameManager.LIMIT_RIGHT - 19.0, position.x + STEP_X)
		$Sprite2D.flip_h = true
		if not _jumping:
			_set_sequence(SEQ_WALK)
		_facing_right = true
	else:
		if not _jumping:
			_set_sequence(SEQ_WALK)

	if jump and not _jumping:
		_jumping   = true
		_ascending = true
		_jump_idx  = 0
		_set_sequence(SEQ_JUMP)


func _tick_jump() -> void:
	if _ascending:
		if _jump_idx < JUMP_STEPS.size():
			position.y -= JUMP_STEPS[_jump_idx]
			_jump_idx  += 1
		else:
			_ascending  = false
			_descending = true
	elif _descending:
		if _jump_idx > 0:
			_jump_idx  -= 1
			position.y += JUMP_STEPS[_jump_idx]
		else:
			_jumping    = false
			_descending = false
			position.y  = GROUND_Y
			_set_sequence(SEQ_WALK)


# ---------------------------------------------------------------------------
# Death sequence (Sapo.java morrer())
# ---------------------------------------------------------------------------
func cause_damage() -> void:
	if _dying:
		return
	_dying         = true
	_flying        = false
	_death_counter = GameManager.DEATH_CYCLES
	_set_sequence(SEQ_DIE)


func _tick_death() -> void:
	if not _flying:
		_next_frame()
		if _death_counter > 0:
			_death_counter -= 1
		else:
			_flying = true
			_set_sequence(SEQ_ANGEL)
	else:
		_next_frame()
		position.y -= STEP_Y_ANGEL
		if position.y < -30:
			life_subtracted.emit()
			_reset_state()
			position.y = GROUND_Y


# ---------------------------------------------------------------------------
# Animation helpers
# ---------------------------------------------------------------------------
func _set_sequence(seq: Array[int]) -> void:
	_anim_seq = seq
	_anim_idx = 0
	$Sprite2D.frame = seq[0]


func _next_frame() -> void:
	_anim_idx = (_anim_idx + 1) % _anim_seq.size()
	$Sprite2D.frame = _anim_seq[_anim_idx]


# ---------------------------------------------------------------------------
# Queries
# ---------------------------------------------------------------------------
func is_dying() -> bool:
	return _dying

func facing_right() -> bool:
	return _facing_right
