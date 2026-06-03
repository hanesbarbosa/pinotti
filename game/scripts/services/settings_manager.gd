extends Node

const SETTINGS_PATH := "user://settings.cfg"

var music_volume:   float = 0.7
var sfx_volume:     float = 1.0
var colour_mode:    int   = 0   # 0=Normal 1=Deuteranopia 2=Protanopia 3=Monochrome
var background_day: bool  = true
var language:       String = "en"

func _ready() -> void:
	load_settings()


func save_settings() -> void:
	var cfg := ConfigFile.new()
	cfg.set_value("audio",   "music_volume",   music_volume)
	cfg.set_value("audio",   "sfx_volume",     sfx_volume)
	cfg.set_value("display", "colour_mode",    colour_mode)
	cfg.set_value("display", "background_day", background_day)
	cfg.set_value("locale",  "language",       language)
	cfg.save(SETTINGS_PATH)


func load_settings() -> void:
	var cfg := ConfigFile.new()
	if cfg.load(SETTINGS_PATH) != OK:
		return
	music_volume   = cfg.get_value("audio",   "music_volume",   music_volume)
	sfx_volume     = cfg.get_value("audio",   "sfx_volume",     sfx_volume)
	colour_mode    = cfg.get_value("display", "colour_mode",    colour_mode)
	background_day = cfg.get_value("display", "background_day", background_day)
	language       = cfg.get_value("locale",  "language",       language)
