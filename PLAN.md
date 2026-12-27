# Mob Rewind: Vanilla

Forge 1.7.10. Original design notes, 2026-12-26.

**Implementation status.** All 17 confirmed mobs are in the first snapshot.
See the [field guide](wiki/Home.md) for the implemented mechanics and
[verification notes](wiki/Testing.md) for coverage and differences from the
proposals below. The open roster remains undecided. Dep Ensurer supplies the client-only Friends&Foes dependency. Asset Director handles the 26.1.2 client resources.

## Confirmed roster (17)

| Group | Mobs |
| --- | --- |
| Water and wetlands | Glow Squid, Frog, Tadpole, **9** Axolotl |
| Land animals and birds | **3** Goat, **4** Llama, **6** Parrot, **19** Trader Llama |
| Helpers | **17** Allay, **18** Copper Golem, **20** Wandering Trader |
| Hostiles | **25** Drowned, **26** Frostbite, **27** Parched, **41** Vex |
| Mob vote picks | Moobloom, Crab |

Wild Vexes are opt-in. Illagers remain excluded. The Wandering Trader brings up to two leashed Trader Llamas.

## Proposed first release

Start with the glow squid. It exercises deep-water spawning, swimming, client effects
and loot before tackling a mob that changes species and crosses the shoreline.

### 1. Glow squid

Find a dark underground pool, startle a squid into a burst of glowing ink and bring
the ink home to light up a map wall or mark a tunnel.

* Spawn in water at light 0, at or below sea level minus 33 (Y 30 in a normal
  Overworld). Make the ceiling configurable for custom terrain. Test natural spawning
  in an actual cave pool as well as a controlled tank. Keep regular squid unchanged.
* Keep the pulsing swim stroke, drifting particles and escape from a nearby attacker.
  On a successful hit from a mob or player, squirt ink and start a 100-tick dimming
  timer. Recover brightness over the final 10 ticks. Save the timer and sync the
  transition to late observers. The glow is visual and leaves world light unchanged.
* Drop 1-3 glow ink sacs before Looting. Craft a glow item frame with a frame and
  one sac. Check displayed items, maps, rotation, breaking and drops in darkness.
* [Glow ink on signs](https://www.minecraft.net/en-us/article/caves---cliffs--part-i-out-today-java)
  brightens the text. Ordinary ink removes the effect. Preserve all four lines and
  edit permissions. The 1.7.10 sign packet only carries text, so persist a separate
  flag and sync it on change and chunk watch. Test a second client joining later.
  Et Futurum has a separate wood sign renderer. Check it independently.

Subclass `EntitySquid` for its stroke and tentacles. Override
the spawn check completely, including collision checks. Calling the parent would
require Y above 45 and below 63, ruling out every intended pool. Override ordinary
ink drops too. Use Behavioral's `SquidBehavior.SWIM` channel and squid-owned rotation.
Extend the shared behavior with an opt-in modern random swim and flee pair (priorities
0 and 1). Preserve external pulls. A generic fish motor would lose the squid stroke.
Check Mob Rewind's shark pulls and blue giant squid lightning conversion when installed.

### 2. Frog and tadpole

Breed two swamp frogs, split the clutch between a snowy pond and a desert oasis,
then bring the adults home. All three colors should coexist and keep their variants.

* Spawn adults on suitable, well-lit swamp ground. Include modded mangroves via
  biome mappings. Keep Mob Rewind's desert rain frog separate.
* Frogs walk, croak, swim and occasionally make a long jump. Check the landing
  and arc before launch. Start with a 4-block horizontal search, 2 blocks vertically
  and a 100-140 tick cooldown. Test lily pads, low ceilings and leaving water.
* Slimeballs lure and breed adults. One parent seeks a bank and lays one clutch
  on still water with air above. If no site exists, retain the pending clutch and
  retry later. Avoid the normal 1.7.10 baby animal birth path.
* Frogspawn breaks if its water disappears. Schedule one hatch after 3,600-11,999
  ticks, yielding 2-5 tadpoles. Save and reload before laying and before hatching.
* Tadpoles swim, flee and follow slimeballs. Feeding speeds growth. A water bucket
  captures one tadpole and preserves its age and custom name. Growth pauses in the
  bucket. At 24,000 growth ticks, replace it once with a persistent adult. Choose
  the variant where it matures. Save it through travel, portals and reloads.
* Hunt only size-one slimes and magma cubes by default. Approach within 1.75 blocks,
  pull with the tongue, then bite. Check the prey is still present and the attack
  succeeded. A frog kill replaces normal prey loot with one slimeball or one
  [froglight](https://www.minecraft.net/en-us/article/block-month--froglight).
  Respect loot rules. Test interrupted attacks and two frogs chasing the same prey.

| Maturation biome examples | Adult | Small magma cube drop |
| --- | --- | --- |
| Swamp, plains, unmapped biome | Temperate, orange | Ochre froglight |
| Desert, jungle, savanna, mangrove swamp | Warm, white | Pearlescent froglight |
| Frozen river, snowy plains, snowy taiga | Cold, green | Verdant froglight |

Use explicit biome mappings with pack overrides. Biomic already registers
`biomic:ochre_froglight`. Prefer it for drops when present. Keep the standalone
block ID registered for old saves and hide the duplicate from normal item lists.
All three lights should rotate like pillars and emit light level 15.

Use `ModernBrain` for both stages. For frogs keep core tasks plus the first
valid activity in order of tongue, lay spawn, long jump, swim and idle. Use
`Either.of(Ground.walker(), Free.swimmer())` with `SwitchMotor.steering` to walk
on land and use `DolphinMotor` in water. Request a checked jump via `Move.launch`
and a tongue pull via `Fling`. Continuous hopping would replace the ordinary walk.
For tadpoles use core and idle tasks with `Free.swimmer()` and `DolphinMotor`.
Both modern mobs use smooth swimming. Compare depth and turns with 1.20.1 before
tuning. See Mob Rewind's `EntityPlatypus` and `BlockTriopsEggs` for the shoreline
and scheduled block patterns. The clutch sizes differ.

## Confirmed mob vote picks

These two are in scope. Their specific mechanics and release order are proposals.
Use original models, textures and sounds.

* [Moobloom](https://www.minecraft.net/en-us/article/minecraft-live-vote-for-next-mob).
  Flower forest cow. Proposed interactions include shearing for flowers and visits
  from Et Futurum bees when available. Test with bees absent and avoid uncontrolled
  flower spread.
* [Crab](https://www.minecraft.net/en-us/article/counting-down-minecraft-live).
  Waving mangrove crab with optional Nimble Spiders climbing. Keep separate from the two Sea Monsters crabs.

## Open roster

Numbers retain the original selection order. All 56 options below are undecided.
The first nine rows cover the remaining Java backport options
through 26.4. Include raid associates only if selected for a standalone encounter.
Et Futurum overlap means the local source has support, subject to configuration.
Brown Mooshroom is a variant. The last three rows cover unreleased concepts.

| Group | Options |
| --- | --- |
| Land animals | **1** Armadillo, **2** Camel, **5** Panda, **7** Polar Bear, **8** Sniffer |
| Aquatic animals | **10** Cod, **11** Dolphin, **12** Nautilus, **13** Pufferfish, **14** Salmon, **15** Tropical Fish, **16** Turtle |
| Overworld encounters | **21** Bogged, **22** Breeze, **23** Camel Husk, **24** Creaking, **28** Phantom, **29** Sulfur Cube, **30** Warden |
| Ocean threats | **31** Guardian, **32** Elder Guardian, **33** Zombie Nautilus |
| Nether | **34** Happy Ghast, **35** Hoglin, **36** Piglin, **37** Piglin Brute, **38** Strider, **39** Zoglin |
| Raid associates | **40** Ravager |
| Et Futurum overlap | **42** Bee, **43** Endermite, **44** Fox, **45** Husk, **46** Rabbit, **47** Shulker, **48** Stray, **49** Brown Mooshroom |
| Modern versions of 1.7.10 mobs | **50** Cat, **51** Skeleton Horse, **52** Zombie Horse, **53** Zombified Piglin |
| Mob votes | **54** Barnacle (Monster of the Ocean Depths), **55** Great Hunger (Mauler), **56** Wildfire (Hovering Inferno), **57** Glare, **58** Rascal, **59** Tuff Golem, **60** Penguin |
| Biome votes | **61** Meerkat, **62** Ostrich, **63** Vulture |
| China prediction poll | **64** Chinese Alligator, **65** Golden Monkey, **66** White-lipped Deer, **67** River Dolphin |

Checked against the Java 26.1.2 client spawn eggs, Forge 1.7.10 entity list and
Et Futurum's CommonProxy. Later changes include the [Sulfur Cube](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-2)
and [Frostbite](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4).
The [Copper Golem](https://www.minecraft.net/en-us/updates/copper-age-drop) shipped
after losing a vote. See the [community votes](https://minecraft.wiki/w/Community_Vote)
and separate [China prediction poll](https://minecraft.wiki/w/Chinese_prediction_poll).

## Project and verification

* Proposed standalone sibling `MobRewindVanilla`, mod ID `mobrewindvanilla`, package
  `industries.angelic.mobrewindvanilla`. Follow the Angelic GTNH build conventions.
  Require Behavioral and Dep Ensurer. Keep base Mob Rewind, Biomic, Et Futurum and JAS optional.
* Target Java Edition 1.20.1 behavior for the first three mobs. Use client-side Asset Director requests as in
  Biomic's `VanillaArtwork` and Sea Monsters' `OceanSounds`. Keep vanilla assets
  out of the distributed jar. Test cached, offline, resource pack and server starts.
* Give each species a stable registration and spawn egg. Give each naturally
  spawning mob its own spawn switch. In the pack, JAS owns natural spawning.
  Turning it over to JAS must leave breeding, hatching and bucket release intact.
* Register every brain with `Replacements.own` and protect the entity package
  with `MobLocomotion.protectPackage`. Use shared path budgets, staggered searches
  and at least 100 ticks of backoff after failed site searches. Never load chunks.
* Run warped server game tests for each interaction above, obstacle navigation,
  save and reload, rejected bucket placement, natural spawn boundaries and
  compatibility with each optional mod present and absent.
  At sea level 63, test dark water at Y 30 (allow) and Y 31 (reject), then light
  level 1 at Y 30 (reject). Check a bucketed tadpole one tick from maturity in all
  three climates. Each release must leave one adult and an empty bucket.
* Run `CrowdCost` for 100 of each species against 100 vanilla zombies, maximum 1.5x
  in the same run. Also measure active swimmers, unreachable prey and 100 frogs
  unable to find a laying site. Check the slowest thought and zero foreign writes.
* Compare movement in isolated clients with mc-harness. Check idle transitions,
  tongue and jump timing, squid stroke and light recovery, hurt status and 300
  post-hit ticks. Record findings before claiming parity.

Source checks used the local Forge 1.20.1 sources in TraceRecorder, the 1.20.1
loot tables and biome tags in MobComparison, and Forge 1.7.10 sources. See also
[The Wild Update](https://www.minecraft.net/en-us/article/the-wild-update-out-today-java),
[Behavioral porting](../Behavioral/wiki/Porting.md) and the
[animation contract](../MobRewind/docs/ENTITY_ANIMATION_CONTRACT.md).
