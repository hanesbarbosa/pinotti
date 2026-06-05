# Pinotti

A casual arcade game for 1–2 players. A charming pixel-art frog catches falling boxes
to score points while dodging fire, piranhas, and thunderclouds. In multiplayer, two
frogs compete on the same field and sabotage each other with landmines.

---

## Origin

Pinotti started as a 2009 undergraduate thesis at Universidade Potiguar (UnP), Brazil —
*"Jogo Multiusuário para Celular: Estudo sobre o Desenvolvimento de Jogos Móveis"*. The
original was written in Java 2 Micro Edition (J2ME), ran on Nokia Series 60 handsets, and
used Bluetooth for local 2-player matches.

The thesis studied the full game-development pipeline: concept, art, UML modelling, and
J2ME coding under the severe constraints of a 128×160 px screen, no floating-point
arithmetic, and a shared 6-mine Bluetooth session limited to 10 metres.

This repository revives that idea on modern infrastructure. Every core algorithm — the
non-linear jump curve, the scoring formula, the two-phase cloud hazard, the pre-allocated
object pool — is preserved faithfully from the original source, then extended where the
original left explicit gaps: online multiplayer, sound, progression, leaderboards, and
accessibility.

The original J2ME source is kept in `code/` as a reference. The new game lives in `game/`.

---

## Repository layout

```
pinotti/
├── code/                         Original J2ME source (Nokia Series 60, 2009)
│   ├── src/                      Java source files + sprite assets
│   ├── nbproject/                NetBeans 6.1 project files
│   └── build.xml                 Ant build script
├── docs/
│   ├── pinotti_thesis.pdf        Original thesis (Portuguese)
│   ├── CONTEXT.md                Game context distilled from thesis analysis
│   └── SPEC.md                   Full design and technical specification (v1.1)
├── game/                         Godot 4 project
│   ├── project.godot
│   ├── scenes/
│   │   ├── game/game.tscn        Main game scene
│   │   └── menus/                Main menu, game over
│   ├── scripts/
│   │   ├── game/                 GameManager, Pinotti, boxes, hazards, HUD
│   │   ├── menus/                Menu scripts
│   │   ├── services/             SettingsManager, Leaderboard (Supabase)
│   │   └── utils/verify.gd       Headless logic test
│   └── assets/                   Sprites, audio, fonts (pending)
└── README.md
```

---

## Rationale for the revamp

| Constraint in original | Solution in revamp |
|---|---|
| Bluetooth only — 10 m, in-person | Online via WebSocket relay server |
| No sound | Chiptune soundtrack + SFX |
| All box types active from tick 0 | Phase unlock system tied to score |
| Score wipe on mine hit (zero all points) | 25 % score penalty — keeps late-game mines useful |
| Local top-5 only, device-only | Global leaderboard via Supabase (weekly + all-time) |
| 50-second multiplayer match | 90-second default with sudden-death tie-break |
| Pixel-perfect J2ME collision | Body-tight collision shapes in Godot |
| No accessibility consideration | 4 colour palettes, full input remapping, reduced-motion |

Everything that was correct and distinctive in the original is kept as-is:
the `[25, 10, 5, 2, 1]` jump curve, the `Y + 100` scoring formula, the piranha's
steeper arc `[50, 30, 10, 5, 3, 2, 1]`, the cloud's rise-then-snapshot behaviour,
the death animation that flies the frog off-screen before subtracting a life, and
the 12 FPS game-logic tick rate.

---

## Getting started

### Prerequisites

- [Godot 4.3 or later](https://godotengine.org/download) (tested on 4.6.3)
- No other dependencies for local development — the game runs with placeholder
  colored-rectangle visuals without any art assets.

### Open the project

```bash
godot --editor --path game/
```

Or launch Godot, click **Import**, and select `game/project.godot`.

### Run headless logic tests

```bash
godot --headless --path game/ --script res://scripts/utils/verify.gd
```

Covers: `GameManager` reset, HP cap, damage/life-restore, scoring formula,
combo multiplier, and phase-unlock thresholds.

---

## Building for each platform

All exports are done from the Godot editor via **Project → Export**. Install the
export templates first: **Editor → Manage Export Templates → Download**.

### Web (primary target)

1. Add a **Web** export preset.
2. Click **Export Project**, choose a destination folder (e.g. `dist/web/`).
3. Serve the folder with any static host. For local testing:
   ```bash
   cd dist/web && python3 -m http.server 8080
   ```
   Then open `http://localhost:8080`.

> The web export requires the server to send `Cross-Origin-Opener-Policy: same-origin`
> and `Cross-Origin-Embedder-Policy: require-corp` headers to enable the audio thread.
> **itch.io sets these automatically**. For a self-hosted server, add them to your
> nginx/Apache config or use the included `_headers` file if deploying to Netlify/Cloudflare Pages.

### Android

1. Install [Android Studio](https://developer.android.com/studio) and set up the Android SDK.
2. In Godot: **Editor → Export → Android**, set the keystore path and package name.
3. Click **Export Project** → produces an `.apk` (debug) or `.aab` (Play Store).

Minimum API level: 21 (Android 5.0). The game targets API 34.

### iOS

1. Requires a Mac with Xcode 15+ and an Apple Developer account.
2. In Godot: **Editor → Export → iOS**.
3. Click **Export Project** → generates an Xcode project.
4. Open the Xcode project, set your team, and run on device or archive for App Store.

### Desktop (Windows / macOS / Linux)

1. Add a **Windows Desktop**, **macOS**, or **Linux/X11** export preset.
2. Click **Export Project**.
   - Windows: produces a `.exe` + `.pck`
   - macOS: produces a `.dmg` or `.app` bundle
   - Linux: produces an ELF binary + `.pck`

No additional runtimes or installers needed — the export is self-contained.

---

## Game design overview

For the complete specification see [`docs/SPEC.md`](docs/SPEC.md).

### Core loop

A single screen, portrait orientation. Boxes fall from the top at random horizontal
positions. Pinotti (the frog) moves left/right and jumps to catch them.

**Scoring** is proportional to how low the box is when caught: `points = box_y + 100`.
A box caught near the ground yields ~235 points; one caught at the top yields 100.
Consecutive catches without taking damage build a combo multiplier (×1 → ×1.5 → ×2 → ×3).

### Box types and hazards

| Box | Effect |
|---|---|
| Mosquito (green) | +score |
| Life (pink) | +1 HP, up to cap of 3 |
| Fire (orange) | Spawns a stationary fire hazard |
| Piranha (blue) | Launches a piranha that jumps up from below |
| Cloud (grey) | Spawns a cloud that rises, then flies toward a snapshot of the player's position; a live lightning bolt trails it |

### Progression

Box types are introduced phase by phase as the score climbs:

| Phase | Score threshold | New box type |
|---|---|---|
| 1 | 0 | Mosquito, Life |
| 2 | 500 | Fire |
| 3 | 1 500 | Piranha |
| 4 | 3 500 | Cloud |
| 5+ | +2 000 per phase | Speed and frequency only |

### Multiplayer

Two frogs share the same field. Catching a mine box grants a charge; pressing down
deploys a landmine that arms after a short delay and damages whoever steps on it
(including the deployer). A mine hit deals 1 HP and a 25 % score penalty.

The match is time-limited (90 s default). Win by eliminating the opponent or
outscoring them when time expires. Equal score at time triggers a 30-second sudden-death
extension.

### Controls

| Action | Keyboard | Gamepad |
|---|---|---|
| Move left / right | ← → or A D | D-pad / left stick |
| Jump | Space, ↑, or W | South button |
| Deploy mine | ↓ or S | D-pad down |
| Pause | Esc or P | Start |

All bindings are remappable in Settings.

---

## Implementation status

| Area | Status |
|---|---|
| Single-player game loop | Complete (placeholder visuals) |
| All box types and hazards | Complete |
| Phase unlock system | Complete |
| HUD (hearts, score, popup) | Complete |
| Main menu and game-over screen | Complete |
| Local best score | Complete |
| Pixel-art sprite assets | Pending |
| Audio (music + SFX) | Pending |
| Multiplayer (WebSocket relay) | Pending |
| Global leaderboard (Supabase) | Pending |
| Settings screen | Pending |
| How-to-play screen | Pending |

---

## License

Source code: MIT.  
Original thesis and sprite assets: all rights reserved by the author.
