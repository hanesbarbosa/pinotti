extends Area2D

# ---------------------------------------------------------------------------
# Peixe.java — piranha that jumps up from below screen
# Gravity curve: [50, 30, 10, 5, 3, 2, 1]  (total ascent ≈ 101 px)
# Collision is checked every tick throughout the full arc.
# ---------------------------------------------------------------------------
const JUMP_STEPS: Array[int] = [50, 30, 10, 5, 3, 2, 1]

var _active:    bool = false
var _ascending: bool = false
var _descending: bool = false
var _jump_idx:  int  = 0

signal piranha_done()

func activate(spawn_x: float) -> void:
	position   = Vector2(spawn_x, GameManager.CANVAS_H + 30)
	_ascending = true
	_descending = false
	_jump_idx  = 0
	_active    = true
	visible    = true


func tick(frogs: Array) -> void:
	if not _active:
		return

	_move()

	for frog in frogs:
		if not frog.is_dying() and overlaps_area(frog):
			frog.cause_damage()


func _move() -> void:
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
			_active    = false
			_ascending = true   # reset for next activation
			visible    = false
			piranha_done.emit()
