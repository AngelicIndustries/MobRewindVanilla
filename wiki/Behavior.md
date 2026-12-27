# Behavior comparison

I checked the named classes in the official Java 26.4.1 client, selected from [Mojang's version manifest](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json). The client SHA-1 was `c51ee711a01fe08367403248f57ab6be85b372ac`. This comparison concerns behavior. The MCLib resource version remains 26.1.2.

Moobloom and Crab have no Java 26.4.1 implementation. For those two and the button behavior of the Copper Golem, the reference was [Friends&Foes for 1.20.1](https://github.com/Faboslav/friends-and-foes/tree/5cf4194880b0e469344ad65d363e583e361c443d/common/src/main/java/com/faboslav/friendsandfoes/common/entity).

## What to check in game

| Mob and reference classes | Behavior in this port | Remaining differences |
| --- | --- | --- |
| Frog, FrogAi, SmoothSwimmingMoveControl, ShootTongue, FrogModel | On land, speed 1.0 gets a 0.1 multiplier, with a 10 degree turn limit. Step height is one block. Slimeball pursuit uses 1.25 and prey pursuit uses 2. Croaks last 60 ticks. | Behavioral samples landing sites and rejects continuous level ground. Modern navigation also tests for a short walking path. The webbed feet and body use procedural poses with modern cadence. |
| Tadpole, TadpoleAi | 24,000 ticks to maturity, slimeball feeding, idle swimming at 0.5 and panic at 2. | Growth and capture use the local bucket system. No age locking. |
| GlowSquid, Squid | A hit dims it for 100 ticks. Escape strength varies with attacker distance. Over air it flees horizontally. | The shared 1.7 squid stroke drives travel. The depth ceiling is configurable. |
| Axolotl, AxolotlAi | A nonlethal hit in water can trigger 200 ticks of playing dead. It rolls one in three, then checks damage or low health. Hunts squid and Drowned. | The swim controller uses calibrated 1.7 inputs. Clownfish replace tropical fish buckets. Prey selection covers a subset of modern tags. |
| MoobloomEntity, Cow | Cow movement, milking, wheat breeding, grass flowers, permanent conversion by shears. | Buttercup ships by default. Packs can define [varieties](Mooblooms.md) by block and metadata. EFR supplies bees. |
| CrabEntity, CrabBrain | Climbing, waving, dancing and nesting. | Nimble Spiders supplies wall paths and surface movement when enabled. Otherwise crabs climb on contact. Raw fish substitutes for missing kelp. |
| Goat, GoatAi, PrepareRamNearestTarget, RamTarget | Nearest visible combat target, 4-7 block approach, 20-tick warning, fixed charge and first contact. Adults deal 2 base damage and kids deal 1. Knockback scales with age, speed, effects, resistance and blocking. Ram cooldown survives reload. Long jumps use a 600-1,200 tick cooldown. | Behavioral checks routes in turn and tests the space covered between updates. Sword blocking stands in for shield blocking. Forge damage events still see the goat as the attacker. |
| Llama, LlamaFollowCaravanGoal | Follows the unclaimed end of a leashed caravan, leaves two blocks of space, speeds up if separated, spits at wolves and attackers. Calves inherit a parent's coat. | ModularUI2 synchronizes a carpet slot and three rows of one to five columns. |
| WanderingTrader, WanderingTraderSpawner | Overworld visits, two purchases, two uncommon sales, five common sales, night invisibility and daytime milk. | Uses a player as the destination and 1.7.10 goods with optional mod items. |
| TraderLlama | Defends its lead holder and attacks zombies. | Travels with the trader. A player lead, rider, name or taming protects it from expiry. |
| Parrot | One-in-ten seed taming, owner following, shoulder riding, music response and random nearby monster imitation. | One shoulder passenger. All 41 imitation events use MCLib. |
| Allay, AllayAi | Flight speed 0.1, pickup pursuit 1.75 and delivery pursuit 2.25. Note memory lasts 600 ticks. Duplication cooldown lasts 6,000 ticks. | Single-item throws to the player or note block. The item search extends 16 blocks vertically. |
| CopperGolem, CopperGolemAi, CopperGolemEntity | Chest sorting has priority over idle button presses. Wax, axe, repairs and lightning follow the Friends&Foes interactions. | Copper or designated vanilla input, 32 by eight search limits and four statue poses. |
| Drowned, Zombie | One-block steps, daytime water seeking, melee pursuit of submerged prey during daylight, and attacks on axolotls and iron golems. | Night surfacing, beach patrols and village targets. Tridents excluded by request. |
| Frostbite, RangedZombie | 24 health, speed 0.21. A quarter of natural spawns roll an ice ball. Continuous submersion converts it after 900 ticks. | Cold applies Uralte Zauber Frost I or Slowness II for 90 ticks. Burning targets and targets wearing leather are immune to cold. |
| Parched, AbstractSkeleton | 16 health, speed 0.25. Arrow intervals are 50 ticks on Hard and 70 otherwise. Weakness lasts 600 ticks. | Uses EFR tipped arrows when available. Otherwise the regular arrow applies Weakness on hit. No modern strafing. |
| Vex | Requires visible prey to acquire a player. Retaliates, charges from beyond two blocks and aims near eye level. | Wild cave spawns are off by default. Phases during attacks. No summoner, raids or illagers. |

## What the differences mean in play

### Llamas and traders

Llamas roll 15–30 maximum health independently of strength. Strength ranges from 1 to 5 and gives a chested llama 3, 6, 9, 12 or 15 storage slots. For a calf, the stronger parent's strength sets the upper bound on the roll. A 3% chance adds one level, up to five. Wheat adds three temper points and hay adds six. An untamed llama can buck its rider, gaining five temper on a failed attempt. Only hay attracts llamas and allows breeding.

ModularUI2 handles the carpet slot, the three storage rows and player inventory. The server sends the column count when it opens the screen. A pack saved without strength loads at strength 3, preserving its nine slots. A stack in a higher slot raises the minimum strength needed to display it. Existing animals keep their saved health attributes.

The Overworld checks for visits every 24,000 eligible ticks. The chance threshold begins at 25, rises by 25 up to 75 and resets after a successful visit. Java also makes a separate one-in-ten roll, so a visit every day would be unusual. The trader tries ten loaded positions within 48 blocks on each horizontal axis of a random player. With no village meeting-point system in 1.7.10, it heads toward the player's position at that time. The trader and up to two leashed llamas stay for about 40 loaded minutes, with the timer paused while trading. Breaking the lead alone leaves an untamed llama on its remaining timer.

### Parrots

A perched parrot rides the player as an entity. That uses the one passenger slot in 1.7.10. Modern Java stores a parrot on each shoulder independently. Here a second bird can still follow you. Sneaking, falling half a block, entering water, flying, sleeping, riding another entity or taking damage can dislodge the first bird. It waits five seconds before trying again.

A parrot samples eligible mobs within 20 blocks along each axis. The 41 Java imitation events are available for nearby mobs or rare random calls. MCLib supplies direct clips and the underlying sounds for nested references. The client applies each reference's volume and pitch. Class and subtype matching distinguish wither skeletons, zombie villagers, Parched and Frostbites. Modded species with unrelated class names may be missed.

### Allays

An Allay looks for a visible matching drop within 32 blocks and no more than 16 blocks above or below it. Pickup respects item delay and `mobGriefing`. The sample fixes the item and subtype, including wool color and potion contents. Tool wear and display names can differ. It carries one stack. The Allay can follow the giver within 64 blocks. Its navigator plans routes of up to 48 blocks at a time. Behavioral's FlightMotor uses vertical braking and 0.91 air drag. Turning and acceleration can differ from Java 26.4.1. An empty hand retrieves the sample and releases any remaining cargo.

A note block within 16 blocks takes priority for 600 ticks. Replaying that block refreshes the timer. A broken or unloaded block clears the destination. Within three blocks of the recipient, the Allay throws one item at a time. Thrown items have a ten-tick pickup delay. The Allay waits 60 ticks after its last throw before collecting more. Throws can miss a moving player.

### Copper Golems

Each search checks inventories in loaded chunks within 32 blocks along X and Z and eight along Y. The input resolver checks EFR for a copper chest, then the enabled copper tier from Iron Chests. Neither tested EFR build includes a copper chest. Without one, each golem remembers a vanilla input. Both halves of a double chest count as the same source. Breaking the input lets the golem choose again.

The golem takes up to 16 items from the first occupied slot. It looks for an empty chest or one holding a matching stack with room to spare. The 1.7 implementation inspects inventories before walking and skips incompatible destinations. Button pressing, repairs and lightning charging follow Friends&Foes.

An unwaxed golem advances one stage every 504,000–552,000 world ticks. At full oxidation it has a 0.58% chance each tick to turn into a statue when the space is air and `mobGriefing` is enabled. It drops its cargo and releases its lead. The statue stores the facing, name, pose, oxidation and wax. It can be mined, rewaxed and revived with an axe. The four poses give comparator strengths 1–4. Waterlogging is unavailable in 1.7.10.

### Drowned

Daylight restricts pursuit to targets in water. At night, a Drowned with no target swims toward the local water surface and searches within eight blocks horizontally and two vertically for a landing with two air blocks overhead. It uses Behavioral's amphibious navigation and a sinking DolphinMotor. A short launch helps it clear the last water block at a bank. Steep banks can defeat the route.

Targets include players, iron golems, axolotls, villagers, wandering traders and compatible baby turtles on land. Drowned ignore retaliation against their own kind and can alert nearby allies. They fight in melee and some carry a fishing rod. There are no tridents, modern offhand shells, powder snow conversions or zombie nautilus mounts.

## Frog movement checks

Frogs look for visible tiny slimes and magma cubes within 10 blocks. At less than 1.75 blocks the frog pulls its prey toward itself at 0.75 blocks per tick. The mouth opens and the tongue stretches, narrows and retracts over a ten-tick animation. The bite deals 10 damage after six catch ticks. Taking damage interrupts the catch.

Before chasing prey outside its reach, the frog checks that a path ends within tongue range. For airborne prey it can aim for the ground underneath. It remembers up to five unreachable targets for 100 ticks. Slime movement and collision use the 1.7.10 engine.

Packs can extend the prey list. The frog checks eligibility at selection, during pursuit and again at the bite. A killing bite can trigger a colored glow, Pixie levitation or Endermite teleports. See [extra frog prey](Home.md#extra-frog-prey).

On an isolated 1.7.10 client, a frog followed a player holding a slimeball across level grass. Six screenshots and the server trace showed alternating foot positions, no long-jump state, and a stop near the player. On a second course a frog started on a single grass block separated from the bank by a two-block gap. It faced the destination during the 40-tick preparation and landed across the gap. The repeated run recorded a heading of -135 degrees while X increased and Z decreased equally.

The frog's walk input comes from horizontal displacement times 25, clamped at 1, with a smoothing factor of 0.4. Land playback is 1.5 times the gait clock. Long jumps suppress the walk cycle. The motor accounts for 1.7 takeoff friction and separate horizontal and vertical drag. The test compares port behavior to the reference code. It does not establish frame-by-frame agreement between two running clients.

See [testing](Testing.md) for the server suite, movement controllers and resource setup.
