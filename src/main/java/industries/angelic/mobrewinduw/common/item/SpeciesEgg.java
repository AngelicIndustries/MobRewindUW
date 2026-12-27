package industries.angelic.mobrewinduw.common.item;

import java.util.List;
import java.util.function.Function;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.mobrewinduw.MobRewindUW;
import industries.angelic.mobrewinduw.common.entity.EntityUntamed;
import industries.angelic.mobrewinduw.common.entity.Species;

/**
 * A spawn egg for one kind of mob, with a subtype per species: damage {@code n} spawns species {@code n}, whatever the
 * biome. Each is named {@code item.spawn_egg_<kind>.<species>}, or {@code item.spawn_egg_<kind>} for a kind of one
 * species.
 */
final class SpeciesEgg extends ItemMobSpawnEgg {

    private final Species[] species;
    /**
     * The species the egg being used spawns; set around {@link #spawn}, which runs on the server thread only, and
     * static so a kind's factory can choose a mob for it, as the bear's for the blind bear.
     */
    static int asked;

    SpeciesEgg(String name, int primary, int secondary, Function<World, ? extends EntityLiving> factory,
        Species[] species) {
        super(MobRewindUW.MODID, name, primary, secondary, factory, () -> true);
        this.species = species;
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    public boolean spawn(World world, ItemStack stack, double x, double y, double z) {
        asked = variant(stack);
        EntityUntamed.spawningFromEgg = true;
        try {
            return super.spawn(world, stack, x, y, z);
        } finally {
            EntityUntamed.spawningFromEgg = false;
        }
    }

    @Override
    protected void onSpawn(EntityLiving entity) {
        if (entity instanceof EntityUntamed) ((EntityUntamed) entity).becomeSpecies(asked);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        String base = super.getUnlocalizedName(stack);
        return species.length > 1 ? base + "." + species[variant(stack)].name : base;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubItems(Item item, CreativeTabs tab, List items) {
        for (int i = 0; i < species.length; i++) items.add(new ItemStack(item, 1, i));
    }

    /** The species a stack spawns; a damage past the last, as from a command, is the last. */
    private int variant(ItemStack stack) {
        return Math.max(0, Math.min(stack.getItemDamage(), species.length - 1));
    }
}
