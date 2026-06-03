extends "res://scripts/game/box_base.gd"

func _ready() -> void:
	initial_delay   = 25
	required_phase  = 4
	super._ready()

func _box_color() -> Color:
	return Color(0.7, 0.7, 0.8)   # grey
