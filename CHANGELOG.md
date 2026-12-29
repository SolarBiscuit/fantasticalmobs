FantasticalMobs (formerly Solar's Mobs) — Patch Notes
=====================================================

2.2.11
------
Bards now carry a slim model and a personal catalog of 10 original looping tracks
(tavern, Mediterranean, and East Asian styles). Five songs are free; a Guitar Pick
unlocks the rest. Paid requests loop three times. Ambient playing is rare instead
of a short nursery-rhyme cycle. Nightwind Horn is no longer used.

Archers only reposition when a target is within 1 block, with a 10s cooldown,
slower retreat, optional backpedal, and proper crossbow charge poses. About 5% of
shots are poison, slowness, or weakness.

Thieves hunt from a shorter range, deal half damage on the first hit, and can
rarely spawn in iron. Templars have more innate armor and almost never spawn in
pairs.

Femboy Jade chest info is tame-only. Sophisticated Storage empty slots show names,
and opening/ticking the storage GUI is hardened against spam crashes.

The Guitar Pick is dyeable, stacks to 16, and stays in the Solar's Mobs tab
(charms and the guide are no longer injected into Tools & Utilities). Item
tooltips were shortened. Trader coin prices are higher, with no copper-only deals.

The Botanist is now the Gardener (old worlds keep existing entities via aliases).

Configs moved to config/solarsmobs/:
  entities.toml, items.toml, compatibility.toml
The old world/serverconfig/solarsmobs-server.toml file is unused.

2.2.12
------
Femboy Sophisticated Storage menus no longer crash the server while the player
ticks (NoSuchFieldError on Core 1.5.x). Empty-hand sit always toggles sit;
shift-empty still opens the chest, and a failed SS open falls back to the vanilla
chest GUI. Sophisticated Storage can be turned off in compatibility.toml.

The Guitar Pick uses a two-layer dye: tinted body plus an untinted outline and
highlight, defaulting to the old orange.

compatibility.toml adds betterCombat (Better Mob Combat blacklist when off) and
sophisticatedStorage. Curios and Rat Currency comments were clarified.

2.2.13
------
Femboy main-hand only accepts tools and weapons (swords, axes, paxels, and similar).
Shift-click no longer dumps junk into the hand.

Sophisticated Storage Femboy chests map the player inventory and hotbar correctly
again (extra gear slots no longer shift hotbar indices).

compatibility.toml adds roomForTwo (default true). When enabled, one tamed Femboy
may occupy the owner's bed if it has space; otherwise they sit beside.

Tamed Femboys have a silent 0-10 affection meter. It grows by 0.5 each in-game
week and by 1.0 when they sleep in a bed with their owner. Hearts appear every 2
affection and whenever they share a bed. At 3 affection they jump back once if
the owner jump-spams in front of them; at 5 they have a 75% chance to sneak-spam
back twice.

2.2.14
------
Solar's Mobs passively heal 1 heart every 30s if they have not been hurt for 30s.
Armourer's Workshop is an optional dependency: all Solar's Mobs are skinnable, and
Dragon Knights apply bundled outfits once on first spawn.

Templars have 40 health and 12 armor, raise their banner shield, bounce 25% of
arrows, and sprint-jump 1-block obstacles.

Femboy follow uses a 14/8 leash, sneak-mimic is synced, they sleep on the bed
head, randomly sit, and Jade shows Affection instead of a chest. /solarsmobs
affection lists tamed Femboys. Sophisticated Storage upgrade widgets sit on the
upgrade row again.

Trader coin prices are higher, with no copper-only deals. Bard song fees start
at 3 gold coins.

Dragon Knights are rare 1.2-scale fighters with eight biome variants, diamond
swords, 10-block melee / 14-block accurate bows, and 30s End pearls. Water
knights swim after submerged prey. Death coins mix into lower denominations
(max 5 stacks). Relic Bag is a 2-row GUI and fits Relic Bag, back, or belt
Curios slots. Dragon Claw and Relic Bag appear in dungeon-style chests.
compatibility.toml adds armourersWorkshop, tideLoot, and dragonMountsLegacy.

2.2.17
------
Arborists can spawn in Biomes O' Plenty Auroral Garden. Solar's Mobs spawn
weights are about 25% lower.

Dragon Knights use three knight body skins, Better Combat bow/melee goals, and
50% Dragon Mounts egg drops (Holy drops an Aether egg). Water knights no longer
chase underwater. Badlands Autumnal knights show as Badland Dragon Knight in Jade.

Femboys sleep like a player, no longer sit at random, can be tamed with an
emerald block, wander 18 blocks before following, and look at dropped items.
Sophisticated Storage upgrade-slot highlights line up with the upgrade row.

The Relic Bag Curios slot only accepts a Relic Bag.

2.2.21
------
Natural spawns are rarer: every Solar's Mobs spawn group now has a 50% chance to
be allowed (Dragon Knights 10%, i.e. 90% rarer). Tune per mob in entities.toml
under spawning.spawnChance.

Pairs and packs are less common: each extra group member only joins 30% of the
time (spawning.packFollowerChance). Templars and Milliners keep their own pack
rules. Holy Dragon Knights whose spawn is cancelled no longer leave their guard
Templars behind.

2.2.22
------
Requires RatLib 1.0.7+. Optional RatRep must be 1.0.10+ and Rat Currency 1.0.7+.

Coin drops are mixed by RatLib's new coin mixer. Emerald, ruby, diamond and obsidian
coins are no longer deleted from Solar's Mobs drops, and high-tier values no longer
overflow. Dragon Knights now really drop 50 sapphire coins' worth (overflow had cut it
to about 7). Mixing runs after Rat Currency's own drops, so those are included.

2.3.0
-----
Dragon Knights move at about player speed: base speed 0.175 -> 0.3, they stroll at
walking pace and chase at roughly sprint pace. Configs still on the old 0.175
default are updated automatically.

Milliners no longer carry a golden shovel (existing ones have it removed on load).

Rat Currency drops from Solar's Mobs kills now roll anywhere from 1 silver to
1 platinum, spread evenly across silver, gold and platinum sizes. Tune with
drops.coinDropMinCopper / coinDropMaxCopper in entities.toml (replaces silverCoin).
Dragon Knights and Bards keep their own drops.

Arborists have a small extra chance to spawn near Moog's Voyager Structures lectern
gardens (mvs:lecturn_garden) and Atmospheric arid gardens (atmospheric:arid_garden).

Femboys:
- Two dedicated Curios charm slots. The curios panel is now a 2x2 grid with Head
  above Back and the two charms beside them.
- The empty main-hand slot shows an outline sword like the other gear slots
  instead of a grey iron sword.
- Femboys use the slim (3px arm) model; the few wide-arm skins keep the wide model.
- Femboy inventory GUI slots line up with the texture again (chest and player
  slots were 1px off, the large GUI's gear column was 18px off, hand slots 1-2px).

Femboy Sophisticated Storage chest:
- Upgraded chests get their full upgrade slots (copper 1, iron 2, gold 3,
  diamond 4, netherite 5) and those slots accept Sophisticated Storage upgrades
  again. The upgrade column lines up with its background.
- Upgrade slots no longer share indices with the gear/curios slots, which had
  stacked every upgrade slot into one misplaced square and sent clicks to the
  helmet slot. Player inventory slots are placed and drawn correctly.
- The chest keeps its contents across reloads and tier upgrades (it used to start
  a fresh, empty store each load). Items lost that way before 2.3.0 can't be
  recovered.
- Tier upgrades close any open chest GUI first. The chest shows its name as the
  GUI title, and per-chest upgrade limits apply.

2.3.2
-----
Dragon Knights really move at player pace now. Existing entities.toml files still
had movementSpeed = 0.1 (an older default), which overrides the code default, so
2.3.0's fix never applied. Configs holding either old default (0.1 or 0.175) are
moved to 0.3 on load. Base speed is back to 0.3 (2.3.1's test value of 1.0 removed).

Femboy backpacks use Sophisticated Backpacks' own cached wrapper instead of building
a new one every tick, so upgrade state (cooldowns, magnet/feeding timers, filters)
carries over between ticks and the GUI and ticking share one wrapper. On SB 3.26+
this also handles linked-storage backpacks.

2.4.0
-----
New mob: Wasteland Scavenger.
- Spawns only in Biomes O' Plenty Wasteland and Wasteland Steppe, alone and rarely
  (spawnChance 0.1, tune under spawning.spawnChance.wasteland_scavenger in
  entities.toml).
- Neutral faction in RatRep. Never starts a fight with players; once hit it fights
  back, and while angry it throws one splash potion of Slowness I per life at the
  player who attacked it. It is immune to Slowness.
- Zombies, skeletons, illagers, witches and spiders (in the dark) hunt scavengers;
  creepers ignore them. Scavengers only fight back.
- Player stats: 20 health, 4 armor.
- Weapons, by priority: Knaves' Needs Cloggrum Longsword/Sai/Cutlass (needs The
  Undergarden), then Simply More Iron Dagger, then Pickle Tweaks Flint Sword, then a
  Stone Sword. Each installed tier is picked 60% of the time, otherwise the next
  tier is tried.
- Three skins, chosen at random; the model follows each skin's arm width (slim or
  standard).
- Usual Solar's Mobs traits: out-of-combat regen, coin drops, hat bags, config
  entry, spawn egg, guide book page. Drops string, flint, iron nuggets and rarely
  a splash potion of Slowness.

2.4.1
-----
Wasteland and Wasteland Steppe (Biomes O' Plenty) now only spawn Wasteland
Scavengers from Solar's Mobs. The other mobs are removed from those biomes' spawn
lists, and config biome whitelists and the Bard / Arborist garden spawners skip
them too. Spawn eggs and commands still work there.

Dragon Knights are 95% rarer (spawnChance 0.1 -> 0.005) and Templars 50% rarer
(0.5 -> 0.25). entities.toml files still on the old defaults are updated
automatically; values you changed by hand are kept.

2.5.0
-----
Performance, memory and thread-safety pass. Requires RatLib 1.0.9+.

Femboy Sophisticated Storage chest:
- The chest now lives on the femboy (server side) instead of in shared static maps.
  Fixes a singleplayer race where opening a femboy chest could corrupt those maps
  (possible freeze or a chest losing its contents), and a leak where a Jukebox
  upgrade kept unloaded femboys, and in singleplayer the previous world, in memory.
- Chests are created on first use instead of for every femboy that loads, and a
  dead femboy's chest data is removed from the world's sophisticatedstorage data,
  which previously grew forever.
- Client and server always build the same GUI slots (the Curios setting is sent by
  the server), so mismatched configs no longer send clicks to the wrong slots.
- Closing the GUI frees the client's copy of the chest contents.
- Item pickup upgrades (chest and backpack) scan every 4 ticks, staggered, and skip
  items with a pickup delay.

Threading:
- The config-screen tab is registered on the main thread (startup race with
  RatRep / Rat Currency).
- Better Mob Combat blacklist changes from config reloads run on the server thread.
- Bard songs load on the reload worker and swap in atomically. The song catalog
  packet now carries song names, so dedicated-server catalogs show every song, not
  just the two built-in ones.
- The recipe condition is registered during RegisterEvent instead of in the mod
  constructor.

Chunk safety: the Bard and Arborist-garden spawners only use loaded, ticking chunks.

Templars: a hired Templar no longer follows (or teleports after) its recruiter into
another dimension's coordinates; arrow checks run every 4 ticks and ignore arrows
stuck in the ground.

Lighter per-tick work:
- Monsters skip the Dragon Knight "avoid" and Scavenger "hunt" checks while none are
  loaded.
- Regen, coin and Armourer's Workshop hooks do their cheap checks first; Armourer's
  Workshop reflection is cached and retried at most 5 times per knight.
- End Warriors look only for Ender Dragons when checking for the dragon aura.
- Dragon Knights wait a second after a failed ender pearl instead of retrying every
  tick.
- Femboys look up their owner once per tick and no longer scan for nearby players
  to mimic jumps.
- Ender Ring and Dragon Claw checks run every 10 ticks.
- Spawn and trade item lists (Tide rod, Simply More staffs, Milliner hats, Gardener
  seeds, Mystical Agriculture tiers) are computed once.

Other:
- /solarsmobs affection <player> needs permission level 2.
- Skins added or changed by resource packs apply after F3+T (with RatLib 1.0.9).

2.6.0
-----
New mob: Feaster (Evil faction).
- Rare. Spawns in Biomes O' Plenty Wastelands and near abandoned MineColonies
  colonies (medieval birch / dark oak / oak / spruce and shire), roughly once per
  ~20 minutes spent in or near one.
- 40 health (a player plus 10 hearts), 4 armor.
- Wields Fantasy Weapons' Golden Horns Battleaxe, or a netherite axe with a red
  banner shield (gray gradient and cross) that it raises against melee swings.
- Leaves players alone unless attacked; RatRep mortal enemies of the Evil faction
  are attacked on sight. Archers and Templars treat it as an Evil foe.

New mob: Forgotten Knight (Neutral faction).
- Spawns only near Moog's Voyager Structures castle ruins, roughly once per ~5
  minutes spent there.
- Player health. Wears Fantasy Armor's full Chess Board Knight set and wields
  Fantasy Weapons' Chess Board Knight Polearm when those mods are installed,
  otherwise an iron sword.
- Fights only players who hit it. 10% chance to drop a Touhou Little Maid chess
  board.

Both use skins from textures/entity/feaster/ and textures/entity/forgotten_knight/
(slim or standard arms per skin); until skins are added there they borrow a
Wasteland Scavenger skin and the Templar skin. Both have the usual Solar's Mobs
traits (regen, coins, hat bags, config entries, spawn eggs, guide pages) and their
structure/biome spawn odds scale with their spawnChance in entities.toml.

Wasteland Scavengers are twice as common (spawnChance 0.1 -> 0.2; configs on the
old default update automatically).

Dragon Knights' own spawn rule now also refuses Wasteland biomes, on top of the
2.4.1 spawn-list removal.

The Arborist garden spawner became a shared structure/biome spawner (Arborist rates
unchanged).

2.6.1
-----
The mod is now called FantasticalMobs (mod list, creative tab, controls, config
screen, advancements and guide book; the jar is fantasticalmobs-<version>.jar).
The mod id stays "solarsmobs", so existing worlds, configs and datapacks keep working.

Feasters are retaliation-only toward players, like Wasteland Scavengers (no more
attacks on RatRep mortal enemies of the Evil faction).

Feasters wear Fantasy Armor's full Flesh of the Feaster set when Fantasy Armor is
installed.

Feasters and Forgotten Knights hunt zombies (not zombified piglins) and skeletons.

2.7.0
-----
Dragon Knights are now a single Nature-faction Dragonslayer instead of eight biome
variants.
- With Fantasy Armor they wear the full Dragonslayer set; with Fantasy Weapons they
  wield the Dragonslayer Halberd. Without those mods they keep the old Sharpness III
  diamond sword (no armor). The Power IV bow for ranged fights is unchanged.
- Kept: sprint-jump crits, arrow bouncing, the one-time heal and Strength/Haste below
  half health, coin/diamond drop, and the 50% Dragon Mounts: Legacy egg (now a
  random breed).
- Removed with the variants: elemental abilities (ice slowness splash, fire panic,
  ender pearls, forest regen, water breathing/swim boost/Tide riptide rod),
  fire immunity, variant drops (Holy Cross, ancient debris, blaze rods, saplings),
  Holy-variant Templar escorts and the Jade variant line. Holy Crosses still drop
  from Aetherial Templars.
- The eight variant spawn eggs are replaced by one Dragon Knight Spawn Egg; old eggs
  in existing worlds turn into it. Knights saved before 2.7.0 are re-equipped with
  the new gear when loaded.

Armourer's Workshop: the bundled Dragon Knight skins and the auto-apply hook are
gone, along with the armourersWorkshop and tideLoot options in compatibility.toml
(Tide support is removed entirely). The wardrobe profile stays, so AW users can
still dress FantasticalMobs mobs by hand.

Traveling Wizards always wear the full Fantasy Armor Wandering Wizard set when that
mod is installed (previously the helmet, with a 25% chance of the full set).

Renamed: Feaster -> Wasteland Feaster, Templar -> Aetherial Templar (names, spawn
eggs, Jade, advancements, guide book). Entity ids are unchanged.

Fix: Wasteland Feasters (and any mob whose Fantasy Armor spawn gear adds max health)
now spawn at full health.

2.8.0
-----
Dragon Knights get new gear (existing knights are re-equipped when loaded):
- Fantasy Armor's Sunset Wings set, or a full set of netherite armor without it.
- Fantasy Weapons' Sunset Wings Claymore, or the Sharpness III diamond sword. The
  Power IV bow for ranged fights is unchanged, and Sword Blocking works with any sword.
- Feur Elytra Wings' Crystal Claw Wings in a Curios back slot, worn together with the
  armor like a player would. Without a back slot (and without Fantasy Armor) the wings
  take the chest slot instead. Gear and wings never drop.

Armourer's Workshop support is fully removed: the wardrobe profile and the optional
dependency are gone.

Milliners wear a random hat from the pool they sell (Simple Hats hats, else other mods'
hats, else the vanilla helmets they trade). Existing Milliners put one on when loaded.

New debug command (ops): /fanmob debug [all|<mob>] lists how many of each
FantasticalMobs mob exist in loaded chunks, or one mob's count per dimension.

Femboys are 25% rarer (spawnChance 0.5 -> 0.375; configs on the old default update
automatically).

The guide book is now the Fantastical Mobs Guide: title, landing page, item name and
tooltip, plus updated Dragon Knight and Milliner pages.

2.9.0
-----
The Femboy has moved to its own mod, Some Odd Guys (mod id someoddguys), along with
everything that came with it: the Femboy Milk Bucket and fluid, the Sophisticated
Storage chest and Sophisticated Backpacks back slot, the Curios head/back/charm slots,
the Jade affection tip, the three Femboy advancements and /solarsmobs affection (now
/someoddguys affection). Install Some Odd Guys 1.0.0+ to keep Femboys.

This is a clean break: solarsmobs:femboy, its spawn egg, milk bucket and milk fluid
no longer exist, so Femboys and those items are removed from existing worlds when
you update.

With Some Odd Guys installed, the Femboy and Femboy Milk Bucket pages still appear in
the Fantastical Mobs Guide, and Femboys still stay out of Wasteland biomes.

Removed config options (now in config/SolConfig/someoddguys/): the Femboy spawn
entry, compatibility.sophisticatedStorage, compatibility.roomForTwo and
commands.affectionCommand. FantasticalMobs no longer has any Sophisticated mod
dependency.

Fix: the forge:milk item tag no longer fails to load. FantasticalMobs listed its milk
fluids in the item tag, which made Minecraft drop the whole tag (other mods' milk items
included).

Requires RatLib 1.0.11 (per-mod spawn rules, so FantasticalMobs and Some Odd Guys
don't overwrite each other's).

2.9.1
-----
Fix: the Relic Bag's Curios slot now registers. Its slot file was in data/curios/slots/
instead of data/curios/curios/slots/, so Curios logged "relic_bag is not a registered
slot type!" and players never got the slot.

2.10.0
------
Shared mob code now comes from RatLib 1.1.0 (required) instead of being copied into each mod:
passive regen, coin drops on kills, the Better Mob Combat blacklist, Curios slot access and the
mob Curios render layer, slim-arm skin detection and spawn-group handling. No gameplay change,
except that regen timers restart once on existing mobs after updating.

FantasticalMobs now owns its rules for Some Odd Guys mobs, so Some Odd Guys no longer knows
about FantasticalMobs at all:
- Tamed mobs (including Some Odd Guys' Femboy) leave Thieves alone while their owner wears the
  Thieves Guild necklace, unless the Thief started the fight. This now goes through RatLib's
  target rules.
- The Wasteland belongs to the Wasteland Scavenger for every mod's RatLib mobs, and the
  Femboy is listed (optionally) in solarsmobs:wasteland_excluded.
- The Femboy and Femboy Milk Bucket guide pages ship with FantasticalMobs again, and are only
  shown when Some Odd Guys is installed.

2.10.1
------
Requires RatLib 1.2.0. Trader coin pricing now uses RatLib's shared coins-or-item helper
(CoinPrices.coinsOr) instead of FantasticalMobs' own copies. Prices and no-coin fallbacks are
unchanged:
- Gardener: seed pouch (gold coins or emeralds) and Mystical Agriculture seed tiers (coins, with
  sapphire paid in platinum when sapphire coins are missing, else gold ingots / diamonds /
  netherite ingots).
- Traveling Wizard: coin prices, falling back to its emerald/gold/lapis/etc. costs.
- Milliner: enchanted vanilla helmets (coins, or the helmet's material / diamonds for netherite).
  Hat and hat-bag prices keep RatCurrency's floor-with-variance pricing, which has no RatLib
  equivalent.

Unchanged on purpose: Gardener, Arborist and Milliner stay plain RatLib traders rather than
RatLib's new village ProfessionTrader. That base class replaces their goals (Gardener melee and
faction hunting, Arborist panic/monster avoidance, Milliner hit-and-flee) and adds a home leash,
night return and restocking, which would change how they behave.

2.10.2
------
The Relic Bag moved to RatCore: Curios Extras (modid ratcore_curiosextras), together with its
relic_bag Curios slot, its open key and its chest loot. Install Curios Extras alongside this
version: existing solarsmobs:relic_bag items are remapped to the new bag with their contents. The
bag now has 36 slots and collects relics automatically while worn.
Removed here: the item, menu, screen, key mapping, OpenRelicBagPacket (network protocol is now 2),
the relic_bag slot/entity/tag data, the relic_bag item config key and the Patchouli entry.

2.10.3
------
The mod list now shows the license the project has had all along: MIT (it said All Rights Reserved).
No gameplay changes.
