extends "res://scripts/game/box_base.gd"

func _ready() -> void:
	initial_delay   = 2
	required_phase  = 1
	super._ready()

func _box_color() -> Color:
	return Color(0.2, 0.9, 0.2)   # green
