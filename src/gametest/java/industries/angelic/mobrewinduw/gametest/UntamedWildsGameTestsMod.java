package industries.angelic.mobrewinduw.gametest;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import industries.angelic.behavioral.gametest.GameTests;

/**
 * Registers the Untamed Wilds mobs' game tests with Behavioral's runner. It lives in the gametest source set, on the
 * classpath only for {@code ./gradlew runServer -PgameTests}, so it never ships.
 */
@Mod(
    modid = "mobrewinduwgametests",
    name = "Mob Rewind: Untamed Wilds game tests",
    version = "1",
    dependencies = "required-after:mobrewinduw;required-after:behavioral",
    acceptableRemoteVersions = "*")
public class UntamedWildsGameTestsMod {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameTests.register(UntamedWildsGameTests.class);
    }
}
