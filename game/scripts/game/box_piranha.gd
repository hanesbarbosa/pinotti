extends "res://scripts/game/box_base.gd"

func _ready() -> void:
	initial_delay   = 10
	required_phase  = 3
	super._ready()

func _box_color() -> Color:
	return Color(0.2, 0.5, 1.0)   # blue
