extends Control

# ---------------------------------------------------------------------------
# Button theme — dark semi-transparent pill with white border and text.
# Font size 8 in logical space = 24 px rendered at 3x display scale.
# ---------------------------------------------------------------------------
const BTN_BG_NORMAL   := Color(0.05, 0.12, 0.25, 1.00)   # solid dark blue
const BTN_BG_HOVER    := Color(0.12, 0.28, 0.55, 1.00)
const BTN_BG_PRESSED  := Color(0.02, 0.06, 0.14, 1.00)
const BTN_BORDER      := Color(0.80, 0.95, 1.00, 1.00)   # bright cyan-white
const BTN_FONT_COLOR  := Color(1.00, 1.00, 1.00, 1.00)
const BTN_FONT_SIZE   := 10  # logical px (30 px on screen at 3x)


func _ready() -> void:
	_style_buttons()
	$Buttons/BtnPlay.pressed.connect(_on_play)
	$Buttons/BtnHowToPlay.pressed.connect(_on_how_to_play)
	$Buttons/BtnLeaderboard.pressed.connect(_on_leaderboard)
	$Buttons/BtnSettings.pressed.connect(_on_settings)


func _style_buttons() -> void:
	var normal  := _make_style(BTN_BG_NORMAL)
	var hover   := _make_style(BTN_BG_HOVER)
	var pressed := _make_style(BTN_BG_PRESSED)

	for btn in $Buttons.get_children():
		btn.add_theme_stylebox_override("normal",   normal)
		btn.add_theme_stylebox_override("hover",    hover)
		btn.add_theme_stylebox_override("pressed",  pressed)
		btn.add_theme_stylebox_override("focus",    normal)
		btn.add_theme_color_override("font_color",         BTN_FONT_COLOR)
		btn.add_theme_color_override("font_hover_color",   BTN_FONT_COLOR)
		btn.add_theme_color_override("font_pressed_color", BTN_FONT_COLOR)
		btn.add_theme_font_size_override("font_size", BTN_FONT_SIZE)


func _make_style(bg: Color) -> StyleBoxFlat:
	var s := StyleBoxFlat.new()
	s.bg_color = bg
	s.border_width_left   = 1
	s.border_width_top    = 1
	s.border_width_right  = 1
	s.border_width_bottom = 1
	s.border_color = BTN_BORDER
	s.content_margin_left   = 4
	s.content_margin_top    = 2
	s.content_margin_right  = 4
	s.content_margin_bottom = 2
	return s


func _on_play() -> void:
	get_tree().change_scene_to_file("res://scenes/game/game.tscn")

func _on_how_to_play() -> void:
	pass  # TODO

func _on_leaderboard() -> void:
	pass  # TODO

func _on_settings() -> void:
	pass  # TODO
