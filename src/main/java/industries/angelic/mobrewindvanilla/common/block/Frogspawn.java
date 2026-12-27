package industries.angelic.mobrewindvanilla.common.block;

import java.util.Random;

import net.minecraft.block.BlockLilyPad;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.common.entity.EntityTadpole;

public final class Frogspawn extends BlockLilyPad {

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    @Override
    public void registerBlockIcons(net.minecraft.client.renderer.texture.IIconRegister r) {
        blockIcon = industries.angelic.mobrewindvanilla.client.ModernAssets.sprite(r, "frogspawn", true);
    }

    public Frogspawn() {
        setBlockName("mobrewindvanilla.frogspawn");
        setBlockTextureName(Content.PREFIX + "frogspawn");
        setCreativeTab(null);
        setHardness(0);
        setStepSound(industries.angelic.mobrewindvanilla.common.Calls.blockSounds("frogspawn"));
        setTickRandomly(false);
    }

    public static boolean site(World w, int x, int y, int z) {
        return w.blockExists(x, y, z) && w.getBlock(x, y - 1, z)
            .getMaterial() == net.minecraft.block.material.Material.water
            && w.getBlockMetadata(x, y - 1, z) == 0
            && w.isAirBlock(x, y, z);
    }

    public boolean canBlockStay(World w, int x, int y, int z) {
        return w.getBlock(x, y - 1, z)
            .getMaterial() == net.minecraft.block.material.Material.water && w.getBlockMetadata(x, y - 1, z) == 0;
    }

    public Item getItemDropped(int m, Random r, int fortune) {
        return null;
    }

    public AxisAlignedBB getCollisionBoundingBoxFromPool(World w, int x, int y, int z) {
        return null;
    }

    public int colorMultiplier(IBlockAccess w, int x, int y, int z) {
        return 0xffffff;
    }

    public void onBlockAdded(World w, int x, int y, int z) {
        if (!w.isRemote) w.scheduleBlockUpdate(x, y, z, this, 3600 + w.rand.nextInt(8400));
    }

    public void updateTick(World w, int x, int y, int z, Random r) {
        if (w.isRemote || w.getBlock(x, y, z) != this) return;
        boolean wet = canBlockStay(w, x, y, z);
        if (!w.setBlockToAir(x, y, z) || !wet) return;
        w.playSoundEffect(
            x + .5,
            y,
            z + .5,
            industries.angelic.mobrewindvanilla.common.Calls.SOUNDS + ":block.frogspawn.hatch",
            1,
            1);
        for (int n = 2 + r.nextInt(4); n > 0; n--) {
            EntityTadpole baby = new EntityTadpole(w);
            baby.setLocationAndAngles(
                x + .25 + r.nextFloat() * .5,
                y - .55,
                z + .25 + r.nextFloat() * .5,
                r.nextInt(360),
                0);
            w.spawnEntityInWorld(baby);
        }
    }
}
