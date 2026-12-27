# Mob Rewind: Vanilla

Bring 17 mobs from newer Minecraft versions and the mob votes to Forge 1.7.10.

![Mob Rewind: Vanilla](images/logo_small.png)

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/MobRewindVanilla/releases)
![forge](images/badges/forge.png)
[![67](images/badges/67.png)](https://67minecraft.com/mod/mob-rewind-vanilla)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/mobrewindvanilla/MobRewindVanilla)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

<!-- Not published yet
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/mob-rewind-vanilla)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/mob-rewind-vanilla)
-->

![A Moobloom and a goat in a field of flowers](images/screenshots/pasture.png)

## Features

* Raise tadpoles in three climates and lead the grown frogs to small magma cubes for froglights.
* Find glow squid in dark pools. Use glow ink on signs and item frames.
* Carry an axolotl in a bucket, tame a parrot or lead a llama caravan.
* Grow flowers with a Moobloom, hatch crab eggs on the beach and collect goat horns.
* Give an Allay a sample to collect matching items. Copper Golems sort items into nearby chests.
* Trade with a Wandering Trader and meet its pair of Trader Llamas.
* Face Drowned, Frostbites and Parched. Wild Vexes are disabled by default.

See the [screenshots](wiki/Gallery.md) and [field guide](wiki/Home.md) for all 17 mobs, recipes and configuration.

## Dependencies

* [Behavioral](https://github.com/AngelicIndustries/Behavioral) a26d6e9-snapshot [![67](images/icons/67.png)](https://67minecraft.com/mod/behavioral) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Behavioral/releases)
* [ModularUI2](https://github.com/GTNewHorizons/ModularUI2/releases) 2.4.4 or newer
* [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) 0.0.1 or newer [![67](images/icons/67.png)](https://67minecraft.com/mod/dep-ensurer) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/DepEnsurer/releases)
* [UniMixins](https://github.com/LegacyModdingMC/UniMixins) 0.3.1, all-in-one jar [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

Install all four on the server and each client. The other Mob Rewind mods, Et Futurum Requiem, Iron Chests, Nimble Spiders and Uralte Zauber are optional.

Clients require [Friends&Foes 5.0.9 for Forge 1.20.1](https://www.curseforge.com/minecraft/mc-mods/friends-and-foes-forge/files/10449815) as a resource source. Dep Ensurer handles the jar at startup. Its CurseForge build expects the launcher or player to supply it. MCLib's Asset Director loads Minecraft 26.1.2 textures and 26.4.1 sound effects on the client. See [resource setup and limitations](wiki/Testing.md).

## Building

Run `./gradlew build` with JDK 25. See [development](wiki/Testing.md) for game tests.

## Credits

* Mojang Studios for Minecraft.
* Ewan Howell for CEM Template Loader model templates.
* [MCLib](https://github.com/makamys/MCLib) by makamys for Asset Director.
* [Friends&Foes](https://github.com/Faboslav/friends-and-foes) by Faboslav and contributors for the mob vote resources.
* [GTNH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)

## License

[GNU LGPL v3](LICENSE)

[![GNU LGPL v3](images/license_small.png)](LICENSE)
