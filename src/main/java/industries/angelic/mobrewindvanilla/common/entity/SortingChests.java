package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindvanilla.MobRewindVanilla;

/** Resolve the copper tier once. Other tiers of Iron Chests share its block id. */
public final class SortingChests {

    private static Block copper;
    private static int tier;

    private SortingChests() {}

    public static void init() {
        copper = GameRegistry.findBlock("etfuturum", "copper_chest");
        if (copper == null && Loader.isModLoaded("IronChest")) {
            try {
                Class<?> type = Class.forName("cpw.mods.ironchest.IronChestType");
                Enum<?> value = (Enum<?>) type.getField("COPPER")
                    .get(null);
                if (Boolean.TRUE.equals(
                    type.getMethod("isValidForCreativeMode")
                        .invoke(value))) {
                    copper = (Block) Class.forName("cpw.mods.ironchest.IronChest")
                        .getField("ironChestBlock")
                        .get(null);
                    tier = value.ordinal();
                }
            } catch (ReflectiveOperationException | ClassCastException ex) {
                MobRewindVanilla.LOG.warn("Cannot resolve Iron Chests copper tier", ex);
            }
        }
        MobRewindVanilla.LOG.info(
            "Copper golem input {} metadata {}",
            Block.blockRegistry.getNameForObject(copper == null ? Blocks.chest : copper),
            tier);
    }

    public static boolean create(EntityCopperGolem golem, int x, int y, int z) {
        if (!golem.worldObj.setBlock(x, y, z, copper == null ? Blocks.chest : copper, tier, 3)) return false;
        if (copper == null) golem.input = new int[] { x, y, z };
        return true;
    }

    static boolean sameChest(World w, int[] a, int x, int y, int z) {
        if (a == null || a[1] != y) return false;
        int distance = Math.abs(x - a[0]) + Math.abs(z - a[2]);
        return distance == 0
            || distance == 1 && w.blockExists(a[0], y, a[2]) && w.getBlock(x, y, z) == w.getBlock(a[0], y, a[2]);
    }

    static IInventory inventory(EntityCopperGolem g, int x, int y, int z, boolean taking) {
        World w = g.worldObj;
        Block b = w.getBlock(x, y, z);
        if (copper != null && taking) {
            if (b != copper || w.getBlockMetadata(x, y, z) != tier
                || w.isSideSolid(x, y + 1, z, net.minecraftforge.common.util.ForgeDirection.DOWN)) return null;
            return w.getTileEntity(x, y, z) instanceof IInventory inv ? inv : null;
        }
        if (b != Blocks.chest && b != Blocks.trapped_chest) return null;
        if (copper == null && g.input != null && sameChest(w, g.input, x, y, z) != taking) return null;
        return ((BlockChest) b).func_149951_m(w, x, y, z);
    }

    static int[] nearest(EntityCopperGolem g, boolean taking, java.util.function.Predicate<IInventory> accepts,
        int[] skip) {
        int cx = MathHelper.floor_double(g.posX), cy = MathHelper.floor_double(g.posY),
            cz = MathHelper.floor_double(g.posZ);
        World w = g.worldObj;
        if (taking && copper == null && g.input != null && w.blockExists(g.input[0], g.input[1], g.input[2])) {
            Block b = w.getBlock(g.input[0], g.input[1], g.input[2]);
            if (b != Blocks.chest && b != Blocks.trapped_chest) g.input = null;
        }
        int[] best = null;
        double closest = Double.MAX_VALUE;
        // Only visit existing tile entities in loaded chunks, never 71,825 individual blocks.
        for (int sx = (cx - 32) >> 4; sx <= ((cx + 32) >> 4); sx++)
            for (int sz = (cz - 32) >> 4; sz <= ((cz + 32) >> 4); sz++) {
                if (!w.blockExists(sx << 4, cy, sz << 4)) continue;
                for (TileEntity tile : w.getChunkFromChunkCoords(sx, sz).chunkTileEntityMap.values()) {
                    if (!(tile instanceof IInventory) || tile.isInvalid()) continue;
                    int x = tile.xCoord, y = tile.yCoord, z = tile.zCoord;
                    if (Math.abs(x - cx) > 32 || Math.abs(z - cz) > 32
                        || Math.abs(y - cy) > 8
                        || sameChest(w, skip, x, y, z)) continue;
                    double distance = g.getDistanceSq(x + .5, y + .5, z + .5);
                    if (distance >= closest) continue;
                    IInventory inv = inventory(g, x, y, z, taking);
                    if (inv == null || !accepts.test(inv)) continue;
                    closest = distance;
                    best = new int[] { x, y, z };
                }
            }
        if (taking && copper == null && g.input == null && best != null) g.input = best.clone();
        return best;
    }
}
