extends "res://scripts/game/box_base.gd"

func _ready() -> void:
	initial_delay   = 5
	required_phase  = 2
	super._ready()

func _box_color() -> Color:
	return Color(1.0, 0.4, 0.0)   # orange-red
