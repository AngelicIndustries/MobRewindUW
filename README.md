# Mob Rewind: Untamed Wilds

A backport of Untamed Wilds' bears, big cats, camels and hippos to Minecraft 1.7.10.

![logo](images/logo_small.png)

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/MobRewindUW/releases)
![forge](images/badges/forge.png)
[![67](images/badges/67.png)](https://67minecraft.com/mod/mob-rewind-uw)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

<!-- Not published yet
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/mob-rewind-untamed-wilds)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/mob-rewind-untamed-wilds)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/mobrewinduw/MobRewindUW)
-->

![A lion and lioness by a savanna river](images/screenshots/savanna.png)

## Features

* [8 bears, 9 big cats, 3 camels and the hippo](https://github.com/AngelicIndustries/MobRewindUW/blob/master/wiki/Home.md#mobs), each species with its own biomes, size, strength and skins.
* Mobs sleep by day or night after their species' habits, and may wake angry when you walk up to them.
* Hungry predators hunt animals weaker than they are and avoid stronger ones. Parents defend their young.
* Camels graze and spit, and hippos guard the water they rest in.
* Breed a pair of one species with its favourite food.

See the [wiki](https://github.com/AngelicIndustries/MobRewindUW/blob/master/wiki/Home.md) for habitats, drops and configuration.

## Dependencies

* [Behavioral](https://github.com/AngelicIndustries/Behavioral) [a02a994-snapshot](https://github.com/AngelicIndustries/Behavioral/releases/tag/a02a994-snapshot) [![67](images/icons/67.png)](https://67minecraft.com/mod/behavioral) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Behavioral/releases)
* [Salamander](https://github.com/AngelicIndustries/Salamander) [bc9abeb-snapshot](https://github.com/AngelicIndustries/Salamander/releases/tag/bc9abeb-snapshot) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/salamander) [![67](images/icons/67.png)](https://67minecraft.com/mod/salamander) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Salamander/releases)
* [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) [0.0.1](https://github.com/AngelicIndustries/DepEnsurer/releases/tag/0.0.1) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/DepEnsurer/releases)
* [AngelLib](https://github.com/AngelicIndustries/AngelLib) [1.0.4](https://github.com/AngelicIndustries/AngelLib/releases/tag/1.0.4) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/angellib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/angellib) [![67](images/icons/67.png)](https://67minecraft.com/mod/angellib) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/AngelLib/releases)
* [GTNHLib](https://github.com/GTNewHorizons/GTNHLib) [0.12.12](https://github.com/GTNewHorizons/GTNHLib/releases/tag/0.12.12) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/gtnhlib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/gtnhlib) [![git](images/icons/git.png)](https://github.com/GTNewHorizons/GTNHLib/releases)
* [UniMixins](https://github.com/LegacyModdingMC/UniMixins) [0.3.1](https://github.com/LegacyModdingMC/UniMixins/releases/tag/0.3.1) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/unimixins) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/unimixins/versions) [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

Use `+unimixins-all` and `+depensurer-0.0.1.jar`. Dep Ensurer downloads the original Untamed Wilds jar on first launch.
For offline installs or the CurseForge build of Dep Ensurer, see [asset setup](https://github.com/AngelicIndustries/MobRewindUW/blob/master/wiki/Home.md#how-the-assets-get-here).
[Et Futurum Requiem](https://github.com/Roadhog360/Et-Futurum-Requiem) is optional: with it, black bears eat sweet berries, pandas bamboo and sun bears honeycomb.

## Building

Run `./gradlew build` with JDK 25. See the [development notes](https://github.com/AngelicIndustries/MobRewindUW/blob/master/wiki/Home.md#development) for game tests.

## Credits

* RayTrace082 and the [Untamed Wilds](https://github.com/RayTrace082/untamedwilds) contributors for the original mobs, models, animations, textures and sounds
* [GT:NH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)

Mob Rewind: Untamed Wilds is not affiliated with or endorsed by the authors of Untamed Wilds.

## License

[GPL-3.0-only](https://github.com/AngelicIndustries/MobRewindUW/blob/master/LICENSE), as the models are converted from Untamed Wilds' GPL-3.0 code.
Untamed Wilds' textures and sounds stay under their own license. This mod reads them from the original jar and does
not redistribute them.

<br>

[![GNU GPL v3](images/license_small.png)](https://github.com/AngelicIndustries/MobRewindUW/blob/master/LICENSE)
