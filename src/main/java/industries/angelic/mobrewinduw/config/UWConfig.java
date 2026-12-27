package industries.angelic.mobrewinduw.config;

import com.gtnewhorizon.gtnhlib.config.Config;

import industries.angelic.mobrewinduw.MobRewindUW;

@Config(modid = MobRewindUW.MODID, category = "mobs", configSubDirectory = MobRewindUW.MODID)
@Config.LangKeyPattern(pattern = "%mod.config.%cat.%field")
@Config.Sync
public final class UWConfig {

    @Config.Comment("Set to zero to disable natural bear spawns.")
    @Config.DefaultInt(6)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int bearSpawnWeight = 6;

    @Config.Comment("Set to zero to disable natural blind bear spawns: in dark caves, where bears live.")
    @Config.DefaultInt(4)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int blindBearSpawnWeight = 4;

    @Config.Comment("Biome name=species,... (e.g. Misty Hills=jaguar,leopard,sun). Replaces choices per kind, keeping rarity weights. Blind bears are separate.")
    @Config.DefaultStringList({})
    @Config.RequiresMcRestart
    public static String[] speciesOverrides = {};

    @Config.Comment("Dimensions where they spawn naturally; spawn eggs work anywhere.")
    @Config.DefaultIntList({ 0 })
    public static int[] spawnDimensions = { 0 };

    @Config.Comment("Set to zero to disable natural big cat spawns.")
    @Config.DefaultInt(5)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int bigCatSpawnWeight = 5;

    @Config.Comment("Set to zero to disable natural camel spawns.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int camelSpawnWeight = 8;

    @Config.Comment("Set to zero to disable natural hippo spawns.")
    @Config.DefaultInt(6)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int hippoSpawnWeight = 6;

    @Config.Comment("Set to zero to disable natural manatee spawns.")
    @Config.DefaultInt(5)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int manateeSpawnWeight = 5;

    @Config.Comment("Set to zero to disable natural giant salamander spawns.")
    @Config.DefaultInt(4)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int giantSalamanderSpawnWeight = 4;

    @Config.Comment("Set to zero to disable natural wildebeest spawns.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int wildebeestSpawnWeight = 8;

    @Config.Comment("Mobs sleep when their species rests (by day, by night or at dusk) instead of staying awake.")
    @Config.DefaultBoolean(true)
    public static boolean sleepBehaviour = true;

    @Config.Comment("A sleeping predator wakes up and attacks what comes close, unless it sneaks.")
    @Config.DefaultBoolean(true)
    public static boolean angrySleepers = true;

    @Config.Comment("Hungry predators hunt animals and players weaker than themselves.")
    @Config.DefaultBoolean(true)
    public static boolean hunting = true;

    @Config.Comment("Hunters also go after undead mobs, and parents defend their young from them.")
    @Config.DefaultBoolean(true)
    public static boolean attackUndead = true;

    @Config.Comment("Hungry bears raid chests and other containers when mobGriefing is on: they eat the food and throw out the rest.")
    @Config.DefaultBoolean(true)
    public static boolean bearsRaidContainers = true;

    @Config.Comment("Grazers turn grass to dirt and eat tall grass and water plants when mobGriefing is on.")
    @Config.DefaultBoolean(true)
    public static boolean grazerGriefing = true;

    @Config.Comment("Chance that a mob gets a rare skin, where its species has one.")
    @Config.DefaultDouble(0.05)
    @Config.RangeDouble(min = 0, max = 1)
    public static double rareSkinChance = 0.05;
}
