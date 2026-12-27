package industries.angelic.mobrewindvanilla.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSign;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import industries.angelic.mobrewindvanilla.Content;

/** The block ID carries the glow bit to chunk watchers, the sign packet still carries all four lines. */
public final class GlowSign extends BlockSign {

    public static final class Text extends TileEntitySign {
    }

    private static final java.util.Map<Block, GlowSign> TYPES = new java.util.IdentityHashMap<>();
    public final Block original;
    public final boolean post;
    public final String texture;

    public GlowSign(boolean post) {
        this(post, post ? Blocks.standing_sign : Blocks.wall_sign, "minecraft:textures/entity/sign.png");
    }

    public GlowSign(boolean post, Block original, String texture) {
        super(Text.class, post);
        this.original = original;
        this.post = post;
        this.texture = texture;
        TYPES.put(original, this);
        setHardness(1f);
        setStepSound(soundTypeWood);
        setBlockName("sign");
    }

    @Override
    public net.minecraft.item.Item getItemDropped(int meta, java.util.Random rand, int fortune) {
        return original.getItemDropped(meta, rand, fortune);
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    @Override
    public net.minecraft.item.Item getItem(World w, int x, int y, int z) {
        return original.getItem(w, x, y, z);
    }

    public TileEntity createNewTileEntity(World w, int meta) {
        return new Text();
    }

    public static void apply(PlayerInteractEvent e) {
        World w = e.world;
        int x = e.x, y = e.y, z = e.z;
        ItemStack held = e.entityPlayer.getHeldItem();
        if (held == null) return;
        Block old = w.getBlock(x, y, z), next;
        if (held.getItem() == Content.ink && TYPES.containsKey(old)) next = TYPES.get(old);
        else if (held.getItem() == Items.dye && held.getItemDamage() == 0 && old instanceof GlowSign sign)
            next = sign.original;
        else return;
        if (!w.canMineBlock(e.entityPlayer, x, y, z) || !e.entityPlayer.canPlayerEdit(x, y, z, e.face, held)
            || !(w.getTileEntity(x, y, z) instanceof TileEntitySign before)
            || before.func_145911_b() != null && before.func_145911_b() != e.entityPlayer) return;
        if (w.isRemote) return;
        net.minecraft.nbt.NBTTagCompound saved = new net.minecraft.nbt.NBTTagCompound();
        before.writeToNBT(saved);
        if (w.setBlock(x, y, z, next, w.getBlockMetadata(x, y, z), 2)
            && w.getTileEntity(x, y, z) instanceof TileEntitySign after) {
            // The server retains the original writer. Loading the text also closes editing on both sides.
            after.readFromNBT(saved);
            after.markDirty();
            w.markBlockForUpdate(x, y, z);
            Content.consume(e.entityPlayer);
            e.setCanceled(true);
        }
    }
}
