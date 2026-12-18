# Combat Switch Grader

A RuneLite plugin for Old School RuneScape that analyzes gear switch speed, offensive prayer synchronization, and attack rhythm during PvM and PvP encounters.

## Scoring Rubric

Each attack following a gear swap that meets the minimum item threshold is scored out of 100 points:

- Switch execution speed (50 pts): 1 tick = 50, 2 ticks = 25, 3+ ticks = 0
- Offensive prayer sync (30 pts): active matching prayer on the attack tick = 30, otherwise 0
- Attack rhythm and cooldown (20 pts): 0 lost ticks = 20, 1 lost tick = 10, 2+ lost ticks = 0

Grades: S (100), A (80-99), B (65-79), C (50-64), F (<50). Note that 80+ requires on-tick prayer synchronization or a fast 1-tick switch with prayer active (max score without an offensive prayer is 70).

## Features

- Floating HUD toast displayed above your character with smooth alpha fade, grade badge, score, item count, swap ticks, prayer status, and lost ticks.
- Sidebar panel tracking cumulative session totals (total switches, 1-tick rate, on-tick prayer rate, lost ticks/seconds, average score, and rank distribution) alongside the 50 most recent switch cards.
- One-click session summary copy for Discord/clan chat and session reset.
- Food delay compensation: solid food adds 3 ticks and Cooked Karambwan adds 2 ticks to the attack timer; potions and brews add 0 ticks.
- Supports standard, Royal Titans (`Deadeye`, `Mystic Vigour`), and lower-tier offensive prayers (`Piety`, `Chivalry`, `Ultimate Strength`, `Incredible Reflexes`, `Rigour`, `Eagle Eye`, `Hawk Eye`, `Augury`, `Mystic Might`, `Mystic Lore`).
- Optional S-rank sound chime and game-chat summary output in plugin settings.

## Building & Running

Requires JDK 11.

Run unit tests:

```bash
./gradlew test
```

Build the standard plugin JAR (`build/libs/combat-switch-grader-1.0.0.jar`):

```bash
./gradlew jar
```

Launch RuneLite in developer mode:

```bash
./gradlew run
```

## Support

Optional support is welcome via [GitHub Sponsors](https://github.com/sponsors/cook0001) or [Ko-fi](https://ko-fi.com/patchcraft).
