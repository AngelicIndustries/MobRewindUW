package industries.angelic.mobrewinduw;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = MobRewindUW.MODID,
    version = Tags.VERSION,
    name = MobRewindUW.MODNAME,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:angellib;required-after:behavioral;required-after:salamander;"
        + "required-after:depensurer@[0.0.1,);required-after:gtnhlib@[0.11.30,)",
    customProperties = { @Mod.CustomProperty(k = "license", v = "GPL-3.0-only"),
        @Mod.CustomProperty(k = "issueTrackerUrl", v = "https://github.com/AngelicIndustries/MobRewindUW/issues"),
        @Mod.CustomProperty(k = "iconFile", v = "assets/mobrewinduw/logo.png"),
        @Mod.CustomProperty(k = "backgroundFile", v = "assets/mobrewinduw/background.png") })
public class MobRewindUW {

    public static final String MODID = "mobrewinduw";
    public static final String MODNAME = "Mob Rewind: Untamed Wilds";
    public static final String MODGROUP = "industries.angelic";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static MobRewindUW instance;

    @SidedProxy(
        clientSide = MODGROUP + "." + MODID + ".ClientProxy",
        serverSide = MODGROUP + "." + MODID + ".CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
