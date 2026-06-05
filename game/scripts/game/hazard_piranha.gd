extends Area2D

# piranha.png: 72×35 → 3 hframes × 1 vframe
# sequenciaPular = {0,1,2,1}
const JUMP_STEPS: Array[int] = [50, 30, 10, 5, 3, 2, 1]
const SEQ_JUMP:   Array[int] = [0, 1, 2, 1]

var _active:     bool = false
var _ascending:  bool = false
var _descending: bool = false
var _jump_idx:   int  = 0
var _anim_idx:   int  = 0

signal piranha_done()

func activate(spawn_x: float) -> void:
	position    = Vector2(spawn_x, GameManager.CANVAS_H + 30)
	_ascending  = true
	_descending = false
	_jump_idx   = 0
	_anim_idx   = 0
	_active     = true
	visible     = true
	$Sprite2D.frame = SEQ_JUMP[0]


func tick(frogs: Array) -> void:
	if not _active:
		return

	_move()
	_anim_idx = (_anim_idx + 1) % SEQ_JUMP.size()
	$Sprite2D.frame = SEQ_JUMP[_anim_idx]

	for frog in frogs:
		if not (frog as Area2D).is_dying() and overlaps_area(frog):
			(frog as Area2D).cause_damage()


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
			_ascending = true
			visible    = false
			piranha_done.emit()
