# Known limitations

Status: reviewed in R8 (2026-12-28) and for 1.21.1 in N5 (2026-12-29); grows with each milestone

- Epic Fight is not supported (I6 dropped): no MineFantasy data for it; what happens if it is installed is in 06.
- JEI: no move-items button for the anvil (its metal must be hot). Recipe click areas only on the anvil, carpenter
  and kitchen bench screens, and their positions are estimates until checked in game.
- JEI: "tier" research (the smelting research of whichever metal is used) can't be checked before the metal is
  chosen, so those recipes are never hidden or marked locked.
- Farmer's Delight progression: after `/reload`, a client may keep showing the old FD crafting-table recipe until it
  rejoins (the server already refuses it). The removal uses the vanilla `RecipeManager.replaceRecipes`.
- Farmer's Delight tags can't follow the config switch (tags are data and can't read MineFantasy's config).
- Legendary Survival Overhaul: armour insulation follows the design, not the metal (LSO's item data is per item).
  The bloomery gives no heat (it has no lit state).
- Better Combat: ranges are MineFantasy reach squeezed into Better Combat's scale (2.5 + half the reach bonus), a
  judgement call; tune with a datapack. MineFantasy's `*_axe` and `*_scythe` digging tools carry Better Combat's
  axe/scythe presets (as Better Combat guessed them on 1.20.1).
- Better Combat dual wield: MineFantasy's off-hand penalty applies per main-hand swing, not per off-hand swing.
- Farmer's Delight: MineFantasy's bread roll counts as `c:foods/bread`, so FD sandwiches can use a roll (1 wheat plus
  quern, clay pot and oven) where bread costs 3 wheat. Accepted; remove it from the tag with a datapack if unwanted.
- KubeJS and CraftTweaker: custom MineFantasy recipes from scripts are expected from their JSON support but untested
  (the JSON itself is tested through datapacks, `docs/DATAPACKS.md`; KubeJS 2101.7.2 loads alongside MineFantasy).
- Connected framed glass: checked with Athena 4.0.6 on 1.21.1 (blocks and panes join). The CTM data is shipped but
  untested; Fusion reads neither format (backlog MB-08).
- Legendary Survival Overhaul: the values (forge heat, armour insulation, food and drink) are loaded by LSO, but not
  tuned in play.
- MineFantasy 1.12.2 worlds cannot be converted, and worlds from the 1.20.1 port are not supported on 1.21.1 (start a
  new world; MineFantasy item data in an old world can be lost).
