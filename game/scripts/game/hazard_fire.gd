extends Area2D

# ---------------------------------------------------------------------------
# Fogo.java — stationary fire hazard
# Duration: ciclosFogo = 10 ticks (5-frame sequence × 2)
# Damage guard: only damages a frog that is NOT already dying.
# ---------------------------------------------------------------------------
const DURATION: int = 10

var _active:  bool = false
var _counter: int  = 0

signal fire_done()

func activate(spawn_pos: Vector2) -> void:
	position = spawn_pos
	_counter = DURATION
	_active  = true
	visible  = true


func tick(frogs: Array) -> void:
	if not _active:
		return

	if _counter > 0:
		_counter -= 1
	else:
		_active = false
		visible = false
		fire_done.emit()
		return

	for frog in frogs:
		if not frog.is_dying() and overlaps_area(frog):
			frog.cause_damage()
