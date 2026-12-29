# Better Combat integration

Status: I5 built and tested in a dev client (2026-12-02, Better Combat 1.9.0+1.20.1-forge, see 17). On 1.21.1: Better
Combat 2.4.0 (D-N4-02). Release verification: docs/TEST_MATRIX.md

Better Combat is optional. MineFantasy never names a Better Combat class: the integration is data
(`data/minefantasyreforged/weapon_attributes/`, ignored when Better Combat is absent) plus one guard in MineFantasy's
own combat code.

## What Better Combat gets

One `weapon_attributes/<item>.json` per MineFantasy weapon (41 files, generated for 1.20.1 by `tools/convert_assets.py`,
`gen_compat_bettercombat()`, from `WeaponType.java` and `MFRItems.java`; `tools/audit_integration.py` checks that every
weapon has one), plus 7 for the digging axes and scythes (below). Each file names a Better Combat preset as `parent` and sets two attributes:

- `two_handed` from MineFantasy's own stats (greatsword, battleaxe, warhammer, halbeard). Katana, spear and lance
  stay one-handed: Better Combat's katana/spear presets are two-handed, MineFantasy's are not.
- `attack_range`. Better Combat uses it instead of entity reach, so MineFantasy's reach bonus can't stack with it.
  (Better Combat 2.x switches to the player's entity reach only when the item's stored attribute component carries a
  reach modifier; MineFantasy sets its modifiers per stack, so `attack_range` applies. The verification harness checks
  this for every file.) The range is `2.5 + bonus / 2` where `bonus` is the
  entity reach MineFantasy adds (reach + 1 blocks): 4.0 for greatsword, battleaxe, warhammer and katana, 4.5 for
  spear, halbeard and lance, 2.5 for the rest, 2.0 for daggers (Better Combat's own dagger value). Tunable: override
  any file with a datapack.

Damage, attack speed, materials and weight are untouched: Better Combat reads the stack's attributes, which
MineFantasy already sets per material.

The full mapping is in [11_WEAPON_COMPATIBILITY_MATRIX.md](11_WEAPON_COMPATIBILITY_MATRIX.md).

## One swing, one cost

Better Combat hits every target of a sweep with its own `player.attack`, all in the same tick. MineFantasy charges
stamina and throws a heavy weapon's aim off per hit, so a sweep through three zombies would cost three times. With
Better Combat (or, from I6, Epic Fight) installed and `[compat] betterCombat = true` in the common config,
`weapon/SwingGuard` lets those per-swing costs happen once per attacker per tick:

- the swing (`AttackEntityEvent`): off-hand penalty (95 stamina) and the weighted-weapon aim throw;
- the hit (`onProperHit`): the stamina cost of a landed hit and the heavy-weapon aim throw.

Everything per target stays per target: damage, injuries, weapon specials, knockback, parries, combat XP.
Without Better Combat (or with the option off) nothing changes.

## Better Combat's own fallback

Better Combat guesses attributes from item ids for any item with a default attack-damage attribute and no file.
Checked against MineFantasy (on 1.21.1 it looks only at the item's stored attribute component, which MineFantasy's
weapons and tools leave empty, so it guesses nothing for them):

- Weapons (`WeaponItem` extends `SwordItem`) would be guessed, some wrongly (waraxe as a two-handed double axe,
  halbeard matches nothing). The 41 files above replace every guess.
- Crafting tools (hammers, knives, needles, saws and so on, `CrafterToolItem`) have no default attack damage, so
  Better Combat leaves them alone. The roadmap expected otherwise; corrected here.
- Digging tools (`ForgedToolItem`): on 1.20.1 the guess gave the `*_axe` tools Better Combat's axe (the same as vanilla
  axes) and the `*_scythe` tools its two-handed scythe. On 1.21.1 seven files keep exactly that (`parent` only:
  `bettercombat:axe`, `bettercombat:scythe`; D-N4-02); override them with a datapack if unwanted. Picks, mattocks,
  spades, trowels, hoes and lumber axes get nothing, as before.

## Off-hand

MineFantasy has no off-hand attacks of its own. Better Combat allows dual wielding when neither weapon is
`two_handed`. MineFantasy's rule (two-handers and spear/lance with anything but a shield cost stamina and throw the
aim off) still runs on every main-hand swing, so a spear plus sword pair can be dual wielded but pays the penalty.

## Dev client

`gradle.properties`: `dev_bettercombat=2.4.0+1.21.1-neoforge` with its libraries
`dev_playeranimator=2.0.4+1.21.1-forge` and `dev_clothconfig=15.0.166+neoforge` (Modrinth version numbers). Empty `dev_bettercombat` = not loaded.

## Not supported

Better Combat together with Epic Fight (neither mod supports it).
