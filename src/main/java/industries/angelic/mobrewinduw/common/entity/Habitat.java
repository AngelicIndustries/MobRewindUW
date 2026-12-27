package industries.angelic.mobrewinduw.common.entity;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

/** Resolve overlapping or missing Forge types locally. Never change other mods' biome tags. */
final class Habitat {

    private Habitat() {}

    static EnumSet<Type> types(BiomeGenBase biome) {
        EnumSet<Type> types = EnumSet.noneOf(Type.class);
        if (biome == null) return types;
        Collections.addAll(types, BiomeDictionary.getTypesForBiome(biome));
        String name = biome.biomeName == null ? ""
            : biome.biomeName.toLowerCase(Locale.ROOT)
                .replace('_', ' ');

        boolean mountain = types.contains(Type.MOUNTAIN) || named(name, "mountain", "extreme hills", "alpine", "peak");
        boolean taiga = types.contains(Type.CONIFEROUS)
            || named(name, "taiga", "boreal", "redwood", "pine forest", "pine slopes", "timberland");
        boolean snow = types.contains(Type.SNOWY) || biome.temperature < 0.15F
            || named(name, "snow", "frozen", "tundra", "icy ", " ice ")
            || name.startsWith("ice ");
        if (snow) {
            if (mountain) return EnumSet.of(Type.SNOWY, Type.MOUNTAIN);
            return taiga ? EnumSet.of(Type.SNOWY, Type.CONIFEROUS) : EnumSet.of(Type.SNOWY);
        }

        if (types.contains(Type.MESA) || named(name, "mesa", "badlands")) return EnumSet.of(Type.MESA);
        if (named(name, "desert", "dunes", "oasis", "salt flats", "sandy ")) types.add(Type.SANDY);
        if (named(name, "wasteland", "salt flats")) types.add(Type.WASTELAND);
        if (types.contains(Type.SWAMP)) types.remove(Type.WASTELAND);
        if (types.contains(Type.SANDY) && !types.contains(Type.SAVANNA))
            return types.contains(Type.WASTELAND) ? EnumSet.of(Type.SANDY, Type.WASTELAND) : EnumSet.of(Type.SANDY);

        boolean hot = types.contains(Type.HOT) || biome.temperature > 0.85F;
        boolean wet = types.contains(Type.WET) || biome.rainfall > 0.85F;
        boolean dry = types.contains(Type.DRY) || biome.rainfall < 0.25F;
        boolean savanna = named(name, "savanna", "baobab", "acacia", "dry bush")
            || (name.contains("arid") && named(name, "wood", "arboretum", "grassland"));
        boolean jungle = named(name, "jungle", "bamboo", "tropics")
            || (name.contains("rainforest") && !taiga && !name.contains("temperate"));
        // A wet tropical forest can be tagged as savanna. Keep its hippos, but use jungle cats and bears.
        boolean tropical = hot && !taiga && !types.contains(Type.SWAMP) && !types.contains(Type.SANDY);
        boolean wooded = types.contains(Type.FOREST) || types.contains(Type.DENSE) || types.contains(Type.SAVANNA);
        boolean lush = named(name, "canopy", "overgrown", "watery", "lush ");
        if (jungle || types.contains(Type.JUNGLE) || (!savanna && tropical && (lush || wet && wooded))) {
            types.retainAll(EnumSet.of(Type.SAVANNA, Type.SWAMP));
            types.add(Type.JUNGLE);
            return types;
        }
        boolean scrub = tropical && dry
            && !types.contains(Type.WASTELAND)
            && (types.contains(Type.FOREST) || types.contains(Type.PLAINS));
        if (savanna || types.contains(Type.SAVANNA) || scrub) {
            types.retainAll(EnumSet.of(Type.SANDY, Type.WASTELAND));
            types.add(Type.SAVANNA);
            return types;
        }

        if (taiga) return EnumSet.of(Type.CONIFEROUS);
        if (mountain) types.add(Type.MOUNTAIN);
        if (named(name, "forest", "woodland", "woods")) types.add(Type.FOREST);
        return types;
    }

    enum Water {
        NONE,
        STREAM,
        RIVER,
        WARM_RIVER,
        JUNGLE,
        COAST,
        TROPICAL_SEA,
        COLD_SEA
    }

    /** Read the water tags before snow, sand or forest can mask them. */
    static Water water(BiomeGenBase biome) {
        EnumSet<Type> types = EnumSet.noneOf(Type.class);
        Collections.addAll(types, BiomeDictionary.getTypesForBiome(biome));
        String name = biome.biomeName == null ? ""
            : biome.biomeName.toLowerCase(Locale.ROOT)
                .replace('_', ' ');
        boolean cold = types.contains(Type.COLD) || types.contains(Type.SNOWY)
            || biome.temperature < 0.4F
            || named(name, "cold", "frozen", "icy", "glacial", "arctic", "snow");
        boolean warm = types.contains(Type.HOT) || biome.temperature > 0.85F
            || named(name, "warm", "tropic", "mangrove");
        boolean jungle = types.contains(Type.JUNGLE) || named(name, "jungle", "rainforest");
        if (types.contains(Type.OCEAN) || types.contains(Type.BEACH)
            || named(name, "ocean", " sea", "coast", "beach", "reef", "kelp forest")
            || name.startsWith("sea ")) {
            if (cold) return Water.COLD_SEA;
            return warm ? Water.TROPICAL_SEA : Water.COAST;
        }
        if (types.contains(Type.RIVER) || named(name, "river", "stream", "creek")) {
            if (cold) return Water.STREAM;
            if (jungle) return Water.JUNGLE;
            return warm ? Water.WARM_RIVER : Water.RIVER;
        }
        if (!cold && (name.contains("mangrove") || warm && types.contains(Type.SWAMP))) return Water.TROPICAL_SEA;
        if (!cold && jungle) return Water.JUNGLE;
        EnumSet<Type> land = types(biome);
        if (land.contains(Type.MOUNTAIN) || land.contains(Type.FOREST)
            || land.contains(Type.CONIFEROUS)
            || cold && types.contains(Type.FOREST)) return Water.STREAM;
        return Water.NONE;
    }

    private static boolean named(String name, String... words) {
        for (String word : words) if (name.contains(word)) return true;
        return false;
    }
}
