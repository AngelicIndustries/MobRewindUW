package industries.angelic.mobrewinduw;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.mobrewinduw.common.entity.EntityBear;
import industries.angelic.mobrewinduw.common.entity.EntityBigCat;
import industries.angelic.mobrewinduw.common.entity.EntityBlindBear;
import industries.angelic.mobrewinduw.common.entity.EntityCamel;
import industries.angelic.mobrewinduw.common.entity.EntityGiantSalamander;
import industries.angelic.mobrewinduw.common.entity.EntityHippo;
import industries.angelic.mobrewinduw.common.entity.EntityManatee;
import industries.angelic.mobrewinduw.common.entity.EntityUntamedAquatic;
import industries.angelic.mobrewinduw.common.entity.EntityWildebeest;

/** Bind Behavioral's optional spawn API once. Older snapshots keep the original spawn rules. */
public final class SpawnRules {

    private static Function<Class<?>, Predicate<EntityLiving>> overrides = type -> null;

    private SpawnRules() {}

    @SuppressWarnings("unchecked")
    public static void load() {
        try {
            Class<?> api = Class.forName("industries.angelic.behavioral.entity.NaturalSpawns");
            overrides = (Function<Class<?>, Predicate<EntityLiving>>) api
                .getMethod("configure", String.class, Class[].class, Class[].class, Class[].class)
                .invoke(
                    null,
                    "mobrewinduw",
                    new Class<?>[] { EntityBear.class, EntityBlindBear.class, EntityBigCat.class, EntityCamel.class,
                        EntityHippo.class, EntityWildebeest.class },
                    new Class<?>[] { EntityManatee.class, EntityGiantSalamander.class },
                    new Class<?>[] {});
            try {
                BiConsumer<Class<?>, BiPredicate<World, ChunkPosition>> register = (BiConsumer<Class<?>, BiPredicate<World, ChunkPosition>>) api
                    .getMethod("candidateRules")
                    .invoke(null);
                register.accept(EntityManatee.class, (w, p) -> {
                    int depth = EntityUntamedAquatic.depth(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ);
                    return depth >= 2 && depth <= 8;
                });
                register.accept(EntityGiantSalamander.class, (w, p) -> {
                    int depth = EntityUntamedAquatic.depth(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ);
                    return depth >= 1 && depth <= 4;
                });
            } catch (NoSuchMethodException older) {
                // Earlier Behavioral builds still enforce these checks on the entity.
            }
        } catch (ClassNotFoundException older) {
            // Behavioral releases predating spawn profiles.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot configure mobrewinduw natural spawning", e);
        }
    }

    public static boolean builtin(Class<?> type) {
        return overrides.apply(type) == null;
    }

    public static boolean accepts(EntityLiving mob) {
        return overrides.apply(mob.getClass())
            .test(mob);
    }

    public static void addSpawn(Class<? extends EntityLiving> type, int weight, int min, int max, EnumCreatureType kind,
        BiomeGenBase... biomes) {
        if (builtin(type)) EntityRegistry.addSpawn(type, weight, min, max, kind, biomes);
    }
}
