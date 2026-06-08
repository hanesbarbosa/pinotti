extends Node

# ---------------------------------------------------------------------------
# Constants — all tunable values live in one place
# ---------------------------------------------------------------------------
const DISPLAY_SCALE: int = 3     # 176×208 × 3 = 528×624 window
const CANVAS_W:      int = 176   # confirmed from cenario.png dimensions
const CANVAS_H:      int = 208
const GROUND_Y:      int = 142   # alturaPonte from Cenario.java
const LIMIT_LEFT:    int = 0
const LIMIT_RIGHT:   int = 176

const PHASE_THRESHOLDS: Array[int] = [0, 500, 1500, 3500]
const MAX_LIVES:     int = 3
const DEATH_CYCLES:  int = 6   # ciclosMorte from Sapo.java

# ---------------------------------------------------------------------------
# State
# ---------------------------------------------------------------------------
enum GameState { MENU, PLAYING, PAUSED, GAME_OVER }
enum GameMode  { SINGLE, MULTI_HOST, MULTI_GUEST }

var state: GameState = GameState.MENU
var mode:  GameMode  = GameMode.SINGLE

var score:     int = 0
var lives:     int = MAX_LIVES
var phase:     int = 1
var combo_hits: int = 0  # consecutive catches without damage

# ---------------------------------------------------------------------------
# Signals — HUD and scene react to these
# ---------------------------------------------------------------------------
signal score_changed(new_score: int)
signal lives_changed(new_lives: int)
signal phase_unlocked(new_phase: int)
signal game_over_triggered()
signal damage_taken()
signal life_added()

# ---------------------------------------------------------------------------
# Lifecycle
# ---------------------------------------------------------------------------
func _ready() -> void:
	# Size the window to CANVAS × DISPLAY_SCALE and center it on screen.
	# The viewport stays at 176×208; canvas_items stretch fills the window.
	var win: Window = get_window()
	var target := Vector2i(CANVAS_W * DISPLAY_SCALE, CANVAS_H * DISPLAY_SCALE)
	win.size = target
	var screen := DisplayServer.screen_get_size()
	win.position = (screen - target) / 2


# ---------------------------------------------------------------------------
# Public API
# ---------------------------------------------------------------------------
func reset(p_mode: GameMode = GameMode.SINGLE) -> void:
	mode       = p_mode
	state      = GameState.PLAYING
	score      = 0
	lives      = MAX_LIVES
	phase      = 1
	combo_hits = 0
	score_changed.emit(score)
	lives_changed.emit(lives)


func add_score(raw_points: int) -> void:
	combo_hits += 1
	var pts: int = int(raw_points * _combo_multiplier())
	score += pts
	score_changed.emit(score)
	_check_phase_unlock()


func take_damage() -> void:
	if state != GameState.PLAYING:
		return
	combo_hits = 0
	# Mirror PlacarVidas.subtrairVida(): if already at 0, this is the fatal hit.
	# If lives > 0, subtract one (game continues; caller shows warning at 0).
	if lives <= 0:
		state = GameState.GAME_OVER
		game_over_triggered.emit()
		return
	lives -= 1
	lives_changed.emit(lives)
	damage_taken.emit()


func add_life() -> void:
	if lives < MAX_LIVES:
		lives += 1
		lives_changed.emit(lives)
		life_added.emit()


func is_playing() -> bool:
	return state == GameState.PLAYING


# ---------------------------------------------------------------------------
# Internal
# ---------------------------------------------------------------------------
func _combo_multiplier() -> float:
	if combo_hits >= 10: return 3.0
	if combo_hits >= 6:  return 2.0
	if combo_hits >= 3:  return 1.5
	return 1.0


func _check_phase_unlock() -> void:
	for i in range(PHASE_THRESHOLDS.size() - 1, 0, -1):
		if score >= PHASE_THRESHOLDS[i] and phase < i + 1:
			phase = i + 1
			phase_unlocked.emit(phase)
			break
