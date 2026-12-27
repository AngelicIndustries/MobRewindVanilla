package industries.angelic.mobrewindvanilla.common.block;

import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public final class Froglight extends BlockRotatedPillar {

    private final String id;

    public Froglight(String id) {
        super(Material.rock);
        this.id = id;
        setBlockName("mobrewindvanilla." + id);
        setHardness(.3f);
        setLightLevel(1f);
        setCreativeTab(CreativeTabs.tabBlock);
    }

    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister r) {
        blockIcon = industries.angelic.mobrewindvanilla.client.ModernAssets.sprite(r, id + "_side", true);
        field_150164_N = industries.angelic.mobrewindvanilla.client.ModernAssets.sprite(r, id + "_top", true);
    }

    @SideOnly(Side.CLIENT)
    protected IIcon getSideIcon(int meta) {
        return blockIcon;
    }

    public int damageDropped(int meta) {
        return 0;
    }
}
