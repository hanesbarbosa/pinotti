extends "res://scripts/game/box_base.gd"

func _ready() -> void:
	initial_delay   = 20
	required_phase  = 1
	super._ready()

func _box_color() -> Color:
	return Color(1.0, 0.5, 0.7)   # pink
