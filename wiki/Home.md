# Mob Rewind: Untamed Wilds wiki

A backport of [Untamed Wilds](https://www.curseforge.com/minecraft/mc-mods/untamed-wilds)' bears, big cats, camels and
hippos to Minecraft 1.7.10.

## How the assets get here

The textures and sounds come from the original jar.
[Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) downloads Untamed Wilds 4.0.4 for Forge 1.20.1 from
CurseForge on first launch, checks its hash, and serves the files listed as `depensurer.untamedwilds.include` in
`gradle.properties`.

The CurseForge build of Dep Ensurer has no downloader. For that build or an offline installation, copy
`depensurer/jars/untamedwilds-1.20.1-4.0.4.jar` from a working instance into the same folder on each client and the
server.

## Mobs

Each mob is one of its kind's species, picked from those that live in the biome where it spawns. They spawn on the
biome's own ground (grass, sand, snow, ...) in daylight or light above 8, in the Overworld only unless
`spawnDimensions` says otherwise. Each spawn egg spawns the species it is named for, wherever it is used. Size varies a little from one animal to the next, and some species have several skins plus rare ones.
Males and females of the lion and cave lion look different.

### Bears

| Species | Biomes | Active | Favourite food |
|---|---|---|---|
| Black bear | forest, coniferous, not jungle | dawn and dusk | sweet berries, else apple |
| Blind bear | caves below y 53, in the dark, wherever bears live; a mob of its own | any time | beef |
| Brown bear | coniferous, mountain | day | salmon |
| Cave bear | coniferous, mountain | dawn and dusk | potato |
| Giant panda | the only bear in biomes with bamboo in their name; one jungle bear in four | dawn and dusk | bamboo, else sugar cane |
| Polar bear | snowy | day | raw fish |
| Spectacled bear | mountain | dawn and dusk | apple |
| Sun bear | jungle, in groups of up to 3 | day | honeycomb, else sugar |

Bears stand up and roar at threats, lunge forward as they pound, and hit 3 harder for a minute when badly hurt. A
hungry bear raids chests and other containers nearby: it sits at one, eats the food, drinks the potions and throws
out the rest. Drops: beef, bones and leather.

### Big cats

| Species | Biomes | Active | Favourite food |
|---|---|---|---|
| Cave lion | coniferous, snowy, in prides of up to 3 | day | beef |
| Jaguar | jungle | dawn and dusk | porkchop |
| Leopard | coniferous, savanna | day | porkchop |
| Lion | savanna, in prides of up to 4 | day | beef |
| Marsupial lion | jungle | night | chicken |
| Puma | mesa, forest, coniferous | dawn and dusk | raw rabbit, else chicken |
| Sabertooth | coniferous | day | beef |
| Snow leopard | snowy, coniferous, mountain | night | beef |
| Tiger | jungle, coniferous | day | porkchop |

Big cats pounce on prey taller than they are and maul smaller prey. Chasing prey they can see, they leap gaps
up to about five blocks across. Down to 40% health, a cat breaks off a fight and backs away. Drops: bones and leather.

### Camels

| Species | Biomes |
|---|---|
| Bactrian camel | wasteland |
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

## Behaviour

* **Sleep:** each species sleeps outside its active hours, under cover if it finds some nearby. A sleeping mob lies
  still and wakes when hurt or targeted.
* **Angry sleepers:** a sleeping predator may wake and attack a player who walks up to it. Sneak past.
* **Hunting:** a hungry adult hunts animals weaker than itself, then rests for a while before it hunts again. It also
  eats meat or other food items lying on the ground.
* **Avoiding:** every mob keeps away from animals and players stronger than itself, and a player's strength grows with
  their health. Big cats and camels count the others of their species nearby: a pride or herd is stronger than one.
  A mob that was just hurt fights back instead of fleeing.
* **Young:** parents attack whatever comes close to their young.
* **Breeding:** feed two adults of one species, one male and one female, their favourite food. Young follow an adult
  of their own species.
* **Leads:** wild animals don't take leads.

## Configuration

`config/mobrewinduw/mobrewinduw.cfg`:

| Key | Default | What it does |
|---|---|---|
| `bearSpawnWeight`, `bigCatSpawnWeight`, `camelSpawnWeight`, `hippoSpawnWeight` | 6, 5, 8, 6 | spawn weight; 0 turns the kind off |
| `blindBearSpawnWeight` | 4 | spawn weight of blind bears, in caves below y 53 |
| `spawnDimensions` | 0 | dimensions where they spawn naturally |
| `sleepBehaviour` | true | mobs sleep outside their active hours |
| `angrySleepers` | true | sleeping predators wake and attack nearby players |
| `hunting` | true | hungry predators hunt other mobs |
| `attackUndead` | true | predators also hunt undead, and parents defend their young from them |
| `bearsRaidContainers` | true | hungry bears raid containers (also needs `mobGriefing`) |
| `grazerGriefing` | true | grazing eats tall grass and turns grass to dirt (also needs `mobGriefing`) |
| `rareSkinChance` | 0.05 | chance of a rare skin, for species that have one |

## Spawn control

With Just Another Spawner, each kind is its own entity: `mobrewinduw.bear`, `mobrewinduw.big_cat`,
`mobrewinduw.camel`, `mobrewinduw.hippo` and `mobrewinduw.blind_bear`. JAS's conditions add to the mob's own rules, so
a blind bear still needs a dark cave below y 53, and the others the biome's ground and light.

## Development

Use JDK 25.

```sh
./gradlew build
./gradlew runServer -PgameTests=untamedwilds
```

Pass `-PbehavioralJar=<path to dev jar>` to test against a local Behavioral build. The same key works in a gitignored
`local.properties`.
