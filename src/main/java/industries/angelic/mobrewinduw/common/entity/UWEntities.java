package industries.angelic.mobrewinduw.common.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewinduw.MobRewindUW;
import industries.angelic.mobrewinduw.SpawnRules;
import industries.angelic.mobrewinduw.config.UWConfig;

public final class UWEntities {

    private UWEntities() {}

    public static void register() {
        String mod = MobRewindUW.MODID;
        EntityRegistry.registerModEntity(EntityBear.class, "bear", 0, MobRewindUW.instance, 80, 3, true);
        Replacements.own(mod + ".bear", EntityBear.class, EntityBear.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityBigCat.class, "big_cat", 1, MobRewindUW.instance, 80, 3, true);
        Replacements.own(mod + ".big_cat", EntityBigCat.class, EntityBigCat.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityCamel.class, "camel", 2, MobRewindUW.instance, 80, 3, true);
        Replacements.own(mod + ".camel", EntityCamel.class, EntityCamel.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityHippo.class, "hippo", 3, MobRewindUW.instance, 80, 3, true);
        Replacements.own(mod + ".hippo", EntityHippo.class, EntityHippo.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityCamelSpit.class, "camel_spit", 4, MobRewindUW.instance, 64, 10, true);
        EntityRegistry.registerModEntity(EntityBlindBear.class, "blind_bear", 5, MobRewindUW.instance, 80, 3, true);
        Replacements.own(mod + ".blind_bear", EntityBlindBear.class, EntityBear.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityManatee.class, "manatee", 6, MobRewindUW.instance, 80, 3, true);
        Replacements.own(mod + ".manatee", EntityManatee.class, EntityManatee.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityGiantSalamander.class, "giant_salamander", 7, MobRewindUW.instance, 80, 3, true);
        Replacements.own(mod + ".giant_salamander", EntityGiantSalamander.class, EntityGiantSalamander.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityWildebeest.class, "wildebeest", 8, MobRewindUW.instance, 80, 3, true);
        Replacements.own(mod + ".wildebeest", EntityWildebeest.class, EntityWildebeest.BEHAVIOR);
    }

    public static void registerSpawns() {
        SpawnRules.load();
        SpeciesPicker.loadOverrides();
        addSpawn(EntityBear.class, EntityBear.SPECIES, UWConfig.bearSpawnWeight);
        // Under the biomes bears live in; its own rule keeps it to caves.
        addSpawn(EntityBlindBear.class, EntityBear.SPECIES, UWConfig.blindBearSpawnWeight, 1);
        addSpawn(EntityBigCat.class, EntityBigCat.SPECIES, UWConfig.bigCatSpawnWeight);
        addSpawn(EntityCamel.class, EntityCamel.SPECIES, UWConfig.camelSpawnWeight);
        addSpawn(EntityHippo.class, EntityHippo.SPECIES, UWConfig.hippoSpawnWeight);
        addSpawn(EntityManatee.class, EntityManatee.SPECIES, UWConfig.manateeSpawnWeight);
        addSpawn(EntityGiantSalamander.class, EntityGiantSalamander.SPECIES, UWConfig.giantSalamanderSpawnWeight);
        addSpawn(EntityWildebeest.class, EntityWildebeest.SPECIES, UWConfig.wildebeestSpawnWeight);
    }

    /** In every biome one of its species lives in, in groups as large as its largest species'. */
    private static void addSpawn(Class<? extends EntityUntamed> type, Species[] species, int weight) {
        int group = 1;
        for (Species one : species) if (one.rarity > 0) group = Math.max(group, one.group);
        addSpawn(type, species, weight, group);
    }

    /** In every biome one of these species lives in, in groups of up to {@code group}. */
    private static void addSpawn(Class<? extends EntityUntamed> type, Species[] species, int weight, int group) {
        if (weight <= 0) return;
        List<BiomeGenBase> biomes = new ArrayList<>();
        boolean water = EntityUntamedAquatic.class.isAssignableFrom(type);
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null || !water && !land(biome)) continue;
            if (!SpeciesPicker.matching(species, biome)
                .isEmpty()) biomes.add(biome);
        }
        if (!biomes.isEmpty()) SpawnRules.addSpawn(
            type,
            weight,
            type == EntityWildebeest.class ? 2 : 1,
            group,
            water ? EnumCreatureType.waterCreature : EnumCreatureType.creature,
            biomes.toArray(new BiomeGenBase[0]));
    }

    private static boolean land(BiomeGenBase biome) {
        return !BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN)
            && !BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.BEACH)
            && !BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.RIVER);
    }
}
