package industries.angelic.mobrewindvanilla.common.block;

import net.minecraft.block.BlockButton;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindvanilla.client.ModernAssets;

public final class CopperButton extends BlockButton {

    public CopperButton() {
        super(false);
        setBlockName("mobrewindvanilla.copper_button");
        setHardness(.5f);
        setStepSound(soundTypeMetal);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icons) {
        blockIcon = ModernAssets.sprite(icons, "copper_block", true);
    }

    public boolean press(World world, int x, int y, int z) {
        if (world.isRemote || world.getBlock(x, y, z) != this || (world.getBlockMetadata(x, y, z) & 8) != 0)
            return false;
        // Vanilla's stone-button path only needs the block position; it also schedules the release.
        return super.onBlockActivated(world, x, y, z, null, 0, .5f, .5f, .5f);
    }
}
