package industries.angelic.mobrewindvanilla.common.entity;

import java.util.ArrayList;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.vanilla.CowBehavior;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.Efr;
import industries.angelic.mobrewindvanilla.Mooblooms;
import industries.angelic.mobrewindvanilla.SpawnRules;

public final class EntityMoobloom extends EntityCow implements IShearable {

    public static final Behavior<EntityCow> BEHAVIOR = CowBehavior.BEHAVIOR;
    private int visit;
    private String variant = "buttercup";

    public EntityMoobloom(World world) {
        super(world);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, new ItemStack(Content.buttercup));
        dataWatcher.addObject(21, -1);
    }

    public ItemStack flower() {
        return dataWatcher.getWatchableObjectItemStack(20);
    }

    public int coatColor() {
        return dataWatcher.getWatchableObjectInt(21);
    }

    private void setVariant(Mooblooms.Variant bloom) {
        variant = bloom.id;
        dataWatcher.updateObject(20, bloom.flowers(1));
        dataWatcher.updateObject(21, bloom.color);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData group) {
        if (!worldObj.isRemote) setVariant(Mooblooms.choose(Habitat.biome(this), rand));
        return super.onSpawnWithEgg(group);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("Variant", variant);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setVariant(Mooblooms.get(tag.getString("Variant")));
    }

    @Override
    public EntityMoobloom createChild(EntityAgeable partner) {
        EntityMoobloom calf = new EntityMoobloom(worldObj);
        calf.setVariant(
            Mooblooms.get(partner instanceof EntityMoobloom other && rand.nextBoolean() ? other.variant : variant));
        return calf;
    }

    public boolean blooming() {
        return isEntityAlive() && !isChild();
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        Mooblooms.Variant next = held == null ? null : Mooblooms.matching(held);
        if (next != null && !flower().isItemEqual(held)) {
            if (!worldObj.isRemote) {
                setVariant(next);
                playSound("friendsandfoes:entity.moobloom.convert", 1, 1);
            }
            return true;
        }
        if (isChild() && held != null && held.getItem() == Items.bucket) return false;
        if (held != null && held.getItem() == Items.shears && blooming()) {
            if (!worldObj.isRemote) {
                ArrayList<ItemStack> flowers = onSheared(
                    held,
                    worldObj,
                    MathHelper.floor_double(posX),
                    MathHelper.floor_double(posY),
                    MathHelper.floor_double(posZ),
                    0);
                if (!flowers.isEmpty()) {
                    held.damageItem(1, player);
                    for (ItemStack flower : flowers) entityDropItem(flower, 1);
                }
            }
            return true;
        }
        boolean milk = held != null && held.getItem() == Items.bucket;
        boolean ok = super.interact(player);
        if (ok && milk && !worldObj.isRemote)
            playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("cow.milk"), 1, 1);
        return ok;
    }

    @Override
    public boolean isShearable(ItemStack tool, IBlockAccess world, int x, int y, int z) {
        return blooming();
    }

    @Override
    public ArrayList<ItemStack> onSheared(ItemStack tool, IBlockAccess world, int x, int y, int z, int fortune) {
        ArrayList<ItemStack> flowers = new ArrayList<>();
        if (worldObj.isRemote || !blooming()) return flowers;
        EntityCow cow = new EntityCow(worldObj);
        cow.copyLocationAndAnglesFrom(this);
        cow.renderYawOffset = renderYawOffset;
        cow.rotationYawHead = rotationYawHead;
        cow.setHealth(getHealth());
        cow.setGrowingAge(getGrowingAge());
        if (hasCustomNameTag()) cow.setCustomNameTag(getCustomNameTag());
        cow.setAlwaysRenderNameTag(getAlwaysRenderNameTag());
        if (isNoDespawnRequired()) cow.func_110163_bv();
        if (!worldObj.spawnEntityInWorld(cow)) return flowers;
        if (getLeashed() && getLeashedToEntity() != null) {
            cow.setLeashedToEntity(getLeashedToEntity(), true);
            clearLeashed(true, false);
        }
        worldObj.setEntityState(this, (byte) 61);
        playSound("friendsandfoes:entity.moobloom.shear", 1, 1);
        setDead();
        flowers.add(
            Mooblooms.get(variant)
                .flowers(5));
        return flowers;
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void handleHealthUpdate(byte state) {
        if (state == 61) worldObj.spawnParticle("largeexplode", posX, posY + height * .5, posZ, 0, 0, 0);
        else super.handleHealthUpdate(state);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !blooming()) return;
        if (rand.nextInt(6000) == 0 && worldObj.getGameRules()
            .getGameRuleBooleanValue("mobGriefing")) {
            int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
                z = MathHelper.floor_double(posZ);
            Mooblooms.get(variant)
                .plant(worldObj, x, y, z, rand);
        }
        if (!Efr.bees() || ticksExisted < visit) return;
        visit = ticksExisted + 100 + rand.nextInt(40);
        EntityLiving bee = Mind.nearest(this, EntityLiving.class, 2.5, Efr::visiting);
        if (bee != null && canEntityBeSeen(bee)) {
            Efr.pollinate(bee);
            playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("bee.pollinate"), .35f, 1);
            visit += 200;
        }
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("cow.step"), .15f, 1);
    }

    @Override
    protected String getLivingSound() {
        return industries.angelic.mobrewindvanilla.common.Calls.mob("cow.ambient");
    }

    @Override
    protected String getHurtSound() {
        return industries.angelic.mobrewindvanilla.common.Calls.mob("cow.hurt");
    }

    @Override
    protected String getDeathSound() {
        return industries.angelic.mobrewindvanilla.common.Calls.mob("cow.death");
    }

    @Override
    public boolean getCanSpawnHere() {
        return SpawnRules.builtin(getClass()) ? super.getCanSpawnHere() : SpawnRules.accepts(this);
    }
}
