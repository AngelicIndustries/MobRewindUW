package industries.angelic.mobrewinduw.client.render;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import industries.angelic.mobrewinduw.common.entity.EntityUntamed;

/** Untamed Wilds' renderers: an adult model and a young one, scaled to the mob's size. */
public final class RenderUntamed extends RenderLiving {

    private final ModelBase adult, young;
    private final float shadow, youngScale;

    public RenderUntamed(ModelBase adult, ModelBase young, float shadow) {
        this(adult, young, shadow, 1);
    }

    /** {@code youngScale}: the young model drawn this much smaller, as the camel's calf. */
    public RenderUntamed(ModelBase adult, ModelBase young, float shadow, float youngScale) {
        super(adult, shadow);
        this.adult = adult;
        this.young = young;
        this.shadow = shadow;
        this.youngScale = youngScale;
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        mainModel = entity.isChild() ? young : adult;
        shadowSize = shadow * ((EntityUntamed) entity).getMobSize();
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        float size = ((EntityUntamed) entity).getMobSize() * (entity.isChild() ? youngScale : 1);
        GL11.glScalef(size, size, size);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityUntamed) entity).getTexture();
    }
}
