extends Area2D

# raio.png: 93×82 → 3 hframes × 1 vframe
# sequenciaAnimacao = {0,1,2}
const SEQ_BOLT: Array[int] = [0, 1, 2]

var _active:   bool = false
var _anim_idx: int  = 0

func activate() -> void:
	_active   = true
	_anim_idx = 0
	visible   = true
	$Sprite2D.frame = SEQ_BOLT[0]


func deactivate() -> void:
	_active = false
	visible = false


func tick(cloud_pos: Vector2, frogs: Array) -> void:
	if not _active:
		return
	position = cloud_pos
	_anim_idx = (_anim_idx + 1) % SEQ_BOLT.size()
	$Sprite2D.frame = SEQ_BOLT[_anim_idx]
	for frog in frogs:
		if not (frog as Area2D).is_dying() and overlaps_area(frog):
			(frog as Area2D).cause_damage()
