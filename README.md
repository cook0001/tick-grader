# Combat Switch Grader — RuneLite Plugin

A high-performance diagnostic and training plugin for Old School RuneScape (OSRS) running on RuneLite. It analyzes player combat mechanics in real-time during PvM encounters (Inferno, Raids, Colosseum, Awakened bosses) and PvP tribrid/NH fights.

The plugin functions as a fighting-game style judgment engine:
1. **Tracks gear swap speed** (1-tick vs. multi-tick).
2. **Audits offensive prayer sync** on the exact damage roll tick.
3. **Measures attack cooldown discipline** (detecting hesitation and wasted ticks).
4. **Delivers immediate visual feedback** (S/A/B/C/F ratings) and logs combat performance session metrics in the RuneLite sidebar.

---

## 🎯 Scoring & Grading Rubric

Each switch sequence ending in an attack and swapping $\ge 2$ items is scored out of **100 Points**:

* **Switch Execution Speed (50 Points):**
  * $\le 1$ Tick: **50 pts**
  * $2$ Ticks: **25 pts**
  * $\ge 3$ Ticks: **0 pts**
* **Offensive Prayer Synchronization (30 Points):**
  * Correct prayer active on tick $T_{\text{attack}}$: **30 pts**
  * Inactive or off-tick prayer: **0 pts**
* **Attack Rhythm & Cooldown (20 Points):**
  * $0$ Ticks Lost (fired immediately on cooldown): **20 pts**
  * $1$ Tick Lost: **10 pts**
  * $\ge 2$ Ticks Lost: **0 pts**

### Grade Cutoffs
* **S (100 pts):** Perfect 1-tick switch, on-tick offensive prayer, 0 ticks wasted.
* **A (80–99 pts):** Clean switch with minor hesitation or off-tick prayer.
* **B (65–79 pts):** 2-tick switch with clean attack.
* **C (50–64 pts):** Multi-tick switch with lost attack cycle.
* **F (<50 pts):** Severe tick loss and missed prayer buff.

---

## 🚀 Key Features

* **Floating HUD Toast Overlay:**
  * Displays above player or pinned to screen with smooth alpha fade.
  * Shows grade badge, title, numeric score, item count, swap speed, prayer accuracy, and lost ticks.
* **RuneLite Sidebar Panel:**
  * Real-time session metrics: Total switches, 1-tick rate (%), on-tick prayer rate (%), lost DPS ticks, and average score.
  * Rank breakdown: Count of S, A, B, C, and F ranks.
  * Scrollable history feed of recent switches with timestamps and breakdown cards.
  * **"Copy Stats"** button for instant Discord/Clan chat reports.
  * **"Reset"** button to restart session tracking.
* **OSRS Engine Delay Compensation:**
  * Solid food (Shark, Anglerfish, Manta Ray) adds $+3$ ticks to weapon cooldown.
  * Combo food (Cooked Karambwan) adds $+3$ ticks to weapon cooldown.
  * Potions / Saradomin Brews add $0$ ticks to attack cooldown.
* **2-Handed Weapon Unequip Awareness:**
  * Automatically ignores shield unequip when donning 2-handed weapons (e.g. Bow of Faerdhinen, Twisted Bow, Scythe of Vitur, Elder Maul, Colossal Blade, Toxic Blowpipe).
* **Ruinous & Standard Prayer Support:**
  * Evaluates Piety, Chivalry, Rigour, Eagle Eye, Augury, Mystic Might, Decimate, Annihilate, Vaporise, and Trinitas.

---

## 🛠️ Building & Running

### Prerequisites
* JDK 11 or JDK 17 (pre-configured via `gradle.properties`).

### Run Unit Tests
```bash
./gradlew test
```

### Build Distribution JAR
```bash
./gradlew jar
# Output: build/libs/combat-switch-grader-1.0.0.jar
```

### Build Shadow JAR (All-in-one with RuneLite)
```bash
./gradlew shadowJar
# Output: build/libs/combat-switch-grader-1.0.0-all.jar
```

### Launch in RuneLite Developer Mode
```bash
./gradlew run
```

---

## 📁 Project Structure

```
Tick Grader/
├── combat_switch_grader_spec.md    # Complete technical specification
├── build.gradle                    # Gradle build script
├── settings.gradle                 # Project settings
├── gradle.properties               # JDK 17 home configuration
├── runelite-plugin.properties      # RuneLite plugin manifest
├── src/
│   ├── main/
│   │   ├── java/net/runelite/client/plugins/combatswitchgrader/
│   │   │   ├── CombatStyleType.java        # Style enum (Melee, Ranged, Magic)
│   │   │   ├── WeaponAttack.java           # Attack definition model
│   │   │   ├── TickFrame.java              # 600ms engine tick snapshot
│   │   │   ├── SwitchScorecard.java        # Graded output & rubric formulas
│   │   │   ├── WeaponAnimationLookup.java  # Weapon catalog & 2H logic
│   │   │   ├── CombatSwitchGraderConfig.java # RuneLite config interface
│   │   │   ├── SwitchGraderOverlay.java    # Floating HUD toast overlay
│   │   │   ├── SwitchGraderPanel.java      # Swing sidebar panel & metrics
│   │   │   └── CombatSwitchGraderPlugin.java # Event controller & state engine
│   │   └── resources/.../icon.png          # Sidebar plugin navigation icon
│   └── test/
│       └── java/net/runelite/client/plugins/combatswitchgrader/
│           ├── CombatSwitchGraderPluginTest.java # Developer runner
│           ├── SwitchScorecardTest.java          # Score & grade tests
│           ├── WeaponAnimationLookupTest.java    # Weapon speed & lookup tests
│           └── SwitchGraderEngineTest.java       # Tick & food delay tests
```
