# Mob Rewind: Untamed Wilds wiki

A backport of [Untamed Wilds](https://www.curseforge.com/minecraft/mc-mods/untamed-wilds)' bears, big cats, camels,
hippos, manatees, giant salamanders and wildebeest to Minecraft 1.7.10.

## How the assets get here

The textures and sounds come from the original jar.
[Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) downloads Untamed Wilds 4.0.4 for Forge 1.20.1 from
CurseForge on first launch, checks its hash, and serves the files listed as `depensurer.untamedwilds.include` in
`gradle.properties`.

The CurseForge build of Dep Ensurer has no downloader. For that build or an offline installation, copy
`depensurer/jars/untamedwilds-1.20.1-4.0.4.jar` from a working instance into the same folder on each client and the
server.

## Mobs

Each mob is one of its kind's species, picked from those that live in the biome where it spawns. Land animals spawn
on the biome's own ground (grass, sand, snow, ...) with light above 8. Manatees and giant salamanders spawn in water.
Built-in spawns use the Overworld unless `spawnDimensions` says otherwise.
In `external` mode the other spawner chooses the dimensions and habitats. Each spawn egg spawns the species it is
named for, wherever it is used. Size varies a little from one animal to the next. Some species have several skins
plus rare ones.
Males and females of the lion and cave lion look different.

The first animal in a group picks the species for the whole group. Biome names, temperature and rainfall help
resolve missing or conflicting Forge biome types. A hot, dry forest can count as savanna, a wet tropical forest
as jungle. Snow and cold are distinct. Snowy mountains get snow leopards, other mountains get pumas.

### Bears

| Species | Biomes | Active | Favourite food |
|---|---|---|---|
| Black bear | forest and taiga outside snow and jungle | dawn and dusk | sweet berries, else apple |
| Blind bear | dark caves under bear habitats, a mob of its own | any time | beef |
| Brown bear | taiga and mountains without snow | day | salmon |
| Cave bear | taiga and mountains without snow | dawn and dusk | potato |
| Giant panda | the only bear in biomes with bamboo in their name; one jungle bear in four | dawn and dusk | bamboo, else sugar cane |
| Polar bear | snowy | day | raw fish |
| Spectacled bear | mountains without snow | dawn and dusk | apple |
| Sun bear | jungle, in groups of up to 3 | day | honeycomb, else sugar |

Bears stand up and roar at threats, lunge forward as they pound, and hit 3 harder for a minute when badly hurt. A
hungry bear raids chests and other containers nearby: it sits at one, eats the food, drinks the potions and throws
out the rest. Drops: beef, bones and leather.

### Big cats

| Species | Biomes | Active | Favourite food |
|---|---|---|---|
| Cave lion | taiga and snow outside snowy mountains, in prides of up to 3 | day | beef |
| Jaguar | jungle | dawn and dusk | porkchop |
| Leopard | taiga, savanna, jungle | day | porkchop |
| Lion | savanna, in prides of up to 4 | day | beef |
| Marsupial lion | outback and eucalyptus biomes | night | chicken |
| Puma | mesa, forest, taiga and mountains without snow | dawn and dusk | raw rabbit, else chicken |
| Sabertooth | taiga | day | beef |
| Snow leopard | snow and taiga | night | beef |
| Tiger | jungle, taiga, the only cat in bamboo biomes | day | porkchop |

Big cats pounce on prey taller than they are and maul smaller prey. Chasing prey they can see, they leap gaps
up to about five blocks across. Down to 40% health, a cat breaks off a fight and backs away. Drops: bones and leather.

### Camels

| Species | Biomes |
|---|---|
| Bactrian camel | wasteland outside snow and swamps, salt flats |
| Dromedary | sandy, not mesa |
| Wild bactrian camel | sandy, not mesa |

Camels graze grass, take no damage from cactus and about every 20 seconds spit at the nearest player or much weaker
animal in sight, which hurts a little and makes them sick. A hurt camel fights back alone: the herd doesn't join in. They eat cactus and live in groups of up to 2. Drops: beef, bones and brown wool.

### Hippo

The common hippo lives in savannas and swamps, in groups of up to 2. It rests and naps in water, never ashore, and
comes ashore to graze. Awake or resting, it attacks anything weaker that comes into its water, other than hippos and
fish, and swims fast doing it. Its bite smashes boats into planks and sticks. It follows a fight ashore. It eats lily
pads. Drops: beef, bones and
leather.

### Manatees

| Species | Biomes |
|---|---|
| West African manatee | warm rivers, coasts, temperate and tropical seas, mangrove and hot swamps |
| Amazonian manatee | jungles and warm rivers |
| Dugong | tropical and lukewarm seas, mangrove and hot swamps |
| Steller's sea cow | cold and frozen seas |
| West Indian manatee | warm rivers, coasts, temperate and tropical seas, mangrove and hot swamps |

Manatees swim slowly and graze on lily pads from below. With Biomic they also graze on kelp and seagrass.
They flee when hurt and take damage if stranded too long. Breed them with Biomic seagrass (kelp for Steller's
sea cow), or lily pads if the plant is missing. Drops include beef, bones and leather.

### Giant salamanders

Chinese and Japanese giant salamanders and hellbenders live in mountain and forest streams and in temperate
and cold rivers. Japanese giant salamanders have three skins. They walk back to water from the bank, hunt
weaker animals in water and swallow small prey whole. After swallowing prey they wait ten minutes before
hunting again. Breed them with raw fish.

### Wildebeest

Black and blue wildebeest live in savannas in herds of two to four. They graze, wander near the oldest adult
and bolt when hurt. Calves follow adults of their own species. A herd counts for more than a lone animal
when a hungry predator picks prey. A healthy lion can hunt even a full herd. Breed them with tall grass.
They drop beef, bones and leather.

## Behaviour

* **Sleep:** land animals sleep outside their active hours, under cover if they find some nearby. A sleeping mob lies
  still and wakes when hurt or targeted.
* **Angry sleepers:** a sleeping predator may wake and attack a player who walks up to it. Sneak past.
* **Hunting:** hungry adult bears and big cats hunt weaker animals, then rest before hunting again.
  They also eat meat or other food lying on the ground.
* **Avoiding:** most animals avoid stronger animals and players. A player's strength grows with their health.
  Big cats, camels and wildebeest count nearby members of their species. Wildebeest flee even after a hit.
* **Young:** bears, big cats, camels and hippos defend their young. Wildebeest calves follow their herd.
* **Breeding:** feed two adults of one species, one male and one female, their favourite food.
* **Leads:** wild animals don't take leads.

## Configuration

`config/mobrewinduw/mobrewinduw.cfg`:

| Key | Default | What it does |
|---|---|---|
| `bearSpawnWeight`, `bigCatSpawnWeight`, `camelSpawnWeight`, `hippoSpawnWeight` | 6, 5, 8, 6 | spawn weight; 0 turns the kind off |
| `manateeSpawnWeight`, `giantSalamanderSpawnWeight`, `wildebeestSpawnWeight` | 5, 4, 8 | spawn weight, 0 turns the kind off |
| `blindBearSpawnWeight` | 4 | spawn weight of blind bears in dark caves |
| `speciesOverrides` | empty | species to pick by biome name |
| `spawnDimensions` | 0 | allowed dimensions for built-in spawning |
| `sleepBehaviour` | true | mobs sleep outside their active hours |
| `angrySleepers` | true | sleeping predators wake and attack nearby players |
| `hunting` | true | hungry predators hunt other mobs |
| `attackUndead` | true | predators also hunt undead, and parents defend their young from them |
| `bearsRaidContainers` | true | hungry bears raid containers (also needs `mobGriefing`) |
| `grazerGriefing` | true | grazing removes water plants and tall grass and turns grass to dirt (also needs `mobGriefing`) |
| `rareSkinChance` | 0.05 | chance of a rare skin, for species that have one |

### Species overrides

In the `mobs` section, list one biome per line and restart Minecraft. For example,

```
S:speciesOverrides <
    Misty Hills=jaguar,leopard,tiger,sun
    Bamboo Valley=panda
    Dry Steppe=bactrian,wild_bactrian
 >
```

Use the full biome name, ignoring case. Each kind listed replaces its usual choices, even in bamboo.
Misty Hills gets three kinds of cat and only sun bears. Camels and hippos keep their usual rules.
Repeated lines merge. Duplicates have no extra weight. The usual rarity weights apply among the listed species.
Overrides also affect which biomes get natural spawns. Spawn weights, dimension limits and spawn eggs still work
as before. Unknown species and `blind` are skipped with a warning. Blind bears have their own spawn entry.

* Bears use `black`, `brown`, `cave`, `panda`, `polar`, `spectacled`, `sun`.
* Cats use `cave_lion`, `jaguar`, `leopard`, `lion`, `marsupial_lion`, `puma`, `sabertooth`, `snow_leopard`, `tiger`.
* Camels use `bactrian`, `dromedary`, `wild_bactrian`. Hippos use `common`.
* Manatees use `african`, `amazon`, `dugong`, `steller`, `west`.
* Giant salamanders use `chinese`, `hellbender`, `japanese`.
* Wildebeest use `wildebeest.black` and `wildebeest.blue`. Plain `black` still means black bear. Plain `blue` also works.

## Spawn control

With Just Another Spawner, each kind is its own entity: `mobrewinduw.bear`, `mobrewinduw.big_cat`,
`mobrewinduw.camel`, `mobrewinduw.hippo`, `mobrewinduw.blind_bear`, `mobrewinduw.manatee`,
`mobrewinduw.giant_salamander` and `mobrewinduw.wildebeest`.

Manatees and giant salamanders count towards the water creature cap. Both need light above 8 at the water
surface or above the ice. Manatees spawn two to eight blocks below the surface. Giant salamanders spawn
one to four blocks below it, within six blocks of a bank. The same rules work at any sea level.

JAS's conditions add to the mob's own rules, so a blind bear still needs stone or earth underfoot, light below 8,
no view of the sky and at least eight blocks of ground in the 24 blocks above its feet. Other land animals need the
biome's ground and light. Hippos spawn on land and look for water nearby when they rest.

## Development

Use JDK 25.

```sh
./gradlew build
./gradlew runServer -PgameTests=untamedwilds
```

Pass `-PbehavioralJar=<path to dev jar>` to test against a local Behavioral build. The same key works in a gitignored
`local.properties`.
