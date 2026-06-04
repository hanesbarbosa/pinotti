extends Area2D

# ---------------------------------------------------------------------------
# Nuvem.java — two-phase hazard
#   Phase 1 (rising):  spawns at box position, rises to ALTITUDE
#   Phase 2 (flying):  snapshots player X, flies horizontally at STEP_X px/tick
#                      Raio (lightning) is active during this phase
# ---------------------------------------------------------------------------
const STEP_X:    int = 6
const STEP_Y:    int = 4
const ALTITUDE:  int = 75   # cenario.getX() + 75 from Nuvem.java

enum CloudState { IDLE, RISING, FLYING }

var _state:        CloudState = CloudState.IDLE
var _fly_right:    bool       = false
var _target_frog:  Area2D     = null

@onready var lightning: Area2D = $"../HazardLightning"

signal cloud_done()

func activate(spawn_pos: Vector2, nearest_frog: Area2D) -> void:
	position      = spawn_pos
	_target_frog  = nearest_frog
	_state        = CloudState.RISING
	visible       = true


func tick(frogs: Array) -> void:
	if _state == CloudState.IDLE:
		return

	match _state:
		CloudState.RISING:
			_tick_rise()
		CloudState.FLYING:
			_tick_fly(frogs)


func _tick_rise() -> void:
	if position.y > ALTITUDE:
		position.y -= STEP_Y
	else:
		# Snapshot player direction at transition
		if _target_frog != null:
			_fly_right = _target_frog.position.x > position.x
		else:
			_fly_right = true
		_state = CloudState.FLYING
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
