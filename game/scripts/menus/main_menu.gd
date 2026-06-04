extends Control

func _ready() -> void:
	$Buttons/BtnPlay.pressed.connect(_on_play)
	$Buttons/BtnHowToPlay.pressed.connect(_on_how_to_play)
	$Buttons/BtnLeaderboard.pressed.connect(_on_leaderboard)
	$Buttons/BtnSettings.pressed.connect(_on_settings)


func _on_play() -> void:
	get_tree().change_scene_to_file("res://scenes/game/game.tscn")


func _on_how_to_play() -> void:
	pass  # TODO: how_to_play scene


func _on_leaderboard() -> void:
	pass  # TODO: leaderboard scene


func _on_settings() -> void:
	pass  # TODO: settings scene
