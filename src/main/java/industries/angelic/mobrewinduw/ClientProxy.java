package industries.angelic.mobrewinduw;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobrewinduw.client.model.ModelBear;
import industries.angelic.mobrewinduw.client.model.ModelBearCub;
import industries.angelic.mobrewinduw.client.model.ModelBigCat;
import industries.angelic.mobrewinduw.client.model.ModelBigCatCub;
import industries.angelic.mobrewinduw.client.model.ModelCamel;
import industries.angelic.mobrewinduw.client.model.ModelCamelCalf;
import industries.angelic.mobrewinduw.client.model.ModelHippo;
import industries.angelic.mobrewinduw.client.model.ModelHippoCalf;
import industries.angelic.mobrewinduw.client.render.RenderNothing;
import industries.angelic.mobrewinduw.client.render.RenderUntamed;
import industries.angelic.mobrewinduw.common.entity.EntityBear;
import industries.angelic.mobrewinduw.common.entity.EntityBigCat;
import industries.angelic.mobrewinduw.common.entity.EntityCamel;
import industries.angelic.mobrewinduw.common.entity.EntityCamelSpit;
import industries.angelic.mobrewinduw.common.entity.EntityHippo;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBear.class,
            new RenderUntamed(new ModelBear(), new ModelBearCub(), 1));
        RenderingRegistry.registerEntityRenderingHandler(
            industries.angelic.mobrewinduw.common.entity.EntityBlindBear.class,
            new RenderUntamed(new ModelBear(), new ModelBearCub(), 1));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBigCat.class,
            new RenderUntamed(new ModelBigCat(), new ModelBigCatCub(), 1));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityCamel.class,
            new RenderUntamed(new ModelCamel(), new ModelCamelCalf(), 0.9F, 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityHippo.class,
            new RenderUntamed(new ModelHippo(), new ModelHippoCalf(), 1));
        RenderingRegistry.registerEntityRenderingHandler(EntityCamelSpit.class, new RenderNothing());
    }
}
