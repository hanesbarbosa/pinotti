extends Control

func _ready() -> void:
	$LabelScore.text = "SCORE: %d" % GameManager.score
	$LabelBest.text  = "BEST: %d"  % _load_best()

	$Buttons/BtnRetry.pressed.connect(_on_retry)
	$Buttons/BtnMenu.pressed.connect(_on_menu)

	_save_best_if_new()


func _on_retry() -> void:
	get_tree().change_scene_to_file("res://scenes/game/game.tscn")


func _on_menu() -> void:
	get_tree().change_scene_to_file("res://scenes/menus/main_menu.tscn")


# ---------------------------------------------------------------------------
# Local best score — stored in SettingsManager's config file
# Equivalent of BancoRecordes.java (top-1 for now; top-5 in a later pass)
# ---------------------------------------------------------------------------
func _load_best() -> int:
	var cfg := ConfigFile.new()
	if cfg.load("user://scores.cfg") != OK:
		return 0
	return cfg.get_value("scores", "best", 0)


func _save_best_if_new() -> void:
	var best: int = _load_best()
	if GameManager.score > best:
		var cfg := ConfigFile.new()
		cfg.set_value("scores", "best", GameManager.score)
		cfg.save("user://scores.cfg")
		$LabelBest.text = "NEW BEST: %d" % GameManager.score
