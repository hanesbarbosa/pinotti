# SPEC: Pinotti — Revamped
## Game Design & Technical Specification

> Status: Draft v1.1 — 2026-06-04 (revised after codebase audit of original Java source)
> Basis: [CONTEXT.md](CONTEXT.md)
> Platform: Godot 4 → Web (primary), iOS, Android, Desktop

---

## Table of Contents

1. [Product Statement](#1-product-statement)
2. [Technology Stack](#2-technology-stack)
3. [Art Direction](#3-art-direction)
4. [Audio Design](#4-audio-design)
5. [Core Game Design](#5-core-game-design)
6. [UI & Navigation](#6-ui--navigation)
7. [Technical Architecture](#7-technical-architecture)
8. [Backend & Services](#8-backend--services)
9. [Accessibility](#9-accessibility)
10. [Localisation](#10-localisation)
11. [Out of Scope](#11-out-of-scope)

---

## 1. Product Statement

**Pinotti** is a single-screen casual arcade game for 1–2 players. A charming pixel-art frog
catches falling boxes to score points while dodging hazards. In multiplayer, two frogs compete
on the same field, sabotaging each other with landmines.

**Design pillars:**
- **Instantly playable** — first input within 10 seconds of opening the game; no mandatory
  tutorial, no account required.
- **One more round** — sessions are 1–3 minutes; the game never feels finished.
- **Honest challenge** — difficulty escalates visibly and predictably; failure always feels like
  the player's fault, never the game's.
- **Pixel-art soul** — preserves the hand-crafted, lo-fi aesthetic of the original; no 3D,
  no shaders that betray the retro style.

**Target audience:** Casual players of any age. First-session skill floor is zero; depth comes
from risk-reward decisions, not reflex demand.

**Distribution:** Web (itch.io, primary); App Store and Google Play (secondary). Desktop
builds available as bonus exports.

---

## 2. Technology Stack

| Layer | Choice | Rationale |
|---|---|---|
| Engine | Godot 4.3+ | 2D pixel-art pipeline, single codebase → Web/iOS/Android/Desktop, built-in multiplayer API, MIT licence |
| Language | GDScript | First-class Godot citizen; Python-like syntax; no compilation step |
| Pixel art tool | Aseprite | Industry standard; exports indexed-colour PNG sprite sheets directly |
| Audio | Godot `AudioStreamPlayer` + WAV/OGG | Engine-native; no middleware cost for this game scale |
| Multiplayer transport | Godot `WebSocketMultiplayerPeer` | Works in browser and native; same API both platforms |
| Relay server | Node.js (< 100 lines, WebSocket) | No game logic on server; just pairs rooms and forwards packets |
| Backend | Supabase | Postgres + REST + Realtime; generous free tier; open source |
| Analytics | PostHog (self-hosted or cloud) | Open source; session replay optional; no vendor lock-in |
| CI / export | GitHub Actions + Godot headless export | Automated Web + Android + iOS + Desktop builds on tag |

---

## 3. Art Direction

**Style:** Pixel art, portrait orientation preserved, 4× integer scale rendering (e.g. 90×160 px
logical canvas → 360×640 display). Every pixel is hand-placed. No sub-pixel rendering.
No gradients. Palette constrained to ≤ 32 colours per scene.

**Resolution strategy:**
- Logical canvas: `90 × 160` px (original proportions, scaled up for legibility)
- Viewport scale mode: `canvas_items`, integer scale factor determined at runtime
- On wide screens (desktop, landscape tablet): centred canvas with neutral side panels
  showing the score history or next-box preview

**Palette:**
- A custom palette of 32 colours, defined as a Godot resource file (`palette.tres`)
- Accessible variant: alternate palette swappable at runtime (see §9)

**Sprite sheets:**
- One `.aseprite` source file per object; exported as indexed-colour PNG
- Animation frames are horizontal strips (identical to original thesis approach)
- Godot `SpriteFrames` resource holds named animations (`idle`, `walk`, `jump`, `hurt`, `die`)

**Characters & objects:**

| Object | Frames | Notes |
|---|---|---|
| Pinotti (idle) | 2 | Subtle eye blink |
| Pinotti (walk L/R) | 3 | Mirrored via `flip_h` |
| Pinotti (jump) | 2 | Ascent / apex |
| Pinotti (hurt) | 2 | Death frames play for 6 cycles (`ciclosMorte`), then angel-fly sequence |
| Pinotti (die / angel) | 2 | Frog "flies" upward off screen after death; HP subtracted only after exiting (`Sapo.java:202`) |
| Box (falling) | 1 | Static during fall |
| Box (break) | 4 | Shared animation for all box types; tinted per type |
| Fire | 4 | Looping flame |
| Piranha | 4 | Jump arc; flip_h toward player |
| Cloud | 3 + 2 | Move cycle + lightning strike |
| Mine (arming) | 3 | Blink speed increases |
| Mine (explosion) | 5 | Radial burst |
| Point pickup | 3 | Sparkling |
| Life pickup | 3 | Glowing heart |
| Score popup | — | Text node with tween (not a sprite) |

**Background:**
- Single static scene, no parallax
- Two variants: **Day** (default) and **Night** (unlocked at 10 consecutive rounds or
  selectable in settings). Same scene, different palette swap.
- Background is a Godot `CanvasLayer` at z-index 0; all game objects render above it.

**HUD:**
- Icon-only (no labels): mosquito icon = score, heart icon = lives, clock icon = time
- Score popup: floating `+N` text spawned at box collision position, tweened upward,
  fades out over 0.6 s

**Juice (game feel):**

| Event | Effect |
|---|---|
| Box catch | 3-frame hit-stop (game pauses briefly); burst of 4–6 particles; score popup |
| Hazard spawn | Screen edge flash in hazard colour (1 frame) |
| Player hurt | Screen shake (0.15 s, 3 px amplitude); Pinotti flashes white 3× |
| Player die | Camera zoom-out tween (0.3 s); death sprite; 0.5 s before respawn or game over |
| Mine arm | Controller/device vibration pulse |
| Mine explode | Screen shake (0.25 s, 5 px amplitude); 8-way particle burst |
| New phase unlocked | Brief full-screen tint + phase label banner (slides in/out in 0.5 s) *(new addition)* |
| Game over | Slow-motion final frame (time_scale → 0.2 for 0.5 s), then results screen |

---

## 4. Audio Design

**Music:**
- 2-track chiptune soundtrack (loop seamlessly)
  - `theme_menu.ogg` — upbeat, 90 BPM
  - `theme_ingame.ogg` — slightly tenser; tempo increases at phase transitions (achieved
    by swapping to a faster variant of the same melody when a new phase unlocks)
- Volume: independent slider in settings, default 70%

**SFX:**

| Event | File | Notes |
|---|---|---|
| Jump | `sfx_jump.wav` | Short, springy |
| Box catch (points) | `sfx_catch_points.wav` | Bright chime |
| Box catch (life) | `sfx_catch_life.wav` | Warmer chime |
| Box catch (hazard) | `sfx_catch_hazard.wav` | Lower thud |
| Fire crackle | `sfx_fire_loop.wav` | Looping; stops when fire disappears |
| Piranha jump | `sfx_piranha.wav` | Splash |
| Cloud move | `sfx_cloud_move.wav` | Low rumble loop while cloud is flying |
| Lightning strike (Raio) | `sfx_thunder.wav` | Crack; played when Raio becomes active |
| Player hurt | `sfx_hurt.wav` | Classic "ouch" beep |
| Player die | `sfx_die.wav` | Descending tone |
| Mine drop | `sfx_mine_drop.wav` | Mechanical click |
| Mine explode | `sfx_explode.wav` | Retro boom |
| Game over | `sfx_gameover.wav` | Jingle |
| New high score | `sfx_hiscore.wav` | Fanfare |
| Menu navigate | `sfx_menu_nav.wav` | Soft blip |
| Menu confirm | `sfx_menu_confirm.wav` | Bright blip |

SFX authored with **sfxr** or **rFXGen** (chiptune generators; free, browser-based).
Volume: independent slider, default 100%.

---

## 5. Core Game Design

### 5.1 Characters & Objects

#### Pinotti (Player Character)

- Moves **horizontally** within screen bounds (no wall clipping)
- **Jumps** with simulated gravity using integer arithmetic (preserved from original
  `Sapo.java:18`):
  - Ascent: y decrements by `[25, 10, 5, 2, 1]` px per tick — a fast pop-up that
    decelerates sharply, not a smooth arc. Total ascent = 43 px logical.
  - Descent: mirrors the same array in reverse (`[1, 2, 5, 10, 25]`)
  - Adjustable via `game_config.tres`
- **Coyote time:** 4-frame window after walking off a ledge where jump is still accepted
  *(new addition — did not exist in the original)*
- **Input buffering:** Jump input queued for 5 frames; triggers immediately on landing
  *(new addition — did not exist in the original)*
- **Collision shape:** Body-tight `CollisionShape2D` matching the visible frog silhouette.
  The original used pixel-perfect collision (`collidesWith(obj, true)` in J2ME); Godot's
  equivalent is a tightly fitted convex polygon. No artificial hitbox reduction.

#### Box Types

All boxes share a common fall behaviour. On collision with Pinotti, the box plays its
break animation, then triggers its specific effect. Boxes do not break on hitting the ground —
they become invisible and reset their countdown timer.

**Spawn timing:** All box types are active simultaneously from game start, each with a
different initial tick delay before its first fall. The progressive introduction of box types
is a designed improvement over the original (where all types were active from tick 0 with
only varying delay values). See §5.5 for the phase system.

| Box | Visual tint | Effect on collision | Base tick delay |
|---|---|---|---|
| Mosquito (points) | Green | +score (height-based; see §5.6) | 2 ticks ≈ 0.2 s |
| Life | Pink | +1 HP (capped at 3) | 20 ticks ≈ 1.7 s (rare) |
| Fire | Orange-red | Spawns `Fire` hazard at box X | 5 ticks ≈ 0.4 s |
| Piranha | Blue | Spawns `Piranha` hazard at box X | 10 ticks ≈ 0.8 s |
| Cloud | Grey | Spawns `Cloud` hazard (see below) | 25 ticks ≈ 2.1 s |
| Mine (multiplayer only) | Yellow | Grants player 1 mine charge | 7 ticks ≈ 0.6 s |

*Tick delays are at 12 FPS. Delays reset each time a box completes a fall cycle.*

#### Hazard Objects

**Fire**
- Spawns at the box's X position; remains stationary
- Looping 5-frame flame animation (`Fogo.java:12`)
- Damage guard: collision is checked every tick, but `causarDano()` sets `morrendo = true`
  on the frog, preventing repeated damage during the death animation. Effectively: one
  damage hit per death cycle, not per tick.
- Duration: `ciclosFogo = 10` ticks (5-frame sequence × 2); then disappears and
  reactivates its parent box

**Piranha**
- Spawns below the visible area at the box's X position
- Uses its own steeper gravity curve (`Peixe.java:14`): `[50, 30, 10, 5, 3, 2, 1]` —
  total ascent ≈ 101 px, much higher than Pinotti's jump
- Collision is checked **every tick throughout the full arc** (not just at apex — the
  thesis description was inaccurate). The 4-frame animation plays continuously.
- 1 damage on any tick where it overlaps the frog; continues arc regardless of hit
- Reaches bottom, deactivates, reactivates parent box

**Cloud** (two-object system: `Nuvem` + `Raio`)
- Phase 1: Spawns at the **box's** X/Y position, then **rises vertically** to a fixed
  altitude (75 px from scene top — `Nuvem.java:31`)
- Phase 2: Once at altitude, takes a **snapshot** of the player's current X and flies
  horizontally toward it at `passoX = 6` px/tick. Direction is fixed at snapshot time —
  it does not continuously track the player.
- The `Raio` (lightning bolt) is a **separate sprite** that mirrors the cloud's X/Y every
  tick and checks collision continuously while the cloud is flying (`Raio.java:28`). It is
  not a timed event — it is always a live hitbox during the cloud's flight phase.
- Exits when it crosses the screen's left or right edge; reactivates parent box

**Mine (multiplayer)**
- Deployed 30 px laterally from the frog (in the direction the frog is facing), always
  at ground level (`Mina.java:28`)
- Arms over `sequenciaArmar = {0,0,0,0,1,1,1,1}` ticks; then enters blinking state
- Collision is active only while blinking; persists until triggered
- **Original damage model (`Mina.java:93-95`):** explosion calls `causarDano()` (1 HP)
  **and** `zerarPontos()` (score wiped to zero). Any frog including the deployer is affected.
- **Revamp design decision:** retain the 1 HP damage; replace score wipe with a 25%
  score penalty (score × 0.75, floored). Full wipe is too punishing at high scores and
  discourages deploying mines in the endgame.
- Object pool: 6 mines pre-created and shared between both players (`Cerebro.java:136`)
- Max 5 mine charges stored per player (HUD display: 5 dots); deploying costs 1 charge

### 5.2 Controls

#### Keyboard / Desktop

| Action | Primary | Alt |
|---|---|---|
| Move left | `←` | `A` |
| Move right | `→` | `D` |
| Jump | `Space` | `↑` / `W` |
| Deploy mine | `↓` / `S` | `X` |
| Pause | `Esc` | `P` |

#### Touch / Mobile

- Persistent on-screen buttons: `◄` left, `►` right, `▲` jump, `▼` mine
- Buttons render in bottom 20% of screen; semi-transparent (40% alpha)
- Touch area is 20% larger than visual button to compensate for imprecision
- Swipe gestures as alternative: swipe up = jump, swipe down = mine

#### Gamepad

- D-pad or left stick: move
- South button (A/Cross): jump
- Down D-pad: mine
- Start: pause
- Full `InputMap` remapping available in settings

All bindings are fully remappable via the settings screen. Saved to `user://settings.cfg`.

### 5.3 Single-Player Mode

**Objective:** Catch as many mosquito boxes as possible before losing all HP.

**Session:** Open-ended (no timer). Difficulty scales with score (see §5.5).

**HP (Lives):** Player starts with 3 HP. Maximum 3 HP — the hard cap matches the original
(`PlacarVidas.java:52`: cap enforced by the number of HUD slots). Life boxes can restore
lost HP but cannot exceed 3. HP displayed as heart icons in the HUD.
No extra lives from score milestones.

**Game over triggers:** HP reaches 0.

**Post-game:**
1. Death animation plays
2. "Game Over" screen: shows final score, personal best, and percentile rank
   (fetched from backend; "Top X%" label)
3. Options: **Play Again**, **Main Menu**
4. If score is a new personal best: brief fanfare + prompt to enter name (if no account linked)

**Leaderboard:**
- Top 10 global scores displayed on a separate screen (fetched from Supabase)
- Weekly board resets Monday 00:00 UTC
- All-time board is permanent
- Anonymous player name stored locally; optionally linked to account

### 5.4 Multiplayer Mode

**Format:** 2 players, online real-time, host-authority model (see §7.3).

**Objective:** Outscore the opponent. Last player standing wins immediately regardless
of score.

**HP:** Both players start with 3 HP (same cap as single-player). Mine hits deal 1 HP
damage + 25% score penalty to the player who steps on it, including the deployer.

**Box types:** Mosquito (points), Life, and Mine boxes are active. Hazard boxes
(Fire/Piranha/Cloud) are not — faithful to the original (`Cerebro.java:154-158`). Life boxes
**are** present in multiplayer, also faithful to the original (`Cerebro.java:155,252`).

**Win conditions (in priority order):**
1. Opponent's HP reaches 0 → other player wins immediately
2. Timer expires with both alive → higher score wins
3. Timer expires with equal score → sudden death (30-second extension, no new boxes,
   only mines rain from the sky until one player is hit)

**Timer:** 90 seconds default (configurable in lobby: 60/90/120). The original used 50 s
(`Relogio.java:17`); 90 s is a deliberate improvement for online play with higher latency.

**Mine charges:**
- Catching a mine box grants +1 mine charge (shown as a small counter in HUD)
- Max 5 charges stored
- Deploying costs 1 charge
- Start with 0 charges

**Lobby flow:**
1. Host clicks "Create Room" → receives a 6-character room code (e.g. `FROG42`)
2. Host shares code out-of-band (chat, messaging, verbal)
3. Guest enters code → joins room
4. Host sees guest's name; clicks "Start Game"
5. Both devices load the game scene simultaneously (countdown: 3-2-1-GO)

**Quick Match (future, v1.1):** Random matchmaking via Supabase Realtime presence.
Not in v1.0.

**Reconnection:** If a player disconnects, a 15-second reconnection window appears.
If they don't return, the remaining player wins and the match is recorded.

### 5.5 Progression & Difficulty

> **Original behaviour:** The original code activates all box types simultaneously at game
> start, each with a different initial tick delay (`Caixa.java:36-63`). There is no score gate,
> no concurrent box limit, and no ratio control — all boxes cycle independently and
> continuously. The "phase" system below is a **designed improvement** that adds explicit
> pacing and onboarding structure absent from the original.

**Phase system:** Phases are triggered by score thresholds. Each phase:
- Enables a new box type that was previously suppressed
- Increases the base fall speed of all active boxes by 10%
- Shortens the reset delay of all active boxes by 10%
- Plays a brief phase transition banner

| Phase | Score threshold | Newly enabled box |
|---|---|---|
| 1 | 0 | Mosquito, Life |
| 2 | 500 | Fire |
| 3 | 1 500 | Piranha |
| 4 | 3 500 | Cloud |
| 5+ | +2 000 per phase | No new types; speed + frequency only |

**Concurrent boxes:** One box falling per enabled type. When a box breaks or exits the
bottom, its individual reset timer starts — boxes are independent, not pooled into a
single queue. This preserves the original object-per-type model.

**Box ratio within a phase:** The tick delays from the original inform the relative
frequency of each type. Mosquito has the shortest delay (most frequent), Cloud the
longest (rarest). These delays are tunable in `res://data/game_config.tres`.

### 5.6 Scoring System

**Height-based scoring — linear formula (preserved from original):**

The original formula (`Pontuacao.java:34`): `points = box_y + 100`

At 90×160 px logical canvas:
- Box caught near top (Y ≈ 0): **100 pts** (minimum)
- Box caught near ground (Y ≈ 135): **235 pts** (maximum)

This is a continuous linear function, not a zone table. The "danger zone" bonus is
implicit — catching a box just before it hits the ground yields maximum points because
the player had to wait through incoming hazards to do so.

**Combo multiplier** *(new addition — did not exist in the original)*:
- Consecutive catches without taking damage build a combo counter
- ×1 (default), ×1.5 (3-combo), ×2 (6-combo), ×3 (10-combo)
- Combo breaks on any damage; displayed as a small "×N" label near the score
- Applied after the linear formula and rounded to the nearest integer

**Score display:** Always an integer. Updated every tick.

**Multiplayer scoring:** Same linear formula. No combo multiplier (PvP asymmetry makes
it harder to balance; may be revisited in v1.1). Mine penalty: score × 0.75 (floored).

---

## 6. UI & Navigation

### 6.1 Screen Map

```
Main Menu
├── Play
│   ├── Single-Player  → Game Scene → Game Over → (loop)
│   └── Multiplayer
│       ├── Create Room → Lobby (waiting) → Game Scene → Results
│       └── Join Room   → Lobby (waiting) → Game Scene → Results
├── Leaderboard
│   ├── Weekly (Single-Player)
│   └── All-Time (Single-Player)
├── How to Play        (interactive, 3-panel swipe)
└── Settings
    ├── Music volume
    ├── SFX volume
    ├── Controls (remap)
    ├── Colour mode (Normal / Deuteranopia / Protanopia / Monochrome)
    ├── Background (Day / Night)
    └── Language (PT-BR / EN)
```

### 6.2 Main Menu

- Pinotti is animated (idle loop) in the centre-left of the screen
- A box falls in the background on a loop (purely decorative)
- Menu items are a vertical list of text buttons, pixel font
- No splash screen; game boots directly to main menu in < 2 s on web

### 6.3 In-Game HUD

```
┌─────────────────────────────┐
│ [♥♥♥]          [Score: 480] │  ← single-player
│                             │
│   (game field)              │
│                             │
└─────────────────────────────┘

┌─────────────────────────────┐
│ [♥♥♥] P1: 480  P2: 320 [♥♥]│  ← multiplayer
│              [01:23]        │
│   (game field)              │
│ [Mine: ●●○○○]               │
└─────────────────────────────┘
```

- HP shown as heart icons (filled / empty)
- Score is right-aligned; updates every frame
- Timer in multiplayer: MM:SS, centred, turns red at ≤ 10 s
- Mine charges: filled/empty dots (max 5), bottom-left

### 6.4 Pause Screen (Single-Player)

- Overlay (game still visible, dimmed)
- Options: **Resume**, **Restart**, **Main Menu**

### 6.5 Pause Screen (Multiplayer)

- Either player can request pause (sends pause request to host)
- Host pauses the authoritative loop; both screens show "Paused by [name]"
- Options for requester: **Resume**, **Forfeit** (counts as loss)
- Opponent sees: **Waiting for opponent…** (no forfeit option; they cannot force resume)
- Auto-resume after 60 s of unresolved pause (to prevent stalling)

### 6.6 How to Play

Three swipeable panels with animated demonstrations (Godot `AnimationPlayer`, not video):

1. **The basics** — Pinotti catching a mosquito box; score increments; life box appears
2. **Watch out** — Fire/Piranha/Cloud boxes; HP bar depleting; game over
3. **Multiplayer** — Two frogs; mine being deployed; score comparison

Tap/click anywhere to advance; accessible without reading (visual-only is sufficient).

### 6.7 Leaderboard Screen

- Two tabs: **This Week** / **All Time**
- Shows rank, player name, score
- Current player's row is highlighted (even if outside top 10, shown at bottom)
- Scores are fetched on screen open; "Loading…" spinner while awaiting

### 6.8 Results Screen (Multiplayer)

- Winner announcement: large text + confetti particles
- Both players' scores side by side
- Rematch button (host can initiate; guest accepts)
- Main Menu button

---

## 7. Technical Architecture

### 7.1 Godot Project Structure

```
res://
├── scenes/
│   ├── game/
│   │   ├── game.tscn          # Main game scene (single + multiplayer)
│   │   ├── pinotti.tscn       # Player character node
│   │   ├── box_base.tscn      # Base box (inherited by all box types)
│   │   ├── box_mosquito.tscn
│   │   ├── box_life.tscn
│   │   ├── box_fire.tscn
│   │   ├── box_piranha.tscn
│   │   ├── box_cloud.tscn
│   │   ├── box_mine.tscn
│   │   ├── hazard_fire.tscn
│   │   ├── hazard_piranha.tscn
│   │   ├── hazard_cloud.tscn
│   │   ├── hazard_mine.tscn
│   │   └── hud.tscn
│   ├── menus/
│   │   ├── main_menu.tscn
│   │   ├── lobby.tscn
│   │   ├── game_over.tscn
│   │   ├── results.tscn
│   │   ├── leaderboard.tscn
│   │   ├── how_to_play.tscn
│   │   └── settings.tscn
│   └── shared/
│       └── transition.tscn    # Screen wipe/fade between scenes
├── scripts/
│   ├── game/
│   │   ├── game_manager.gd    # Godot Autoload; owns game state, phase, score
│   │   ├── pinotti.gd
│   │   ├── box_base.gd
│   │   ├── hazard_base.gd
│   │   └── hud.gd
│   ├── network/
│   │   ├── network_manager.gd # Autoload; owns WebSocket peer, room logic
│   │   └── relay_protocol.gd  # Message type constants + (de)serialisation
│   ├── services/
│   │   ├── leaderboard.gd     # Supabase REST calls
│   │   └── settings_manager.gd# Reads/writes user://settings.cfg
│   └── utils/
│       └── math_utils.gd      # Integer gravity curve, etc.
├── assets/
│   ├── sprites/               # PNG sprite sheets (exported from Aseprite)
│   ├── audio/                 # OGG music, WAV SFX
│   └── fonts/                 # Pixel font (.ttf or .fnt)
└── data/
    └── game_config.tres       # Phase thresholds, fall speeds, box ratios (Resource)
```

**Autoloads (singletons):**
- `GameManager` — game state machine, score, phase, HP
- `NetworkManager` — WebSocket peer, room code, peer IDs
- `SettingsManager` — persistent settings, colour palette, keybinds

### 7.2 Game Loop

Fixed-timestep loop at **12 FPS game logic** (matching original), rendered at display
refresh rate (60/120 Hz). Godot's `_physics_process(delta)` is called at a fixed rate;
rendering is decoupled via `_process(delta)` + interpolation.

```
_physics_process():
  1. read_input()
  2. apply_game_logic()        # move player, move boxes, check collisions
  3. [if multiplayer host]:
       serialize_state()
       send_to_peer()
  4. update_hud()

[if multiplayer guest]:
  on_packet_received():
    deserialize_state()
    apply_state_to_objects()
```

**Hit-stop:** Implemented by setting `Engine.time_scale = 0` for 3 frames on a box catch,
then restoring. Does not affect audio.

### 7.3 Multiplayer Network Model

**Topology:** Host-authority peer-to-peer via a lightweight WebSocket relay server.
No game logic runs on the relay; it only pairs rooms and forwards binary packets.

```
Player 1 (Host) ──── WebSocket ──── Relay Server ──── WebSocket ──── Player 2 (Guest)
   [runs logic]      [forwards]                        [sends input]
```

**Room lifecycle on relay:**
1. Host connects, sends `CREATE_ROOM` → relay generates a 6-char code, replies with code
2. Guest connects, sends `JOIN_ROOM {code}` → relay pairs them, notifies both
3. All subsequent packets: relay reads `{target_peer_id, payload}` and forwards
4. On disconnect: relay notifies remaining peer; peer shows reconnection screen
5. Room destroyed after both disconnect or after 5 minutes of inactivity

**Message types (`relay_protocol.gd`):**

```gdscript
enum MsgType {
  INPUT      = 0,  # guest → host: { key_flags: int }
  STATE      = 1,  # host → guest: { player1: {...}, player2: {...}, boxes: [...] }
  PAUSE_REQ  = 2,  # either → other: {}
  PAUSE_ACK  = 3,  # host → guest: {}
  FORFEIT    = 4,  # either → other: {}
  MATCH_END  = 5,  # host → guest: { winner: 1|2, scores: [...] }
}
```

**State packet (host → guest), sent every tick:**

```gdscript
{
  "t":  int,        # tick number (monotonic)
  "p1": { "x": int, "y": int, "hp": int, "score": int, "anim": int },
  "p2": { "x": int, "y": int, "hp": int, "score": int, "anim": int },
  "bx": [           # active boxes (max 5)
    { "id": int, "type": int, "x": int, "y": int, "active": bool },
    ...
  ],
  "hz": [           # active hazards (max 5)
    { "id": int, "type": int, "x": int, "y": int, "frame": int },
    ...
  ],
  "mn": [           # active mines
    { "id": int, "x": int, "y": int, "armed": bool },
  ],
  "timer": int,     # remaining ticks (multiplayer only)
  "phase": int
}
```

State is serialised as JSON for v1.0 (simplicity). Move to MessagePack (via GDExtension)
if packet size becomes a concern (target < 512 bytes per tick).

**Randomness:** All RNG (`RandomNumberGenerator`) lives in host only. Box X positions
are included in the STATE packet, so guest never generates them independently —
eliminating the original thesis's synchronisation problem.

**Latency tolerance:**
- Guest renders the most recently received state (no interpolation in v1.0)
- Input from guest is tagged with tick number; host applies it if within a 3-tick window
- If no state received for 5 ticks: guest displays "Connection unstable…" toast
- If no state received for 30 ticks: reconnection screen

### 7.4 Scene State Machine (GameManager)

```
LOADING → MENU → LOBBY → COUNTDOWN → PLAYING → PAUSED → GAME_OVER → RESULTS
                                         ↑____________↓ (restart skips MENU)
```

Phase transitions within `PLAYING` are internal to `GameManager`; the scene does not
change. Phase banner is a `CanvasLayer` overlay.

---

## 8. Backend & Services

### 8.1 Supabase Schema

```sql
-- Players (anonymous or named)
CREATE TABLE players (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  device_id   TEXT UNIQUE NOT NULL,  -- hash of browser fingerprint or device ID
  name        TEXT NOT NULL DEFAULT 'Frog',
  created_at  TIMESTAMPTZ DEFAULT now()
);

-- Single-player scores
CREATE TABLE scores (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  player_id   UUID REFERENCES players(id) ON DELETE CASCADE,
  score       INT NOT NULL,
  phase       INT NOT NULL,
  duration_s  INT NOT NULL,
  recorded_at TIMESTAMPTZ DEFAULT now()
);

-- Indexes for leaderboard queries
CREATE INDEX scores_weekly ON scores (score DESC)
  WHERE recorded_at > date_trunc('week', now());

CREATE INDEX scores_alltime ON scores (score DESC);

-- Multiplayer match results
CREATE TABLE matches (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  player1_id  UUID REFERENCES players(id),
  player2_id  UUID REFERENCES players(id),
  winner_id   UUID REFERENCES players(id),
  score1      INT NOT NULL,
  score2      INT NOT NULL,
  duration_s  INT NOT NULL,
  played_at   TIMESTAMPTZ DEFAULT now()
);
```

### 8.2 API Calls (from Godot)

All calls via Godot `HTTPRequest` node to Supabase REST API.
Anonymous key (public) used for reads; service key never touches the client.

| Call | Method | Endpoint | When |
|---|---|---|---|
| Register player | `POST` | `/rest/v1/players` | First launch |
| Submit score | `POST` | `/rest/v1/scores` | Single-player game over |
| Get weekly top 10 | `GET` | `/rest/v1/scores?order=score.desc&limit=10&recorded_at=gte.{monday}` | Leaderboard open |
| Get all-time top 10 | `GET` | `/rest/v1/scores?order=score.desc&limit=10` | Leaderboard open |
| Get player rank | `GET` | `/rest/v1/scores?select=count&score=gt.{player_score}` | Game over screen |
| Submit match | `POST` | `/rest/v1/matches` | Multiplayer results |

### 8.3 Relay Server

Minimal Node.js process. Deployment: **Railway** or **Fly.io** free tier (< 10 MB RAM).

```
Endpoints:
  WS  /relay    WebSocket connection point

Protocol:
  Client → Server:  { type: "create"|"join", code?: string, peer_id: string }
  Server → Client:  { type: "room_created"|"peer_joined"|"peer_left"|"forward",
                       code?: string, payload?: any }
```

The relay is stateless between rooms and holds no game state. A room expires when
both peers disconnect.

### 8.4 Analytics Events (PostHog)

| Event | Properties |
|---|---|
| `game_started` | `mode: sp|mp`, `platform: web|ios|android` |
| `game_over` | `score`, `phase`, `hp_remaining`, `duration_s` |
| `phase_unlocked` | `phase`, `score_at_unlock` |
| `multiplayer_room_created` | — |
| `multiplayer_room_joined` | — |
| `match_completed` | `winner`, `score_diff`, `duration_s` |
| `settings_changed` | `setting_name`, `value` |

No PII is collected. `player_id` is the anonymous UUID from Supabase.

---

## 9. Accessibility

| Feature | Implementation |
|---|---|
| Colour palettes | 4 palettes: Normal, Deuteranopia, Protanopia, Monochrome. Swapped by replacing `palette.tres` at runtime via shader uniform. Each box type uses shape + icon in addition to colour, so information is never colour-only. |
| Control remapping | Full `InputMap` remapping in Settings; saved to `user://settings.cfg` |
| Touch target size | All on-screen buttons ≥ 44×44 px physical (iOS HIG minimum) |
| Font | Pixel font at 2× scale minimum; no font smaller than 8 logical px |
| Reduced motion | If OS `prefers-reduced-motion` is set (detected via JavaScript bridge on Web), disable screen shake and hit-stop; keep particle effects |
| Audio captions | Critical events (hurt, game over, new phase) also trigger a 0.5 s HUD flash — meaning audio is not required to understand game state |
| Pause anywhere | Pause available at any point; no time-limited UI interactions |
| Language | UI and How-to-Play in PT-BR and EN; no text in gameplay itself |

---

## 10. Localisation

**v1.0 languages:** Portuguese (Brazil) — PT-BR, English — EN.

All UI strings live in `res://data/locale/pt_BR.translation` and `en.translation`
(Godot CSV import). No strings are hardcoded in scenes or scripts.

Locale is detected from OS and can be overridden in Settings. Stored in `user://settings.cfg`.

Gameplay itself has no text (icon-based HUD); only menus and screens require localisation.

---

## 11. Out of Scope (v1.0)

The following are explicitly deferred to keep v1.0 shippable:

| Feature | Reason deferred |
|---|---|
| Quick Match / random matchmaking | Requires Supabase Realtime presence queue; adds server complexity |
| Account system (sign-in) | Anonymous ID + local name is sufficient; reduces friction |
| Cosmetic unlocks / skins | Needs economy design; separate milestone |
| > 2 players | Core game loop is 1v1; scaling to 4 players changes the design |
| In-app purchases | Not until distribution validated |
| Push notifications | Requires native shell; not relevant for Web-first launch |
| Replay / spectate | Nice to have; not core |
| Sound on Web autoplay | Godot web audio requires user interaction first; first click/tap unlocks audio automatically — no extra work needed, just a known browser behaviour |
| Landscape mode | Portrait-only for v1.0; canvas centred on desktop |
| Offline multiplayer cache | Bluetooth is gone; offline = single-player only |
