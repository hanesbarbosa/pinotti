extends Area2D

# nuvem.png: 114×27 → 3 hframes × 1 vframe
# sequenciaVoar = {0,1,2}
const STEP_X:   int = 6
const STEP_Y:   int = 4
const ALTITUDE: int = 75   # cenario.getX() + 75 from Nuvem.java
const SEQ_FLY:  Array[int] = [0, 1, 2]

enum CloudState { IDLE, RISING, FLYING }

var _state:       CloudState = CloudState.IDLE
var _fly_right:   bool       = false
var _target_frog: Area2D     = null
var _anim_idx:    int        = 0

@onready var lightning: Area2D = $"../HazardLightning"

signal cloud_done()

func activate(spawn_pos: Vector2, nearest_frog: Area2D) -> void:
	position     = spawn_pos
	_target_frog = nearest_frog
	_state       = CloudState.RISING
	_anim_idx    = 0
	visible      = true
	$Sprite2D.frame = SEQ_FLY[0]


func tick(frogs: Array) -> void:
	if _state == CloudState.IDLE:
		return

	_anim_idx = (_anim_idx + 1) % SEQ_FLY.size()
	$Sprite2D.frame = SEQ_FLY[_anim_idx]

	match _state:
		CloudState.RISING: _tick_rise()
		CloudState.FLYING: _tick_fly(frogs)


func _tick_rise() -> void:
	if position.y > ALTITUDE:
		position.y -= STEP_Y
	else:
		_fly_right = (_target_frog != null and _target_frog.position.x > position.x)
		_state     = CloudState.FLYING
		if lightning:
			lightning.activate()


func _tick_fly(frogs: Array) -> void:
	if _fly_right:
		position.x += STEP_X
		if position.x > GameManager.CANVAS_W + 20:
			_finish()
	else:
		position.x -= STEP_X
		if position.x < -20:
			_finish()

	if lightning:
		lightning.tick(position, frogs)


func _finish() -> void:
	_state  = CloudState.IDLE
	visible = false
	if lightning:
		lightning.deactivate()
	cloud_done.emit()
