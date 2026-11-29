# TP Surge 1.1.1 — DMZ TP history

This project targets Minecraft 1.20.1, Forge 47.x, and DragonMineZ 2.2.1.

## What's included

- Melee, DragonMineZ ki projectile-hit, and strike-technique reward rolls.
- Every eligible reward attempt is tracked, including attempts that fail the TP Surge chance roll.
- Successful rewards are multiplied using `StatsData.calculateTPGain(..., TpSource.TRAINING)`, which reads DragonMineZ's configured TRAINING TP source multipliers.
- A hold-to-view history HUD overlay, default key `.` (period). Rebind it in Minecraft **Options → Controls → Key Binds → TP Surge**.
- The latest 20 attempts are shown newest-first. Attack type and rarity have independent colors: MELEE gray, KI blue, STRIKE red; rarity has its own tier color.
- Failed rolls show `FAILED` and `0 TP`.
- History is kept in server memory and resets when the server/world is restarted.

## Build through GitHub Actions

This repository is configured for the browser-based GitHub Actions build:

1. Create a GitHub repository and publish a release tagged `dmz-dependency`.
2. Upload your DragonMineZ 2.2.1 jar as a release asset named exactly `dragonminez-2.2.1.jar`.
3. Upload the contents of this project ZIP to the repository's `main` branch, including `.github`.
4. Open **Actions → Build TP Surge → Run workflow**.
5. Download the `TP-Surge-build` artifact from the successful run. It contains the compiled mod JAR.

The workflow downloads the large DMZ dependency from the release asset and compiles with Java 17 / Gradle 8.8.

## Important testing notes

This source update has not been compiled or tested in a running Minecraft instance in this environment. A successful GitHub Actions build is the first compile check; after that, test in a backup world/server. In particular, confirm the DMZ strike event and ki projectile events match your gameplay setup. The history is attempt-based for the three event hooks currently supported; it does not log projectile misses that never produce a hit event.
