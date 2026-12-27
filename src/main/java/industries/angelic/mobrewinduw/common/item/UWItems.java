package industries.angelic.mobrewinduw.common.item;

import net.minecraft.item.Item;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.mobrewinduw.common.entity.EntityBear;
import industries.angelic.mobrewinduw.common.entity.EntityBigCat;
import industries.angelic.mobrewinduw.common.entity.EntityBlindBear;
import industries.angelic.mobrewinduw.common.entity.EntityCamel;
import industries.angelic.mobrewinduw.common.entity.EntityHippo;

public final class UWItems {

    public static final Item BEAR_SPAWN_EGG = new SpeciesEgg(
        "bear",
        0x20130B,
        0x564C45,
        world -> SpeciesEgg.asked == EntityBlindBear.VARIANT ? new EntityBlindBear(world) : new EntityBear(world),
        EntityBear.SPECIES);
    public static final Item BIG_CAT_SPAWN_EGG = new SpeciesEgg(
        "big_cat",
        0xC59F45,
        0x383121,
        EntityBigCat::new,
        EntityBigCat.SPECIES);
    public static final Item CAMEL_SPAWN_EGG = new SpeciesEgg(
        "camel",
        0xE0B989,
        0x976B3D,
        EntityCamel::new,
        EntityCamel.SPECIES);
    public static final Item HIPPO_SPAWN_EGG = new SpeciesEgg(
        "hippo",
        0x463A31,
        0x956761,
        EntityHippo::new,
        EntityHippo.SPECIES);

    private UWItems() {}

    public static void register() {
        for (Item egg : new Item[] { BEAR_SPAWN_EGG, BIG_CAT_SPAWN_EGG, CAMEL_SPAWN_EGG, HIPPO_SPAWN_EGG }) {
            GameRegistry.registerItem(
                egg,
                egg.getUnlocalizedName()
                    .substring(5));
            ((ItemMobSpawnEgg) egg).registerDispenserBehavior();
        }
    }
}
