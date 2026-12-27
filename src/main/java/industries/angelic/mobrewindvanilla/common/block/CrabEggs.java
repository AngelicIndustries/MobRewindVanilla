package industries.angelic.mobrewindvanilla.common.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindvanilla.client.ModernAssets;
import industries.angelic.mobrewindvanilla.common.entity.EntityCrab;

/** Bits 0-1 store the number of eggs minus one. Bits 2-3 store the crack stage. */
public final class CrabEggs extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon[] shells;

    public CrabEggs() {
        super(Material.cake);
        setHardness(.5f);
        setBlockName("mobrewindvanilla.crab_eggs");
        setBlockBounds(.19f, 0, .19f, .81f, .25f, .81f);
        setTickRandomly(true);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister r) {
        shells = new IIcon[] { ModernAssets.sprite(r, "crab_egg", true),
            ModernAssets.sprite(r, "crab_egg_slightly_cracked", true),
            ModernAssets.sprite(r, "crab_egg_very_cracked", true) };
        blockIcon = shells[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return shells[Math.min(2, meta >> 2)];
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int loot) {
        return null;
    }

    public static boolean ground(Block block) {
        if (block == Blocks.sand) return true;
        if (block == Blocks.air || block == Blocks.stone || block == Blocks.grass || block == Blocks.dirt) return false;
        String name = Block.blockRegistry.getNameForObject(block);
        return name != null && name.endsWith(":mud");
    }

    public static boolean site(World w, int x, int y, int z) {
        return y > 0 && y + 1 < w.getHeight()
            && w.blockExists(x, y, z)
            && ground(w.getBlock(x, y - 1, z))
            && w.isAirBlock(x, y, z)
            && w.isAirBlock(x, y + 1, z);
    }

    @Override
    public void updateTick(World w, int x, int y, int z, Random random) {
        if (w.isRemote || w.getBlock(x, y, z) != this || !ground(w.getBlock(x, y - 1, z))) return;
        float sky = w.getCelestialAngle(1);
        if (!(sky > .65f && sky < .69f) && random.nextInt(500) != 0) return;
        int meta = w.getBlockMetadata(x, y, z);
        if (meta < 8) {
            w.setBlockMetadataWithNotify(x, y, z, meta + 4, 2);
            w.playSoundEffect(
                x + .5,
                y,
                z + .5,
                industries.angelic.mobrewindvanilla.common.Calls.mob("turtle.egg_crack"),
                .65f,
                1.2f);
            return;
        }
        if (!w.setBlockToAir(x, y, z)) return;
        for (int i = 0; i <= (meta & 3); i++) {
            EntityCrab baby = new EntityCrab(w);
            baby.setGrowingAge(-24000);
            baby.setLocationAndAngles(x + .3 + (i & 1) * .4, y, z + .3 + (i >> 1) * .4, random.nextFloat() * 360, 0);
            w.spawnEntityInWorld(baby);
        }
        w.playSoundEffect(
            x + .5,
            y,
            z + .5,
            industries.angelic.mobrewindvanilla.common.Calls.mob("turtle.egg_hatch"),
            .7f,
            1.2f);
    }

    private void trample(World w, int x, int y, int z, Entity e, int odds) {
        if (w.isRemote || !(e instanceof EntityLivingBase)
            || e instanceof EntityCrab
            || e instanceof EntityBat
            || (!(e instanceof EntityPlayer) && !w.getGameRules()
                .getGameRuleBooleanValue("mobGriefing"))
            || w.rand.nextInt(odds) != 0
            || w.getBlock(x, y, z) != this) return;
        int meta = w.getBlockMetadata(x, y, z);
        if ((meta & 3) == 0) w.setBlockToAir(x, y, z);
        else w.setBlockMetadataWithNotify(x, y, z, meta - 1, 2);
        w.playSoundEffect(
            x + .5,
            y,
            z + .5,
            industries.angelic.mobrewindvanilla.common.Calls.mob("turtle.egg_break"),
            .7f,
            1.2f);
    }

    @Override
    public void onEntityWalking(World w, int x, int y, int z, Entity e) {
        if (!e.isSneaking()) trample(w, x, y, z, e, 100);
    }

    @Override
    public void onFallenUpon(World w, int x, int y, int z, Entity e, float distance) {
        if (!(e instanceof net.minecraft.entity.monster.EntityZombie)) trample(w, x, y, z, e, 3);
    }
}
