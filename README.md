# TP Surge 2.0.0
Minecraft 1.20.1 / Forge 47.x / DragonMineZ 2.2.1.
Daily successful reward limit starts at 10; resets on the next overworld day boundary (including sleep). Backward time changes do not grant extra resets. Capacity +1 costs 10 times current stat cost; reward level +1 costs 100 times current stat cost. Six tiers; Mythic 2%. Reward level multiplies base reward before DMZ training modifiers. Period toggles a non-pausing screen. Both sides need 2.0.0.

Build: upload source contents including .github to the existing repository with release tag dmz-dependency containing dragonminez-2.2.1.jar. Run Actions > Build TP Surge > Run workflow. Download TP-Surge-build artifact.

Not compiled or game-tested here. DMZ resource getter/setter names are unverified; upgrades fail closed if getTrainingPoints() or setTrainingPoints(double) are unavailable. Test TP deduction and persistence, sleep reset, multiplayer and GUI in a backup world. Existing history remains in memory only.
