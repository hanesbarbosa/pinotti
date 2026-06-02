# CONTEXT: Jogo Pinotti — Mobile Multiplayer Game

> Source: "Jogo Multiusuário para Celular: Estudo sobre o Desenvolvimento de Jogos Móveis"
> Author: Hanes Barbosa Marques de Oliveira — Universidade Potiguar (UnP), 2009
> This document summarizes the application as described in the thesis, to serve as the
> foundation for a modernized, state-of-the-art specification.

---

## 1. Product Vision

**Pinotti** is a casual mobile game named after its protagonist — a charismatic frog — designed
for short play sessions (queue waiting, idle time). The game targets a broad age range with a
short learning curve, immediate appeal, and no commitment to extended play. The core loop
is simple enough to be played one-handed.

The thesis aimed to validate the full game-development pipeline (concept → art → modelling →
code → test) for Java 2 Micro Edition (J2ME) on Bluetooth-capable Nokia Series 60 handsets,
produced as an academic artefact at a Brazilian university in 2009.

---

## 2. Target Platform (Original)

| Attribute | Value |
|---|---|
| Runtime | Java Micro Edition (JME / J2ME) |
| Profile | MIDP 2.1 |
| Configuration | CLDC 1.1 |
| Multiplayer transport | Bluetooth JSR-82 |
| SMS API | JSR-120 (available but not used) |
| Primary target device | Nokia Series 60 (1st+ gen) |
| Connectivity | Bluetooth 10 m range, point-to-point only |
| IDE | NetBeans 6.1 |
| UML tool | JUDE |
| Art tools | Adobe Photoshop CS2, Macromedia Flash 8 |
| Persistence | RMS (Record Management System) — on-device only |

Multiplayer via carrier data networks was explicitly rejected as too costly/slow. Infrared was
rejected due to line-of-sight requirement. Bluetooth was chosen for its zero-cost peer-to-peer
local networking.

---

## 3. Character & Art Direction

- **Protagonist:** Pinotti, an anthropomorphised frog. Originally designed with human-like
  hands; later reverted to natural amphibian form to fit the small screen.
- **Art style:** Pixel art — each pixel hand-colored to minimize palette size and file size.
  No anti-aliasing filters on character outlines (characters move over the background,
  so no fixed neighbour color exists for interpolation). Strategic manual pixel placement
  was used to soften diagonal edges.
- **Screen orientation:** Portrait (height > width). The frog's vertical body shape was chosen
  to take advantage of this.
- **Animation technique:** Sprite sheets (one continuous image per object containing all
  animation frames side by side). A sliding window reveals one frame at a time. Frame
  sequences are defined as integer index arrays (e.g., walk cycle = [0, 1, 2]).
  Frame rate target: 12 FPS → one cycle tick every ~80 ms.
- **Static background:** The background does not scroll or change, reducing rendering cost.
  Only the protagonist, falling boxes, and hazard objects are animated.
- **HUD elements:** Score, lives, and time (multiplayer) are displayed without text labels
  to save screen space; icon-based representations only.
- **Asset format:** PNG (Portable Network Graphics), exported from pixel-art tool.
- **Prototyping tool:** Macromedia Flash MX — used for animation validation before
  porting to J2ME.

---

## 4. Game Rules

### 4.1 Shared Concept

A fixed scene with a background and layered foreground objects. Boxes fall from the top of
the screen at random horizontal positions. The player controls Pinotti horizontally and can
jump. Collision with a box triggers that box's effect.

**Scoring:** Points are proportional to the height of the box when caught — catching a box
closer to the ground scores more (higher risk, higher reward).

**Box types are cumulative:** once a new box type starts appearing, it never stops. The
trigger for introducing new box types is the player's score (can also be time or another
parameter per variant).

### 4.2 Single-Player Mode

| Object | Effect on collision |
|---|---|
| Mosquito box | +points (proportional to height at collision) |
| Life box | +1 life (rare, sporadic) |
| Fire box | Spawns a fire hazard at box position; damages player if touched |
| Piranha box | Spawns a piranha that jumps up from below to player height once |
| Cloud box | Spawns a cloud that moves horizontally toward player and fires a lightning bolt |

**Player mechanics:**
- Horizontal movement left/right (d-pad)
- Jump with simulated gravity (y-axis increments decelerate on ascent, accelerate on descent)
- Simultaneous key presses not supported on most devices; simulated in software
- Speed defined by a fixed "step" parameter

**Lives system:** Player starts with N lives. Each hazard collision deducts one life. At 0
lives the game ends. Game-over screen offers "play again" or "quit".

**High scores:** Top 5 scores persisted to device via RMS (non-volatile). Loaded into
volatile memory at startup to avoid slow I/O during gameplay. Score recorded only in
single-player mode.

**No time limit in single-player.** Sessions are open-ended.

### 4.3 Multiplayer Mode (2 Players, Local Bluetooth)

**Setup:** One device acts as Master (server), the other as Slave (client). The Master
initiates Bluetooth inquiry (device discovery), finds the Slave's service UUID, connects.
The Slave advertises its service and waits. Each player picks their role through the menu.

**Scene:** Both players share the same vertical playing field. Two Pinotti frogs appear on
screen simultaneously.

**Box types in multiplayer:** Only two box types fall:
- **Point box** — +points to the player who catches it
- **Mine box** — gives the catching player a landmine to deploy

**Mine mechanic:**
- Pressing the down directional key deploys a landmine at the frog's current position.
- The mine arms after a brief delay (giving the deployer time to escape).
- Any frog (including the deployer) that steps on it loses a life.
- Multiple mines can coexist simultaneously.

**Damage in multiplayer:** Mine hits reduce the opponent's score (not lives), since the
primary goal is to outscore. The lives display can be hidden in this mode.

**Win condition:** Time-limited match (a shared countdown). When the timer expires, the
player with the highest score wins.

**Why time-limited:** Constant Bluetooth data exchange plus screen backlight from key
presses drain the battery rapidly. Short matches are better UX than a dead phone.

**Synchronisation architecture (Master/Slave):**
- All randomness (box X-position) is generated by Master and transmitted to Slave.
- Game logic (physics, collision, scoring) runs on both devices.
- Each turn: Slave sends its key input → Master applies both inputs, runs logic, serialises
  object states → sends state string back to Slave → both paint their screens.
- State is serialised as a delimited string; fields identified by fixed position.
- Master caches the Slave's Bluetooth address after the first connection to skip
  re-discovery overhead each turn.
- Time is managed by Master and shared to prevent per-device clock drift causing
  different match end times.

**Bluetooth connection flow (Master):**
1. Disable incoming inquiry/page scans
2. Run inquiry to discover nearby devices (filter: mobile phones)
3. Search each found device for the game's UUID service
4. Display device name; player selects target
5. Connect

**Bluetooth connection flow (Slave):**
1. Register game UUID and device name
2. Enable inquiry scan + page scan (become discoverable)
3. Wait for connection request; player accepts or denies
4. Connect; disable further discovery from other devices

---

## 5. Architecture & Code Structure

### 5.1 State Machine Model

The game is modelled as a state machine (Turing machine analogy). A central controller
object (`Cerebro`) reads inputs, evaluates rules, and mutates object states. Game objects
(boxes, hazards, HUD elements) are analogous to tape cells — they hold state but rarely
act on others autonomously.

### 5.2 Key Classes

| Class | Role |
|---|---|
| `PinottiMidlet` | MIDlet entry point; receives commands, loads the appropriate game thread |
| `JogoCanvas` | Main game thread (extends `GameCanvas`); runs the game loop |
| `Cerebro` | Decision-making controller; collision detection, rule enforcement, state transitions |
| Box classes | Mosquito, Fire, Piranha, Cloud, Mine, Life boxes — each manages own fall cycle |
| HUD objects | Score, lives counter, timer — painted from sprite sheets |

### 5.3 Game Loop (per turn, ~80 ms budget at 12 FPS)

```
1. Read key input
2. Apply logic (move frog, move boxes, detect collisions, update scores/lives)
3. [Multiplayer: exchange state strings with peer via Bluetooth]
4. Clear screen buffer
5. Paint all layers to buffer
6. Flush buffer to display (only when the time slice has elapsed)
```

### 5.4 OO Constraints for J2ME

The thesis explicitly documents performance-driven compromises:
- Avoid `synchronized` methods (slowest)
- Avoid interface dispatch (second slowest) — prefer instance or `final` methods
- Direct attribute access instead of getter/setter methods
- Minimise object count; reuse objects (pre-create all box/hazard objects at startup,
  toggle visibility rather than create/destroy)
- No floating-point (many target devices lack hardware FPU); gravity simulated with
  integer increments/decrements
- Animations: pre-created index arrays per animation state (no runtime frame calculation)

---

## 6. Menus & Navigation

Three menu scenarios:

1. **Main Menu**
   - "Instructions" → text screen with game rules
   - "New game" → choose single-player or multiplayer
     - If multiplayer: choose "search for device" (Master) or "wait to be found" (Slave)
   - "High scores" → display top 5 persisted scores (single-player only)

2. **Single-player flow:** Menu → game loop → game over → (optionally save score) → menu

3. **Multiplayer flow:** Menu → Bluetooth setup → game loop (timed) → results → menu

---

## 7. User Research Findings (Prototype Study, n=15)

A PC prototype was built in Macromedia Flash and tested with 15 volunteers before the
J2ME version was developed.

**Demographics:** 58% aged 20–29, 42% aged 30–39; 75% male, 25% female.

**Key findings:**
- 25% did not read the rules → the game must be self-explanatory / intuitive
- 83% understood how to play even without reading rules → usability baseline was good
- 60% found the jump movement difficult to control → jump responsiveness is critical
- 55% wanted to use items/objects against an opponent → drove the mine mechanic
- Most sessions: 5–15 minutes total (aligns with casual-game intent)
- 83% reported playing mobile games while waiting / as a pastime

**Desired qualities (extracted from responses):**
1. Fun and engaging
2. Easy to understand objectives
3. Satisfying character control
4. Gradual but achievable difficulty increase
5. Good graphics and animations

---

## 8. Identified Gaps & Limitations in Original Thesis

These are gaps noted from the thesis itself or implied by its constraints — prime targets
for improvement in a modern spec:

| Gap | Nature |
|---|---|
| Only 2-player local Bluetooth; no online play | Technology constraint (2009) |
| No persistent multiplayer scores/leaderboards | Explicit omission |
| No sound/music (art was limited to images) | Explicit scope limitation |
| No multiple levels or difficulty stages | Noted as user frustration (18% wanted more phases) |
| Mine mechanic: arbitrary damage to own score vs. lives inconsistency | Design ambiguity |
| No pause synchronisation protocol defined for Slave-initiated pause | Noted as an alternative flow only |
| Bluetooth only: 10 m range, in-person play required | Technology constraint |
| No accessibility considerations | Not addressed |
| No portrait/landscape adaptation | Portrait only, device-specific |
| High scores: single-player only, local only | Explicit design choice |
| No progression system or unlocks | Scope limitation |
| Collision detection: pixel-perfect vs. bounding-box not specified | Implementation detail left open |
| State synchronisation via string-delimited messages: fragile, no error correction | Known J2ME constraint |
| Battery drain from Bluetooth + backlight: acknowledged but not solved | Hardware constraint accepted |
| Sample for user research was small (n=15), skewed male, narrow age range | Acknowledged limitation |
