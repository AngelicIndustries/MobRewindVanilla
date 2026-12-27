package industries.angelic.mobrewindvanilla.common.item;

import java.util.function.Function;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;

import industries.angelic.mobrewindvanilla.common.entity.EntityAxolotl;
import industries.angelic.mobrewindvanilla.common.entity.EntityTadpole;

public final class CreatureBucket extends ItemBucket {

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    @Override
    public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister r) {
        itemIcon = industries.angelic.mobrewindvanilla.client.ModernAssets.sprite(
            r,
            this == industries.angelic.mobrewindvanilla.Content.axolotl ? "axolotl_bucket" : "tadpole_bucket",
            false);
    }

    private final Function<World, ? extends EntityLiving> factory;

    public CreatureBucket(Function<World, ? extends EntityLiving> factory) {
        super(Blocks.water);
        this.factory = factory;
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return stack;
    }

    public static boolean capture(EntityPlayer player, EntityLiving mob, CreatureBucket bucket) {
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != Items.water_bucket || !mob.isEntityAlive()) return false;
        if (!mob.worldObj.isRemote) {
            ItemStack filled = new ItemStack(bucket);
            NBTTagCompound data = new NBTTagCompound();
            data.setFloat("Health", mob.getHealth());
            if (mob instanceof EntityAxolotl ax) {
                data.setInteger("Morph", ax.color());
                data.setInteger("Age", ax.getGrowingAge());
            }
            if (mob instanceof EntityTadpole t) data.setInteger("Growth", t.age());
            filled.setTagCompound(data);
            if (mob.hasCustomNameTag()) filled.setStackDisplayName(mob.getCustomNameTag());
            mob.playSound(
                industries.angelic.mobrewindvanilla.common.Calls
                    .item(mob instanceof EntityTadpole ? "bucket.fill_tadpole" : "bucket.fill_axolotl"),
                1,
                1);
            mob.setDead();
            player.inventory.setInventorySlotContents(player.inventory.currentItem, filled);
        }
        return true;
    }

    public boolean onItemUse(ItemStack s, EntityPlayer p, World w, int x, int y, int z, int face, float hx, float hy,
        float hz) {
        if (face < 0 || face > 5 || w.provider.isHellWorld || !w.canMineBlock(p, x, y, z)) return false;
        ForgeDirection d = ForgeDirection.getOrientation(face);
        x += d.offsetX;
        y += d.offsetY;
        z += d.offsetZ;
        if (!w.blockExists(x, y, z) || !w.canMineBlock(p, x, y, z) || !p.canPlayerEdit(x, y, z, face, s)) return false;
        boolean air = w.isAirBlock(x, y, z);
        if (!air && w.getBlock(x, y, z)
            .getMaterial() != net.minecraft.block.material.Material.water) return false;
        if (w.isRemote) return true;
        EntityLiving mob = factory.apply(w);
        mob.setLocationAndAngles(x + .5, y + .15, z + .5, p.rotationYaw, 0);
        mob.onSpawnWithEgg(null);
        mob.func_110163_bv();
        if (s.hasDisplayName()) mob.setCustomNameTag(s.getDisplayName());
        if (s.hasTagCompound()) {
            NBTTagCompound data = s.getTagCompound();
            if (data.hasKey("Health")) mob.setHealth(Math.max(1, data.getFloat("Health")));
            if (mob instanceof EntityAxolotl ax) {
                ax.color(data.getInteger("Morph"));
                ax.setGrowingAge(data.getInteger("Age"));
            }
            if (mob instanceof EntityTadpole t) t.age(data.getInteger("Growth"));
        }
        if (!w.getCollidingBoundingBoxes(mob, mob.boundingBox)
            .isEmpty()) return false;
        // ItemBucket is excluded from Forge's delayed PlaceEvent. Check the event before
        // spawning the animal so cancellation cannot leave it behind or consume the bucket.
        BlockSnapshot before = air ? BlockSnapshot.getBlockSnapshot(w, x, y, z) : null;
        if (air && !w.setBlock(x, y, z, Blocks.water, 0, 2)) return false;
        if ((air && ForgeEventFactory.onPlayerBlockPlace(p, before, d)
            .isCanceled()) || !w.spawnEntityInWorld(mob)) {
            if (air) before.restore(true, false);
            return false;
        }
        mob.playSound(
            industries.angelic.mobrewindvanilla.common.Calls
                .item(mob instanceof EntityTadpole ? "bucket.empty_tadpole" : "bucket.empty_axolotl"),
            1,
            1);
        if (air) w.notifyBlocksOfNeighborChange(x, y, z, Blocks.water);
        if (!p.capabilities.isCreativeMode)
            p.inventory.setInventorySlotContents(p.inventory.currentItem, new ItemStack(Items.bucket));
        return true;
    }
}
