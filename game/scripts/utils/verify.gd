extends SceneTree

func _initialize() -> void:
	print("=== Pinotti verification script ===")

	# GameManager is loaded as an autoload; access it via root
	var gm: Node = root.get_node("GameManager")
	if gm == null:
		push_error("GameManager autoload not found")
		quit(1)
		return

	_test_reset(gm)
	_test_damage_and_cap(gm)
	_test_scoring(gm)
	_test_phase_unlock(gm)

	print("=== All checks passed ===")
	quit(0)


func _test_reset(gm: Node) -> void:
	gm.reset()
	assert(gm.score == 0, "score starts at 0")
	assert(gm.lives == 3, "lives start at 3")
	assert(gm.phase == 1, "phase starts at 1")
	print("[OK] reset()")


func _test_damage_and_cap(gm: Node) -> void:
	gm.reset()

	gm.take_damage()
	assert(gm.lives == 2, "take_damage reduces lives; got %d" % gm.lives)

	gm.add_life()
	assert(gm.lives == 3, "add_life restores up to cap; got %d" % gm.lives)

	gm.add_life()
	assert(gm.lives == 3, "add_life is capped at MAX_LIVES; got %d" % gm.lives)

	print("[OK] damage and life cap")


func _test_scoring(gm: Node) -> void:
	gm.reset()

	# First catch, no combo → x1.0
	gm.add_score(100)
	assert(gm.score == 100, "score 100 at x1; got %d" % gm.score)

	# Second catch → still x1.0 (need 3 for x1.5)
	gm.add_score(100)
	assert(gm.score == 200, "score 200 at x1; got %d" % gm.score)

	# 3rd catch → x1.5 → 100 * 1.5 = 150
	gm.add_score(100)
	assert(gm.score == 350, "score 350 after 3rd catch (x1.5); got %d" % gm.score)

	print("[OK] scoring formula and combo multiplier")


func _test_phase_unlock(gm: Node) -> void:
	gm.reset()
	var unlocked: Array[int] = []
	gm.phase_unlocked.connect(func(p: int) -> void: unlocked.append(p))

	gm.score = 490
	gm.add_score(20)   # pushes past 500
	assert(2 in unlocked, "phase 2 unlocks at 500; got %s" % str(unlocked))

	gm.score = 1490
	gm.add_score(20)   # pushes past 1500
	assert(3 in unlocked, "phase 3 unlocks at 1500; got %s" % str(unlocked))

	print("[OK] phase unlock thresholds")
