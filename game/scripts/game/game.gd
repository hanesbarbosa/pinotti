extends Node2D

# ---------------------------------------------------------------------------
# Game — equivalent of JogoMonoCanvas.java
# _physics_process runs at 12 FPS (set in project.godot).
# Each tick: read input → update all objects → update HUD.
# ---------------------------------------------------------------------------

# Node references — set up in game.tscn
@onready var pinotti:    Area2D        = $Pinotti
@onready var hud:        CanvasLayer   = $HUD

# Boxes
@onready var box_mosquito: Area2D = $Boxes/BoxMosquito
@onready var box_life:     Area2D = $Boxes/BoxLife
@onready var box_fire:     Area2D = $Boxes/BoxFire
@onready var box_piranha:  Area2D = $Boxes/BoxPiranha
@onready var box_cloud:    Area2D = $Boxes/BoxCloud
@onready var box_mine:     Area2D = $Boxes/BoxMine

# Hazards
@onready var hazard_fire:      Area2D = $Hazards/HazardFire
@onready var hazard_piranha:   Area2D = $Hazards/HazardPiranha
@onready var hazard_cloud:     Area2D = $Hazards/HazardCloud
@onready var hazard_lightning: Area2D = $Hazards/HazardLightning

var _all_boxes:   Array = []
var _all_hazards: Array = []
var _frogs:       Array = []
var _paused:      bool  = false

# ---------------------------------------------------------------------------
func _ready() -> void:
	GameManager.reset()

	_frogs = [pinotti]
	_all_boxes   = [box_mosquito, box_life, box_fire, box_piranha, box_cloud, box_mine]
	_all_hazards = [hazard_fire, hazard_piranha, hazard_cloud, hazard_lightning]

	# Wire box hit signals
	box_mosquito.box_hit.connect(_on_mosquito_hit)
	box_life.box_hit.connect(_on_life_hit)
	box_fire.box_hit.connect(_on_fire_hit)
	box_piranha.box_hit.connect(_on_piranha_hit)
	box_cloud.box_hit.connect(_on_cloud_hit)
	box_mine.box_hit.connect(_on_mine_hit)

	# Wire pinotti death → GameManager
	pinotti.life_subtracted.connect(GameManager.take_damage)

	# Wire GameManager events
	GameManager.game_over_triggered.connect(_on_game_over)
	GameManager.damage_taken.connect(_on_damage_taken)

	# Spawn Pinotti in the middle-right (MASTER position from Sapo.java)
	pinotti.spawn(GameManager.CANVAS_W * 0.5 + 20.0)

	# Activate all MONO-mode boxes immediately — mirrors Cerebro.ativarObjetos():
	#   caixaNuvem.ativar(); caixaPeixe.ativar(); caixaFogo.ativar();
	#   caixaMosquito.ativar(); caixaCoracao.ativar();
	# BoxMine is multiplayer-only — not activated in single-player.
	box_cloud.activate()
	box_piranha.activate()
	box_fire.activate()
	box_mosquito.activate()
	box_life.activate()


func _physics_process(_delta: float) -> void:
	if _paused or not GameManager.is_playing():
		return

	# 1. Read input
	var left:  bool = Input.is_action_pressed("move_left")
	var right: bool = Input.is_action_pressed("move_right")
	var jump:  bool = Input.is_action_pressed("jump")

	# 2. Tick player
	pinotti.tick(left, right, jump)

	# 3. Tick all boxes — each self-manages its own state machine (Caixa.atualizarEstado)
	for box in _all_boxes:
		box.tick(_frogs)

	# 4. Tick hazards
	hazard_fire.tick(_frogs)
	hazard_piranha.tick(_frogs)
	hazard_cloud.tick(_frogs)
	# lightning is ticked inside hazard_cloud.tick()

	# 5. Update HUD
	hud.tick()

	# 6. Pause toggle
	if Input.is_action_just_pressed("pause_game"):
		_toggle_pause()


# ---------------------------------------------------------------------------
# Box hit handlers
# ---------------------------------------------------------------------------
func _on_mosquito_hit(box: Area2D) -> void:
	# Score = box_y + 100  (Pontuacao.java:34)
	var pts: int = int(box.position.y) + 100
	GameManager.add_score(pts)
	hud.show_popup(pts, box.position)
	# Box self-reactivates after its break animation finishes (Caixa.quebrar)


func _on_life_hit(_box: Area2D) -> void:
	GameManager.add_life()
	# Box self-reactivates after its break animation finishes (Caixa.quebrar)


func _on_fire_hit(box: Area2D) -> void:
	hazard_fire.activate(box.position)
	# Box self-reactivates after its break animation finishes (Caixa.quebrar)


func _on_piranha_hit(box: Area2D) -> void:
	hazard_piranha.activate(box.position.x)
	# Box self-reactivates after its break animation finishes (Caixa.quebrar)


func _on_cloud_hit(box: Area2D) -> void:
	hazard_cloud.activate(box.position, pinotti)
	# Box self-reactivates after its break animation finishes (Caixa.quebrar)


func _on_mine_hit(_box: Area2D) -> void:
	# Original: Sapo.adicionarMina() — multiplayer-only mechanic.
	# In single-player, catching a mine box scores points like a mosquito.
	var pts: int = int(_box.position.y) + 100
	GameManager.add_score(pts)
	hud.show_popup(pts, _box.position)
	# Box self-reactivates after its break animation finishes (Caixa.quebrar)


# ---------------------------------------------------------------------------
# Pause
# ---------------------------------------------------------------------------
func _toggle_pause() -> void:
	_paused = not _paused
	get_tree().paused = _paused
	$PauseOverlay.visible = _paused


# ---------------------------------------------------------------------------
# Damage taken — mirror PlacarVidas.subtrairVida(): warn when lives just
# reached 0 (was 1 before the hit), matching the Java "numeroVidas==1" check.
# ---------------------------------------------------------------------------
func _on_damage_taken() -> void:
	if GameManager.lives == 0:
		hud.show_message("be carefull", 2)   # FINITO


# ---------------------------------------------------------------------------
# Game over → show banner then switch scene
# ---------------------------------------------------------------------------
func _on_game_over() -> void:
	hud.show_message("game over!", 3)   # INFINITO
	await get_tree().create_timer(1.5).timeout
	get_tree().change_scene_to_file("res://scenes/menus/game_over.tscn")
