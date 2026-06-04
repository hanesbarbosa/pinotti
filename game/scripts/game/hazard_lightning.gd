extends Area2D

# ---------------------------------------------------------------------------
# Raio.java — lightning bolt that mirrors cloud position while cloud flies.
# It is a continuous live hitbox, not a timed event.
# ---------------------------------------------------------------------------
var _active: bool = false

func activate() -> void:
	_active = true
	visible = true


func deactivate() -> void:
	_active = false
	visible = false


func tick(cloud_pos: Vector2, frogs: Array) -> void:
	if not _active:
		return
	position = cloud_pos
	for frog in frogs:
		if not frog.is_dying() and overlaps_area(frog):
			frog.cause_damage()
