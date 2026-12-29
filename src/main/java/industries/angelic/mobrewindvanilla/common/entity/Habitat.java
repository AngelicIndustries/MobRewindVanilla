package industries.angelic.mobrewindvanilla.common.entity;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import industries.angelic.biomic.api.BiomicBiomeApi;
import industries.angelic.mobrewindvanilla.Content;

public final class Habitat {

    static final int VANILLA_SEA = 63;
    private static final boolean BIOMIC = Loader.isModLoaded("biomic")
        && Habitat.class.getResource("/industries/angelic/biomic/api/BiomicBiomeApi.class") != null;

    private Habitat() {}

    public static void candidate(Class<?> type, BiConsumer<Class<?>, BiPredicate<World, ChunkPosition>> register) {
        if (type == EntityGlowSquid.class)
            register.accept(type, (w, p) -> seaLevel(w) - p.chunkPosY >= VANILLA_SEA - Content.squidCeiling);
        if (type == EntityAxolotl.class) register.accept(type, (w, p) -> p.chunkPosY < seaLevel(w));
        if (type == EntityVex.class) register.accept(type, (w, p) -> p.chunkPosY < seaLevel(w) - 25);
        if (type == EntityDrowned.class) register.accept(
            type,
            (w, p) -> waterAbove(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ, 5) == 5 || BiomeDictionary
                .isBiomeOfType(biome(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ), BiomeDictionary.Type.RIVER));
    }

    static int seaLevel(World world) {
        if (world.provider.dimensionId == 0 && Content.seaLevel > 0) return Content.seaLevel;
        int horizon = (int) world.provider.getHorizon();
        return horizon > 0 ? horizon : VANILLA_SEA;
    }

    static BiomeGenBase biome(Entity mob) {
        int x = MathHelper.floor_double(mob.posX), z = MathHelper.floor_double(mob.posZ);
        return biome(mob.worldObj, x, MathHelper.floor_double(mob.boundingBox.minY), z);
    }

    private static BiomeGenBase biome(World world, int x, int y, int z) {
        return BIOMIC ? vertical(world, x, y, z) : world.getBiomeGenForCoords(x, z);
    }

    @Optional.Method(modid = "biomic")
    private static BiomeGenBase vertical(World world, int x, int y, int z) {
        return BiomicBiomeApi.getBiome(world, x, y, z);
    }

    // Only probe as far as the spawn check or swimming goal needs.
    static int waterAbove(Entity mob, int limit) {
        int x = MathHelper.floor_double(mob.posX), y = MathHelper.floor_double(mob.posY),
            z = MathHelper.floor_double(mob.posZ);
        return waterAbove(mob.worldObj, x, y, z, limit);
    }

    private static int waterAbove(World world, int x, int y, int z, int limit) {
        int depth = 0;
        while (depth < limit && world.getBlock(x, y + depth + 1, z)
            .getMaterial() == Material.water) depth++;
        return depth;
    }
}
