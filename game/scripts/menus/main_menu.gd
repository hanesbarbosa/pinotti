extends Control
# Main menu — mirrors MenuCanvas.java (single-player path only).
#
# frasesMenu.png: 198×176, tiles 99×16, 2 per row.
# Each menu item pair: [OUT_tile_index, OVER_tile_index].
# Navigation: ui_up / ui_down  (GameCanvas UP_PRESSED / DOWN_PRESSED)
# Confirm:    ui_accept        (GameCanvas RIGHT_PRESSED)

const TILE_W: int = 99
const TILE_H: int = 16

# [OUT_tile, OVER_tile] — matches vetorMenuPrincipal from MenuCanvas.java
const MENU_ITEMS: Array = [
    [11, 12],   # PLAY_OUT,          PLAY_OVER
    [ 9, 10],   # INSTRUCTIONS_OUT,  INSTRUCTIONS_OVER
    [15, 16],   # SCORES_OUT,        SCORES_OVER
    [13, 14],   # QUIT_OUT,          QUIT_OVER
]

var _selected: int = 0   # starts on PLAY (indiceAtual=0 → PLAY_OVER in original)

@onready var _items: Array = [
    $Menu/Item0, $Menu/Item1, $Menu/Item2, $Menu/Item3
]

# ---------------------------------------------------------------------------
func _ready() -> void:
    _update_items()

# ---------------------------------------------------------------------------
func _input(event: InputEvent) -> void:
    if event.is_action_pressed("ui_up"):
        _selected = max(0, _selected - 1)
        _update_items()
        get_viewport().set_input_as_handled()

    elif event.is_action_pressed("ui_down"):
        _selected = min(MENU_ITEMS.size() - 1, _selected + 1)
        _update_items()
        get_viewport().set_input_as_handled()

    elif event.is_action_pressed("ui_accept") or event.is_action_pressed("move_right"):
        _confirm()
        get_viewport().set_input_as_handled()

# ---------------------------------------------------------------------------
func _update_items() -> void:
    for i in _items.size():
        var tile_idx: int = MENU_ITEMS[i][1] if i == _selected else MENU_ITEMS[i][0]
        (_items[i] as Sprite2D).region_rect = _tile_rect(tile_idx)

# ---------------------------------------------------------------------------
# Convert 1-based tile index → Rect2 region in frasesMenu.png (2 cols × 11 rows).
func _tile_rect(idx: int) -> Rect2:
    var col := (idx - 1) % 2
    var row := (idx - 1) / 2
    return Rect2(col * TILE_W, row * TILE_H, TILE_W, TILE_H)

# ---------------------------------------------------------------------------
func _confirm() -> void:
    match _selected:
        0: get_tree().change_scene_to_file("res://scenes/game/game.tscn")
        1: pass   # INSTRUCTIONS — TODO
        2: pass   # SCORES — TODO
        3: get_tree().quit()
