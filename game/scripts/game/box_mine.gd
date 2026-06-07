extends "res://scripts/game/box_base.gd"
# CAIXA_MINA — mine powerup box.
# Original Caixa.java: framePrincipal=5, tempoInicial=7.
# Frame 5 = Row 1, Col 0 of caixa.png (5×2 grid of 26×25).
# On catch: adds a mine to the frog's inventory (Sapo.adicionarMina).
# Mine mechanic is multiplayer-only in original; in single-player we skip it.

func _ready() -> void:
	initial_delay   = 7
	frame_principal = 5
	required_phase  = 1
	super._ready()
