package industries.angelic.mobrewinduw.common.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary.Type;

import industries.angelic.mobrewinduw.MobRewindUW;
import industries.angelic.mobrewinduw.config.UWConfig;

/** The same choices for Forge's spawn lists and the first animal in each group. */
public final class SpeciesPicker {

    private static final Map<String, List<Species>> overrides = new HashMap<>();

    private SpeciesPicker() {}

    /** Read once before registering spawns. Keep black for bears in old configs. */
    public static void loadOverrides() {
        overrides.clear();
        Map<String, Species> byName = new HashMap<>();
        for (Species[] kind : new Species[][] { EntityBear.SPECIES, EntityBigCat.SPECIES, EntityCamel.SPECIES,
            EntityHippo.SPECIES, EntityManatee.SPECIES, EntityGiantSalamander.SPECIES, EntityWildebeest.SPECIES }) {
            for (Species species : kind) if (species.rarity > 0) {
                byName.putIfAbsent(species.name, species);
                if (kind == EntityWildebeest.SPECIES) byName.put("wildebeest." + species.name, species);
            }
        }
        for (String line : UWConfig.speciesOverrides) {
            String[] pair = line.toLowerCase(Locale.ROOT)
                .split("=", 2);
            if (pair.length != 2 || pair[0].trim()
                .isEmpty()) {
                MobRewindUW.LOG.warn("Expected biome=species in speciesOverrides: {}", line);
                continue;
            }
            List<Species> choices = overrides.computeIfAbsent(pair[0].trim(), key -> new ArrayList<>());
            for (String name : pair[1].split(",")) {
                Species species = byName.get(name.trim());
                if (species == null) MobRewindUW.LOG.warn("Unknown or unavailable species '{}' in {}", name, line);
                else if (!choices.contains(species)) choices.add(species);
            }
        }
    }

    /** The natural choices, before an external spawner can force a mob into an unrelated biome. */
    public static List<Species> matching(Species[] all, BiomeGenBase biome) {
        List<Species> choices = new ArrayList<>();
        if (biome == null || all.length == 0) return choices;
        if (!overrides.isEmpty() && biome.biomeName != null) {
            List<Species> configured = overrides.get(
                biome.biomeName.trim()
                    .toLowerCase(Locale.ROOT));
            if (configured != null) {
                for (Species species : all) if (configured.contains(species)) choices.add(species);
                if (!choices.isEmpty()) return choices;
            }
        }
        for (Species species : all) if (species.rarity > 0 && species.ownsBiome(biome)) choices.add(species);
        if (!choices.isEmpty()) return choices;
        if (all[0].waters != null) {
            Habitat.Water water = Habitat.water(biome);
            for (Species species : all) if (species.rarity > 0 && species.waters.contains(water)) choices.add(species);
            return choices;
        }
        Set<Type> types = Habitat.types(biome);
        for (Species species : all) if (species.rarity > 0 && species.matches(types)) choices.add(species);
        return choices;
    }

    static int pick(Species[] all, BiomeGenBase biome, Random rand) {
        List<Species> choices = matching(all, biome);
        // An external spawner can put a mob outside all its habitats.
        if (choices.isEmpty()) {
            for (Species species : all) if (species.rarity > 0) choices.add(species);
        }
        int total = 0;
        for (Species species : choices) total += species.rarity;
        if (total == 0) return rand.nextInt(all.length);
        int roll = rand.nextInt(total);
        for (int i = 0; i < all.length; i++) {
            if (!choices.contains(all[i])) continue;
            roll -= all[i].rarity;
            if (roll < 0) return i;
        }
        return 0;
    }
}
