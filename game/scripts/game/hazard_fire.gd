extends Area2D

# fogo.png: 120×36 → 5 hframes × 1 vframe
# sequenciaAnimacao = {0,1,2,3,4}  ciclosFogo = 10 ticks
const DURATION: int = 10
const FRAMES:   int = 5

var _active:  bool = false
var _counter: int  = 0
var _frame:   int  = 0

signal fire_done()

func activate(spawn_pos: Vector2) -> void:
	position  = spawn_pos
	_counter  = DURATION
	_frame    = 0
	_active   = true
	visible   = true
	$Sprite2D.frame = 0


func tick(frogs: Array) -> void:
	if not _active:
		return

	_frame = (_frame + 1) % FRAMES
	$Sprite2D.frame = _frame

	if _counter > 0:
		_counter -= 1
	else:
		_active = false
		visible = false
		fire_done.emit()
		return

	for frog in frogs:
		if not (frog as Area2D).is_dying() and overlaps_area(frog):
			(frog as Area2D).cause_damage()


func atribuirEstado() -> void: pass
func atualizarEstado() -> void: pass
func retornarEstado() -> void: pass
