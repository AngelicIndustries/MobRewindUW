package industries.angelic.mobrewinduw;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.behavioral.entity.MobLocomotion;
import industries.angelic.mobrewinduw.common.entity.UWEntities;
import industries.angelic.mobrewinduw.common.item.UWItems;
import industries.angelic.mobrewinduw.config.UWConfig;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(UWConfig.class);
        } catch (ConfigException exception) {
            throw new IllegalStateException("Unable to register the Untamed Wilds configuration", exception);
        }
        MobLocomotion.protectPackage("industries.angelic.mobrewinduw.common.entity");
        UWEntities.register();
        UWItems.register();
        MobRewindUW.LOG.info("I am {} at version {}", MobRewindUW.MODNAME, Tags.VERSION);
    }

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {
        UWEntities.registerSpawns();
    }
}
