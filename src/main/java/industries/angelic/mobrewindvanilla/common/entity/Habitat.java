package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import industries.angelic.biomic.api.BiomicBiomeApi;
import industries.angelic.mobrewindvanilla.Content;

final class Habitat {

    static final int VANILLA_SEA = 63;
    private static final boolean BIOMIC = Loader.isModLoaded("biomic")
        && Habitat.class.getResource("/industries/angelic/biomic/api/BiomicBiomeApi.class") != null;

    private Habitat() {}

    static int seaLevel(World world) {
        if (world.provider.dimensionId == 0 && Content.seaLevel > 0) return Content.seaLevel;
        int horizon = (int) world.provider.getHorizon();
        return horizon > 0 ? horizon : VANILLA_SEA;
    }

    static BiomeGenBase biome(Entity mob) {
        int x = MathHelper.floor_double(mob.posX), z = MathHelper.floor_double(mob.posZ);
        return BIOMIC ? vertical(mob.worldObj, x, MathHelper.floor_double(mob.boundingBox.minY), z)
            : mob.worldObj.getBiomeGenForCoords(x, z);
    }

    @Optional.Method(modid = "biomic")
    private static BiomeGenBase vertical(World world, int x, int y, int z) {
        return BiomicBiomeApi.getBiome(world, x, y, z);
    }

    // Only probe as far as the spawn check or swimming goal needs.
    static int waterAbove(Entity mob, int limit) {
        int x = MathHelper.floor_double(mob.posX), y = MathHelper.floor_double(mob.posY),
            z = MathHelper.floor_double(mob.posZ);
        int depth = 0;
        while (depth < limit && mob.worldObj.getBlock(x, y + depth + 1, z)
            .getMaterial() == Material.water) depth++;
        return depth;
    }
}
