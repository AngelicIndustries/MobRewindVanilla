# Mob Rewind: Vanilla field guide

Every mob has a spawn egg. For a quick look, use `/summon mobrewindvanilla.frog` or substitute the ID below.

## Wetlands and caves

| Mob and ID | Where to look | What to try |
| --- | --- | --- |
| Glow Squid `glow_squid` | Water in total darkness at least 27 blocks below sea level by default | A hit from a player or mob dims the squid for five seconds. It drops 1-3 glow ink sacs before Looting. |
| Frog `frog` | Swamps | Lure and breed adults with slimeballs. Frogs walk on flat ground and line up for two seconds before jumping a gap or ledge. Give the pair a nearby water source with air above it. One parent lays frogspawn. |
| Tadpole `tadpole` | Frogspawn hatches into 2-5 tadpoles after 3-10 minutes | Feed slimeballs to shorten the 20-minute growth period. A water bucket carries one and pauses growth. |
| Axolotl `axolotl` | Water below sea level in lush caves, lush biomes, rivers and swamps | Scoop it up with a water bucket. Breed with clownfish. It hunts squid and Drowned and plays dead to recover from an injury in water. Help finish its prey for Regeneration and relief from Mining Fatigue. |
| Crab `crab` | Sand or mud in swamps and on beaches | Breed with kelp, or raw fish if the pack has no kelp. One parent buries 1-4 eggs in sand or mud. They crack twice before hatching. Crabs climb walls, wave and dance to records. Nimble Spiders lets crabs turn onto walls and follow paths along them. Without it they climb on contact like a ladder. |

Use glow ink on a vanilla or Et Futurum Requiem wood sign to brighten the text, and a normal ink sac to remove the effect.
Craft a glow item frame with one frame and one glow ink sac. The frame glows without lighting the room.

For existing worlds, set `glowSquidMaxY=36` in the habitat settings to use the new default.
This ceiling moves with sea level. A saved value of 30 keeps the older, deeper spawn range.

With Angelica dynamic lights and Supernova in RGB mode, Glow Squids cast level 10 cyan light.
It goes out when a player or mob hits the squid and fades back in over the last half-second of the five-second recovery.
You can disable it in Angelica's entity settings. This client-side light leaves mob spawning unchanged.

### Raising frogs

The biome where a tadpole matures determines its color. The color stays with the adult when it travels.
A frog eats the smallest slimes for slimeballs and the smallest magma cubes for froglights.
To see the tongue attack, use Normal difficulty and put away any slimeballs. Stand on flat ground and run these commands without moving.

```
/summon mobrewindvanilla.frog ~ ~ ~3
/summon Slime ~1.5 ~ ~3 {Size:0}
```

Try `LavaSlime` in place of `Slime` for a magma cube. Watch from the side to see the tongue stretch and pull back.

Place the light against a face to choose its axis. It emits light level 15.

| Climate | Frog | Froglight |
| --- | --- | --- |
| Temperate and unmapped | Orange | Ochre |
| Hot biomes, jungle, savanna and mangroves | White | Pearlescent |
| Snowy biomes and the End | Green | Verdant |

### Extra frog prey

By default, frogs hunt only tiny vanilla slimes and magma cubes. Packs can add living entity IDs to `frogs.extraPrey` in `config/mobrewindvanilla.cfg`. Use one exact summon ID per line and restart. For example, these lines inside the `frogs` category add fireflies and both kinds of pixies.

```
S:extraPrey <
    TwilightForest.Firefly
    BiomesOPlenty.Pixie
    mobrewindiceandfire.pixie
 >
```

The frog deals 10 damage per bite. Prey that survives keeps its normal behavior. A killing bite leaves the mob's usual drops and can give the frog a temporary effect.

| Meal | Effect | Setting in ticks |
| --- | --- | --- |
| Twilight Forest or Mo' Creatures Firefly | Yellow-green or green glow | `mealGlowTicks=200` |
| Mob Rewind MM Lantern | Bright green glow | `mealGlowTicks=200` |
| Ice and Fire or Biomes O' Plenty Pixie | The pixie's own color and levitation | `mealGlowTicks=200`, `pixieLevitationTicks=80` |
| Et Futurum Requiem Endermite | Random short teleports to open ground | `endermiteTeleportTicks=200` |

Set a duration to zero to turn off that effect. A new glowing meal replaces the previous color and refreshes the timer. Angelica dynamic lights and Supernova RGB mode show the color on nearby blocks. The frog itself stays bright without them.

Both protections default to true. `protectCompanions` spares named, tamed, owned and leashed creatures. `protectCarriers` spares Allays with a sample or delivery and Pixies holding items. An Allay with an owner and a sample qualifies for both. Frogs check again before biting.

Adventura Arcana turns both protections off. Keep pets away from frogs if their species is on the prey list. Potted Flutters, player-summoned Vex minions, babies, tadpoles and other frogs stay off the menu. AA normally suppresses Biomes O' Plenty Pixies in favor of Ice and Fire Pixies.

## Pastures and companions

| Mob and ID | Where to look | What to try |
| --- | --- | --- |
| Moobloom `moobloom` | Flower forests and meadows | Milk adults with an empty bucket and breed two Mooblooms with wheat. Use a flower to change [variety](Mooblooms.md). Calves inherit either parent's variety. EFR bees can collect nectar. Shearing gives five matching flowers and permanently turns the Moobloom into a regular cow. |
| Goat `goat` | Hills and mountains | Goats can ram you unprovoked. Wait for the charge to start, then sidestep. A hit on stone, logs, packed ice or certain ores can break off a playable horn. Milk with a bucket or breed with wheat. |
| Llama `llama` | Mountains and savannas | Leash one to start a caravan. Nearby llamas line up and spit at wild wolves. Mount an adult empty-handed until it accepts you. Wheat and hay help. Equip a carpet or a chest after taming. Sneak and right-click to open the carpet slot and, with a chest, three rows of storage. Strength determines the number of columns, from one to five. Use shears to retrieve carpet. Breed with hay bales. |
| Wandering Trader `wandering_trader` | Occasional Overworld visitor within 48 blocks along each axis of a player | Right-click for nine offers. Stock is limited. Visits last 40 loaded minutes, paused while trading. The trader drinks invisibility potions at night and milk in daylight. |
| Trader Llama `trader_llama` | Up to two arrive with the trader | The blue-blanketed llamas defend their lead holder and spit at zombies. They leave with the trader. Secure one with your own lead, tame it or give it a name to keep it. |
| Parrot `parrot` | Jungle | Offer wheat, melon, pumpkin or EFR beetroot seeds. Cookies kill parrots. Right-click empty-handed to sit or follow. A bird can ride on your shoulder. Sneak to let it off. It mimics monsters and dances near a playing jukebox. |

## Helpers

**Allay** (`allay`) lives in forests and magical biomes. Give it a sample item. It looks for matching drops within 32 blocks, up to 16 blocks above or below it. It throws the items to you one at a time and waits three seconds before collecting more. Empty your hand and right-click to take back the sample. Durability and names can differ. Potion effects and colors of wool must match. Play a note block within 16 blocks to redirect deliveries there for 30 seconds. Play a record nearby and give a dancing Allay an EFR amethyst shard to duplicate it. Both have a five-minute cooldown.

**Copper Golem** (`copper_golem`) has a craftable spawn egg. Use three copper ingots or three iron ingots, one pumpkin and one redstone dust.

| | | |
| --- | --- | --- |
| | Pumpkin | |
| Ingot | Redstone | Ingot |
| | Ingot | |

With EFR you can also use a pumpkin on top of an uncut copper block. The copper block turns into the input chest, with the golem above it. Wax and oxidation carry over. Honeycomb stops oxidation, copper ingots repair damage and an axe removes wax before scraping copper.

The golem takes up to 16 items at a time from a copper chest. It uses the Iron Chests copper tier when available. With no copper chest, the chest under a newly built golem is its input. A golem from an egg chooses the nearest nonempty ordinary or trapped chest and remembers it. The other chests are destinations. Use an empty chest or put a sample of the item inside. The golem checks up to 32 blocks along X and Z and eight along Y. An empty hand retrieves a stuck load.

A fully oxidized golem can turn into a statue and drop its cargo. Right-click to cycle through standing, sitting, running and star poses. A comparator reads 1 through 4 respectively. Wax preserves the finish. Use an axe to remove wax, scrape off each layer and finally wake the clean copper golem.

When idle, the golem picks a nearby copper button, walks over and presses it. Craft a button from one copper ingot. The pulse lasts one second. The golem waits at least 15 seconds between presses. EFR honeycomb also attracts golems.

An unwaxed golem takes 7 hours to 7 hours 40 minutes of game time to advance each stage. Oxidation slows it down. Lightning fully heals a golem, speeds it up for one to two minutes and removes oxidation if the golem is unwaxed.

Both helpers require `mobGriefing` for collection. This rule also controls button presses, flower planting and crab nesting. When using the vanilla fallback, put items in the intended input before spawning a golem from an egg. Keep unrelated storage out of range.

## Hostiles

| Mob and ID | Habitat | Attack |
| --- | --- | --- |
| Drowned `drowned` | Dark ocean water with at least five water blocks overhead, or dark river water | Seeks water during the day, swims and fights in melee. At night it swims toward the surface, seeks a beach and can attack villagers and wandering traders. Some carry a fishing rod. Daylight restricts pursuit to targets in the water. Ordinary zombies start converting after 30 seconds underwater and change 15 seconds later. |
| Frostbite `frostbite` | Cold and snowy biomes | About one in four spawns holding an ice ball and can throw repeatedly. Hits apply Uralte Zauber Frost I for 4.5 seconds, falling back to Slowness II. Leather or being on fire prevents the effect. You can throw dropped ice balls. Submerging its head for 45 seconds turns it into a zombie. |
| Parched `parched` | Sandy biomes | Fires EFR tipped arrows when available. Both tipped and regular arrows inflict 30 seconds of Weakness. Sunlight does not burn it. |
| Vex `vex` | Eggs and summons by default | Dives through walls. Optional natural spawns occur at least 26 blocks below sea level in spooky and magical biomes. |

## Configuration

Open the mod's config screen or edit `config/mobrewindvanilla.cfg` and restart.
Under `spawning`, numeric values are relative weights. Set a weight to zero to disable natural spawns for that species.
Set `wanderingTrader=false` to stop scheduled visits. To allow wild Vexes, set `wildVexes=true` and give `vex` a positive weight. If JAS handles all spawning, zero every weight and disable scheduled visits. Eggs, buckets, breeding and crafting still work.
Tadpoles and Copper Golems have no natural spawn entry.

Under `habitat`, `overworldSeaLevel=0` uses the world's horizon, falling back to 63 when the horizon is zero or negative.
If a generator reports the wrong horizon, enter the first Y above ocean water. Biomic reports 191 on tall terrain automatically.
`glowSquidMaxY` is the ceiling at sea level 63. The default of 30 gives a ceiling of 158 at sea level 191.
Biomic's vertical biomes determine frog colors, Moobloom flowers and whether a Drowned is in a river.

Override frog colors with the biome ID lists `temperateFrogBiomes`, `warmFrogBiomes` and `coldFrogBiomes`.
Keep the lists disjoint. When Biomic supplies its ochre froglight, frogs use it and the standalone block stays registered for existing saves.

Packs can define [Moobloom varieties and habitats](Mooblooms.md) in `config/mobrewindvanilla/mooblooms.json`.

See the [screenshots](Gallery.md) and [testing and compatibility](Testing.md).
