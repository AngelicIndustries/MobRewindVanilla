# Development and verification

## Reproduce the checks

Use JDK 25 and the Gradle wrapper. The version override also works in a checkout without tags.

```sh
export VERSION=0.1.0
./gradlew spotlessApply build
./gradlew runServer -PgameTests=mrv
```

The server runs the mod's Behavioral tests in `run/gametest` on port 25674, then exits.
Use `-PgameTestPort=25675` for a different port. The test source set stays out of the release jar.
The default Behavioral build is `a26d6e9-snapshot`. To use a local dev jar, set `behavioralJar` in `local.properties`.

For Nimble Spiders, add `-PwithNimble`. Lure a crab up a three-block ledge, then into a pool to check the change of movement helpers.
For EFR, add `-PefrJar=/path/to/etfuturum-dev.jar` to the server command.
The `mrvefr` group expects that build's default features enabled.

## Goat rams

On flat ground in Survival on Normal difficulty, put a stone wall one block behind you. Leave seven clear blocks ahead and put away wheat. Use `/summon mobrewindvanilla.goat ~ ~ ~4 {RamCooldown:0}`. Keep other animals away for this check.

* The goat backs up to the start of the lane, faces you and lowers its head for one second. Moving to another block during this warning makes it line up again.
* Step sideways after it starts running. The goat should continue straight and break one horn on the wall. An eligible bystander in the lane can take the hit instead.
* A failed setup retries after 600 ticks, or 100 for a screaming goat. Completed charges use 600-6,000 or 100-300 ticks respectively. A miss still counts as a charge.

## Client resources

* ModularUI2 2.4.4 or newer is required on both sides for llama inventory synchronization.
* Dep Ensurer 0.0.1 or newer is required on both sides. Forge rejects a missing Dep Ensurer.
* The client declaration in `META-INF/depensurer.json` requires Friends&Foes Forge 5.0.9 for 1.20.1. The published coordinates are [CurseForge 602059 / 10449815](https://www.curseforge.com/minecraft/mc-mods/friends-and-foes-forge/files/10449815) and [Modrinth BOCJKD49 / DL6kOjBS](https://modrinth.com/mod/friends-and-foes-forge/version/DL6kOjBS). The CurseMaven coordinate is `curse.maven:friends-and-foes-forge-602059:10449815`. Only Dep Ensurer manages this resource dependency. Leave the modern mod off Forge's classpath.
* The standard Dep Ensurer build can resolve missing sources. Its CurseForge build lists missing files. The dedicated server skips this client jar.
* Dep Ensurer mounts the Moobloom, Crab and Copper Golem texture and sound directories, buttercups and three crab egg sprites. The Moobloom uses the cow model with flower attachments. The Crab uses the mounted sheet's palette on an independent model. The Copper Golem prefers the matching modern Minecraft model and textures. Its fallback uses Friends&Foes colors for each oxidation stage.
* MCLib 0.4 is shaded into the mod. Asset Director requests Minecraft 26.1.2 textures and 26.4.1 sound effects. The first uncached start needs network access. Model layouts and animations ship with the mod. No Minecraft or Friends&Foes texture sheets, sounds or jars are bundled. Frostbite uses a local skin because the texture version predates the mob.
* To rebuild the layouts, pass the directory of Ewan Howell's CEM Template Loader `.jem` files to `python3 tools/layouts.py`. Use `node tools/textures.mjs` for the original fallback art and `node tools/calls.mjs` with FFmpeg and libvorbis for fallback calls. These steps are unnecessary for a normal build.

## Movement

See the [per-mob comparison with Java 26.4.1](Behavior.md) for differences and reference classes.

Every species is registered through Behavioral's `Replacements.own`. The entity package uses `MobLocomotion.protectPackage`.

| Mobs | Decision logic and movement |
| --- | --- |
| Frog, Axolotl | ModernBrain with shared look and movement tasks. Ground navigation switches to free swimming and DolphinMotor in water. The frog uses a turn-limited WalkProfile on land. Frog jumps use Move.launch and tongue pulls use Fling. |
| Tadpole | ModernBrain with free swimming and DolphinMotor. |
| Glow Squid | SquidBehavior's swim channel with a short escape response. The squid owns rotation and stroke timing so the tentacles and swimming impulses stay together. |
| Goat, Copper Golem | ModernBrain with ground navigation and natural walking. The goat also uses Move.launch. |
| Moobloom | EntityCow with Behavioral's CowBehavior, water-avoiding ground navigation and WalkProfile.VANILLA. |
| Llama, Trader Llama | ModernGoals and ground navigation with natural walking. The llamas share caravan and spit goals. |
| Allay, Parrot, Vex | FlightMotor and free flight. The Allay uses ModernBrain for delivery, a 48-block navigation range and a thrust profile with vertical braking. The standard hovering motor gave an airborne Allay too little acceleration to overcome the 1.7 velocity cutoff. The others use ModernGoals. Parrots switch to ground movement when perched. |
| Crab, Drowned | ModernGoals with ground and swimmer navigation, switching to DolphinMotor underwater. Drowned use a short Move.launch to clear the last lip of a beach. |
| Frostbite, Parched | ModernGoals with shared targeting, projectile and melee goals and natural walking. |

## Scope

The mob vote behaviors follow the [Friends&Foes 1.20.1 source](https://github.com/Faboslav/friends-and-foes/tree/5cf4194880b0e469344ad65d363e583e361c443d/common/src/main/java/com/faboslav/friendsandfoes/common/entity).
Mooblooms use the 1.7.10 cow AI. The server selects [flower variants](Mooblooms.md) and sends the resolved flower stack and color to clients. Crabs use Nimble Spiders near walls when enabled. Behavioral handles swimming and ordinary walking. Without Nimble Spiders, contact with a wall enables ladder climbing. A clutch shares one block and uses metadata for egg count and damage.
Copper Golems prioritize chest sorting over random button presses. They use the pumpkin construction with EFR and a single copper button type.
Trader Llamas arrive with the Wandering Trader. Wild Vexes are opt-in. There are no raids or illagers.
Llama packs have 3–15 slots and a separate carpet slot. Parrots share the player's one passenger slot. Allays throw items at the recipient or a note block. Golems use a copper chest or a designated vanilla chest as input. Full oxidation can create a statue block. Drowned seek shore at night and fight in melee.
Only ordinary vanilla zombies convert. Their immersion timer resets on unload.
Frostbite uses Uralte Zauber Frost I or Slowness II. Parched use EFR tipped arrows when available. The full [26.4 freezing system](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4) and powder snow are absent.

## Local 0.1.0 results

The standalone dedicated server passed all 56 project tests. The axolotl hunt took one retry in the final run. Checks include a full 900-tick zombie conversion,
Allay delivery to a note block, a parrot mounting and dismounting, llama taming and carpet persistence,
helping a hunting axolotl, bucket rollback, blocked prey, a drained clutch and copper sorting.
Mob vote checks cover cow breeding and shearing, nesting, hatch counts, jukebox dancing, button pulses, lightning and disabled mob griefing.
The egg tests trigger hatch updates directly. The thaw and growth tests start close to the transition. Goat tests start at the end of the ram cooldown. The axolotl check seeds the damage roll and the ranged Frostbite starts with an ice ball.

With Nimble Spiders and EFR 2.6.52-GTNH the server passed 61 project tests without retries, including five EFR tests covering 14 wood sign variants, bee pollination,
beetroot seeds, amethyst Allay duplication and building, waxing, scraping and repairing a golem.

Separate checks exercised the trader visit schedule, payment, stock, save and load, llama leads, departure, EFR arrow type and three-block wall climbing. One standalone visit failed to get closer in the first 90 ticks and passed on retry. A follow-up with 13 randomized visits and eight traders approaching from different directions passed all 14 cases. Terrain and other entities can still delay arrival.

Additional dedicated server checks covered the five pack sizes, migration of nine-slot packs, shift-click transfers in both directions, a 26-block sorting trip with vanilla and Iron Chests inputs, cargo release, statue comparators, revival and a Drowned attacking a villager. The first beach runs exposed a stall at the last water cell. After adjusting the landing step, all 20 crossings from deep water reached the bank.

The Allay retrieved and threw a renamed, worn pickaxe on nine unobstructed routes. These included a 29-block horizontal offset and a 15-block height difference. The tests checked the thrown item and pickup cooldown. The drops started half a block above the floor so their bounding boxes were clear of the ground.

In an isolated AA client, a strength-five llama exposed 52 synchronized slots including 36 player slots, 15 pack slots and one carpet slot. A client shift-click moved a diamond from hotbar slot 1 to container slot 37. The diamond and carpet survived a llama reload. Shift-clicking again returned the diamond to the player.

An isolated AA client rendered all four poses and revived an oxidized statue with four axe uses. It played the creeper imitation through the referenced priming event at 0.6 volume, the Frostbite imitation, a weathered golem step, a tadpole flop and the Friends&Foes crab hurt sound. The 26.4.1 index resolved 196 requested sound events to 658 cached audio files, including all 41 parrot calls.

Each CrowdCost case compares 100 mobs against 100 vanilla zombies in the same run.
The limit is 1.50. These ratios are from the run with Nimble Spiders and EFR.

| Mob | Relative cost | Mob | Relative cost |
| --- | ---: | --- | ---: |
| Glow Squid | 0.16 | Frog | 0.52 |
| Tadpole | 0.08 | Axolotl | 0.13 |
| Crab | 0.65 | Moobloom | 0.52 |
| Goat | 0.74 | Parrot | 0.65 |
| Llama | 0.85 | Trader Llama | 0.77 |
| Allay | 0.67 | Copper Golem | 0.71 |
| Drowned | 0.81 | Frostbite | 0.63 |
| Parched | 0.59 | Vex | 0.75 |

The additional crowd of 100 frogs carrying clutches with no water scored 0.57. A separate standalone run with 100 Wandering Traders, excluding their escorts, scored 0.56.

In an isolated Adventura Arcana client, Dep Ensurer verified Friends&Foes 5.0.9. The Wandering Trader appeared with both llamas, turned invisible at night and drank milk in daylight after reloading. A crab followed Biomic kelp up a three-block ledge. The sampled trader, llamas and crab reported zero foreign writes. In combat, an ice ball applied Uralte Zauber Frost to an iron golem and a Parched inflicted Weakness on a player with EFR 2.7.10-GTNH installed.

Multiplayer joins, audio quality and long-term natural encounter rates remain unverified. See the [screenshots](Gallery.md).
