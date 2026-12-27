package industries.angelic.mobrewindvanilla.common.block;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.Efr;
import industries.angelic.mobrewindvanilla.common.Calls;
import industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem;

/** Metadata stores oxidation and wax. The tile keeps the orientation, pose and custom name. */
public final class CopperStatue extends BlockContainer {

    public static final CopperStatue BLOCK = new CopperStatue();

    public static void register() {
        GameRegistry.registerBlock(BLOCK, StatueItem.class, "copper_golem_statue");
        GameRegistry.registerTileEntity(Statue.class, Content.PREFIX + "copper_golem_statue");
    }

    private CopperStatue() {
        super(Material.iron);
        setBlockName("mobrewindvanilla.copper_golem_statue");
        setHardness(3);
        setResistance(6);
        setHarvestLevel("pickaxe", 1);
        setStepSound(Calls.blockSounds("copper_golem_statue"));
        setBlockBounds(.1875f, 0, .1875f, .8125f, .875f, .8125f);
        setTickRandomly(true);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.tabDecorations);
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void registerBlockIcons(net.minecraft.client.renderer.texture.IIconRegister icons) {
        blockIcon = industries.angelic.mobrewindvanilla.client.ModernAssets.sprite(icons, "copper_block", true);
    }

    public boolean isOpaqueCube() {
        return false;
    }

    public boolean renderAsNormalBlock() {
        return false;
    }

    public int getRenderType() {
        return -1;
    }

    public TileEntity createNewTileEntity(World w, int meta) {
        return new Statue();
    }

    public boolean hasComparatorInputOverride() {
        return true;
    }

    public int getComparatorInputOverride(World w, int x, int y, int z, int side) {
        return w.getTileEntity(x, y, z) instanceof Statue s ? s.pose + 1 : 0;
    }

    public static boolean place(EntityCopperGolem golem) {
        World w = golem.worldObj;
        int x = MathHelper.floor_double(golem.posX), y = MathHelper.floor_double(golem.posY),
            z = MathHelper.floor_double(golem.posZ);
        if (w.isRemote || !w.isAirBlock(x, y, z)
            || !w.getGameRules()
                .getGameRuleBooleanValue("mobGriefing"))
            return false;
        if (!w.setBlock(x, y, z, BLOCK, 3, 3)) return false;
        if (!(w.getTileEntity(x, y, z) instanceof Statue s)) {
            if (w.getBlock(x, y, z) == BLOCK) w.setBlockToAir(x, y, z);
            return false;
        }
        s.facing = direction(golem.rotationYaw);
        s.name = golem.getCustomNameTag();
        s.pose = w.rand.nextInt(4);
        s.changed();
        golem.playSound(Calls.mob("copper_golem_become_statue"), 1, 1);
        return true;
    }

    private static int direction(float yaw) {
        return MathHelper.floor_double(yaw / 90 + .5) & 3;
    }

    public void updateTick(World w, int x, int y, int z, Random random) {
        int meta = w.getBlockMetadata(x, y, z);
        if (w.isRemote || meta >= 3 || random.nextFloat() >= .05689f) return;
        // Modern weathering counts unwaxed copper within a Manhattan distance of four.
        int older = 0, peers = 0;
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            int height = 4 - Math.abs(dx) - Math.abs(dz);
            for (int dy = -height; dy <= height; dy++) {
                if (dx == 0 && dy == 0 && dz == 0 || !w.blockExists(x + dx, y + dy, z + dz)) continue;
                net.minecraft.block.Block other = w.getBlock(x + dx, y + dy, z + dz);
                if (other != this && other != Efr.copperBlock) continue;
                int stage = w.getBlockMetadata(x + dx, y + dy, z + dz);
                if (stage >= 4) continue;
                if (stage < meta) return;
                if (stage == meta) peers++;
                else older++;
            }
        }
        float factor = (older + 1f) / (older + peers + 1f);
        if (random.nextFloat() < factor * factor * (meta == 0 ? .75f : 1))
            w.setBlockMetadataWithNotify(x, y, z, meta + 1, 3);
    }

    public boolean onBlockActivated(World w, int x, int y, int z, EntityPlayer p, int face, float a, float b, float c) {
        if (!(w.getTileEntity(x, y, z) instanceof Statue s)) return false;
        ItemStack held = p.getHeldItem();
        if (!p.canPlayerEdit(x, y, z, face, held) || !w.canMineBlock(p, x, y, z)) return false;
        if (w.isRemote) return true;
        int meta = w.getBlockMetadata(x, y, z);
        if (held != null && held.getItem() instanceof ItemAxe) {
            if (meta == 0) {
                EntityCopperGolem g = new EntityCopperGolem(w);
                g.setLocationAndAngles(x + .5, y, z + .5, 90 * s.facing, 0);
                g.rotationYawHead = g.renderYawOffset = g.rotationYaw;
                if (!s.name.isEmpty()) g.setCustomNameTag(s.name);
                if (!w.isAirBlock(x, y + 1, z) || !w.spawnEntityInWorld(g)) return true;
                if (!w.setBlockToAir(x, y, z)) {
                    g.setDead();
                    return true;
                }
                g.playSound(Calls.mob("copper_golem.spawn"), 1, 1);
            } else {
                if (!w.setBlockMetadataWithNotify(x, y, z, meta >= 4 ? meta - 4 : meta - 1, 3)) return true;
                w.playSoundEffect(x + .5, y + .5, z + .5, Calls.item(meta >= 4 ? "axe.wax_off" : "axe.scrape"), 1, 1);
            }
            held.damageItem(1, p);
        } else if (held != null && held.getItem() == Efr.honeycomb && meta < 4) {
            if (w.setBlockMetadataWithNotify(x, y, z, meta + 4, 3)) {
                Content.consume(p);
                w.playSoundEffect(x + .5, y + .5, z + .5, Calls.item("honeycomb.wax_on"), 1, 1);
            }
        } else {
            s.pose = (s.pose + 1) & 3;
            s.changed();
            w.playSoundEffect(x + .5, y + .5, z + .5, Calls.mob("copper_golem_become_statue"), 1, 1);
        }
        return true;
    }

    public void onBlockPlacedBy(World w, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        if (w.getTileEntity(x, y, z) instanceof Statue s) {
            s.facing = (direction(player.rotationYaw) + 2) & 3;
            s.name = stack.hasDisplayName() ? stack.getDisplayName() : "";
            s.pose = stack.hasTagCompound() ? stack.getTagCompound()
                .getInteger("Pose") & 3 : 0;
            s.changed();
        }
    }

    public boolean removedByPlayer(World w, EntityPlayer p, int x, int y, int z, boolean harvest) {
        return harvest || super.removedByPlayer(w, p, x, y, z, false);
    }

    public void harvestBlock(World w, EntityPlayer p, int x, int y, int z, int meta) {
        super.harvestBlock(w, p, x, y, z, meta);
        if (w.getBlock(x, y, z) == this) w.setBlockToAir(x, y, z);
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void getSubBlocks(net.minecraft.item.Item item, net.minecraft.creativetab.CreativeTabs tab,
        java.util.List<ItemStack> items) {
        for (int i = 0; i < 8; i++) items.add(new ItemStack(item, 1, i));
    }

    @Override
    public ItemStack getPickBlock(net.minecraft.util.MovingObjectPosition hit, World w, int x, int y, int z,
        EntityPlayer player) {
        return getDrops(w, x, y, z, w.getBlockMetadata(x, y, z), 0).get(0);
    }

    public ArrayList<ItemStack> getDrops(World w, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        ItemStack item = new ItemStack(this, 1, meta & 7);
        if (w.getTileEntity(x, y, z) instanceof Statue s) {
            if (s.pose != 0) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setInteger("Pose", s.pose);
                item.setTagCompound(tag);
            }
            if (!s.name.isEmpty()) item.setStackDisplayName(s.name);
        }
        drops.add(item);
        return drops;
    }

    public static final class StatueItem extends ItemBlock {

        public StatueItem(net.minecraft.block.Block block) {
            super(block);
            setHasSubtypes(true);
        }

        public int getMetadata(int damage) {
            return damage & 7;
        }

        public String getUnlocalizedName(ItemStack s) {
            return super.getUnlocalizedName(s) + "." + (s.getItemDamage() & 7);
        }
    }

    public static final class Statue extends TileEntity {

        public int facing, pose;
        private String name = "";

        public boolean canUpdate() {
            return false;
        }

        void changed() {
            markDirty();
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
            worldObj.func_147453_f(xCoord, yCoord, zCoord, BLOCK);
        }

        public void writeToNBT(NBTTagCompound n) {
            super.writeToNBT(n);
            n.setInteger("Pose", pose);
            n.setInteger("Facing", facing);
            n.setString("CustomName", name);
        }

        public void readFromNBT(NBTTagCompound n) {
            super.readFromNBT(n);
            pose = n.getInteger("Pose") & 3;
            facing = n.getInteger("Facing") & 3;
            name = n.getString("CustomName");
        }

        public Packet getDescriptionPacket() {
            NBTTagCompound n = new NBTTagCompound();
            writeToNBT(n);
            return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, n);
        }

        public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
            readFromNBT(packet.func_148857_g());
        }
    }
}
