# Combat Switch Grader — RuneLite Plugin Specification

**Version:** 1.0.0  
**Target Environment:** Old School RuneScape (OSRS) / RuneLite Client  
**Compliance:** Jagex 3rd-Party Client Guidelines (Purely Analytical / HUD Overlay)

---

## 1. Executive Summary

**Combat Switch Grader** is a performance diagnostic and training plugin for RuneLite. It analyzes player combat mechanics in real-time during high-intensity PvM (Inferno, Raids, Colosseum, Awakened bosses) and PvP (Tribrid/NH) encounters.

The plugin functions as a fighting-game style judgment engine:
1. **Tracks gear swap speed** (1-tick vs. multi-tick).
2. **Audits offensive prayer sync** on the exact damage roll tick.
3. **Measures attack cooldown discipline** (detecting hesitation and wasted ticks).
4. **Delivers immediate visual feedback** (S/A/B/C/F ratings) and logs combat performance session metrics in the sidebar.

---

## 2. System Architecture

The plugin is structured as an **Event-Driven Finite State Machine (FSM)** with a rolling tick buffer:

```mermaid
flowchart TD
    subgraph RuneLite Events
        GT["onGameTick"]
        ICC["onItemContainerChanged (Equipment)"]
        AC["onAnimationChanged (Player)"]
        CM["onChatMessage / SoundEffect"]
        VC["onVarbitChanged (Prayers)"]
    end

    subgraph State Engine
        Buffer["Rolling Tick Buffer\n(Snapshots of equipped gear, prayers, delays)"]
        Cooldown["Weapon Cooldown Tracker\n(Next Available Attack Tick)"]
    end

    subgraph Evaluation
        Detector{"Attack Animation\nTriggered?"}
        Grader["Switch Grader Engine\n- Ticks to complete switch\n- Prayer active on hit tick\n- Wasted ticks elapsed"]
    end

    subgraph Presentation
        Overlay["HUD Toast Overlay\n(S/A/B/C/F Flash)"]
        Panel["Sidebar Panel\n(Session Stats & History Table)"]
    end

    GT --> Buffer
    VC --> Buffer
    ICC --> Buffer
    CM --> Cooldown
    AC --> Detector
    Detector -->|Yes| Grader
    Buffer --> Grader
    Cooldown --> Grader
    Grader --> Overlay
    Grader --> Panel
```

---

## 3. Data Models

### 3.1. `TickFrame`
Captures state during each 600ms engine cycle:
```java
package net.runelite.client.plugins.combatswitchgrader;

import java.util.Map;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.Prayer;

public class TickFrame {
    private final int tickNumber;
    private final Map<EquipmentInventorySlot, Integer> equippedItemIds;
    private final boolean pietyActive;
    private final boolean rigourActive;
    private final boolean auguryActive;
    private final boolean ateFoodThisTick;

    public TickFrame(int tickNumber, Map<EquipmentInventorySlot, Integer> equippedItemIds,
                     boolean piety, boolean rigour, boolean augury, boolean ateFood) {
        this.tickNumber = tickNumber;
        this.equippedItemIds = equippedItemIds;
        this.pietyActive = piety;
        this.rigourActive = rigour;
        this.auguryActive = augury;
        this.ateFoodThisTick = ateFood;
    }

    // Getters...
}
```

### 3.2. `WeaponAttack` & Combat Styles
Represents weapon characteristics and styles:
```java
package net.runelite.client.plugins.combatswitchgrader;

public enum CombatStyleType {
    MELEE,
    RANGED,
    MAGIC
}

public class WeaponAttack {
    private final int animationId;
    private final CombatStyleType combatStyle;
    private final int attackSpeedInTicks;
    private final String weaponName;

    public WeaponAttack(int animationId, CombatStyleType combatStyle, int attackSpeedInTicks, String weaponName) {
        this.animationId = animationId;
        this.combatStyle = combatStyle;
        this.attackSpeedInTicks = attackSpeedInTicks;
        this.weaponName = weaponName;
    }

    // Getters...
}
```

### 3.3. `SwitchScorecard`
The graded output produced after an attack:
```java
package net.runelite.client.plugins.combatswitchgrader;

public class SwitchScorecard {
    private final int attackTick;
    private final String weaponName;
    private final int itemsSwapped;
    private final int ticksToSwap;
    private final boolean prayerOnTick;
    private final int ticksLost;
    private final int score;
    private final String grade;

    public SwitchScorecard(int attackTick, String weaponName, int itemsSwapped,
                           int ticksToSwap, boolean prayerOnTick, int ticksLost,
                           int score, String grade) {
        this.attackTick = attackTick;
        this.weaponName = weaponName;
        this.itemsSwapped = itemsSwapped;
        this.ticksToSwap = ticksToSwap;
        this.prayerOnTick = prayerOnTick;
        this.ticksLost = ticksLost;
        this.score = score;
        this.grade = grade;
    }

    // Getters...
}
```

---

## 4. Animation & Weapon Catalog

Below are key animation IDs and speeds required for core combat styles:

| Style | Weapon / Spell | Animation ID | Speed (Ticks) | Required Offensive Prayer |
| :--- | :--- | :--- | :--- | :--- |
| **Melee** | Abyssal Whip / Tentacle | `1658` | 4 | Piety / Chivalry |
| **Melee** | Osmumten's Fang | `9471` | 5 | Piety / Chivalry |
| **Melee** | Scythe of Vitur | `8056` | 5 | Piety / Chivalry |
| **Melee** | Dragon Dagger (Spec) | `1062` | 4 | Piety / Chivalry |
| **Melee** | Dragon Claws (Spec) | `7514` | 4 | Piety / Chivalry |
| **Melee** | Godswords | `7644` / `7642` | 6 | Piety / Chivalry |
| **Ranged** | Bow of Faerdhinen / Crystal Bow | `426` | 4 | Rigour / Eagle Eye |
| **Ranged** | Toxic Blowpipe (Rapid) | `5061` | 2 (PvM) / 3 (PvP) | Rigour / Eagle Eye |
| **Ranged** | Crossbows (Dragon, Zaryte) | `4230` | 5 | Rigour / Eagle Eye |
| **Ranged** | Twisted Bow | `426` | 5 | Rigour / Eagle Eye |
| **Magic** | Powered Staves (Trident, Sang) | `1167` | 4 | Augury / Mystic Might |
| **Magic** | Tumeken's Shadow | `9493` | 5 | Augury / Mystic Might |
| **Magic** | Standard / Ancient Barrage | `1979` | 5 | Augury / Mystic Might |

---

## 5. Attack Cooldown & Action Delay Logic

### 5.1. Normal Cooldown
When weapon attack animation plays at tick $T$:
$$\text{Next Available Attack Tick} = T + \text{WeaponSpeed}$$

### 5.2. Consumption Delays (Eating / Potions)
* **Solid Food (Shark, Anglerfish, Mantas):** Adds $+3$ ticks ($1.8\text{s}$) to the weapon attack delay.
* **Combo Food (Cooked Karambwan):** Adds $+3$ ticks to weapon attack delay (eaten sequentially after solid food).
* **Potions / Saradomin Brews:** Adds **0 ticks** to weapon attack cooldown (weapon can fire unhindered).
* **Engine Event:** Intercept `ChatMessage` containing `"You eat"` or monitor inventory removal of food item IDs.

```java
public void onFoodConsumed() {
    if (nextAvailableAttackTick > currentTick) {
        nextAvailableAttackTick += 3;
    } else {
        nextAvailableAttackTick = currentTick + 3;
    }
}
```

---

## 6. The Scoring Algorithm & Rubric

Each switch sequence that ends with an attack and swaps $\ge 2$ items is scored out of **100 Points**:

### 6.1. Point Allocation
1. **Switch Execution Speed (50 Points):**
   * $\le 1$ Tick: **50 pts**
   * $2$ Ticks: **25 pts**
   * $\ge 3$ Ticks: **0 pts**
2. **Offensive Prayer Synchronization (30 Points):**
   * Correct prayer active on tick $T_{\text{attack}}$: **30 pts**
   * Inactive or off-tick prayer: **0 pts**
3. **Attack Rhythm & Cooldown (20 Points):**
   * $0$ Ticks Lost (fired immediately on cooldown): **20 pts**
   * $1$ Tick Lost: **10 pts**
   * $\ge 2$ Ticks Lost: **0 pts**

### 6.2. Grade Cutoffs
* **S (100 pts):** Perfect 1-tick switch, on-tick prayer, 0 ticks wasted.
* **A (80–99 pts):** Clean switch with minor hesitation or off-tick prayer.
* **B (65–79 pts):** 2-tick switch with clean attack.
* **C (50–64 pts):** Multi-tick switch with lost attack cycle.
* **F (<50 pts):** Severe tick loss and missed prayer buff.

---

## 7. User Interface & Display

### 7.1. Floating HUD Overlay (`SwitchGraderOverlay`)
* Renders a sleek floating notification near the player character or pinned to a customizable screen anchor.
* Displays for 1.8 seconds (with smooth alpha fade):
  * **Top line:** `[S] PERFECT SWITCH` (Color-coded: S = Gold/Cyan, A = Green, B = Yellow, C = Orange, F = Red)
  * **Bottom line:** `6-Way (1-Tick) | Rigour: On-Tick | Lost Ticks: 0`

### 7.2. Sidebar Session Panel (`SwitchGraderPanel`)
* **Session Summary Metrics:**
  * Total switches graded.
  * 1-Tick switch percentage (e.g. `84.2%`).
  * On-tick prayer accuracy (e.g. `92.0%`).
  * Total wasted ticks / lost DPS time.
* **Scrollable History Feed:**
  * Detailed log of each switch with timestamps, items swapped, and grade breakdown.
  * Button to "Copy Session Stats to Clipboard" (formatted for Discord/Clan channels).

---

## 8. Implementation Roadmap

- [x] **Milestone 1: Project Setup & Tick Engine**
  - Initialize project with RuneLite plugin template.
  - Implement `onGameTick` and rolling frame buffer.
  - Verify tick counter in client chat.
- [x] **Milestone 2: Animation & Attack Detection**
  - Build `WeaponAnimationLookup` dictionary.
  - Hook `onAnimationChanged` and calculate `ticksLost` relative to `nextAvailableAttackTick`.
- [x] **Milestone 3: Equipment Swap & Prayer Tracking**
  - Hook `onItemContainerChanged(InventoryID.EQUIPMENT)`.
  - Calculate `itemsSwapped` and `ticksToSwap`.
  - Check prayer state via `client.isPrayerActive(...)` on attack tick.
- [x] **Milestone 4: Food Delay Compensation**
  - Add consumption listeners to adjust cooldowns when eating solid food.
- [x] **Milestone 5: UI & HUD Presentation**
  - Build `SwitchGraderOverlay` for on-screen judgment toasts.
  - Build `SwitchGraderPanel` (Swing) for session history and metrics.
- [x] **Milestone 6: Testing & Edge Cases**
  - Test on POH Combat Dummy.
  - Test 2H weapon shield unequip handling.
  - Test Zulrah / Muspah / Raids switch scenarios.

