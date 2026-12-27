package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.DolphinMotor;
import industries.angelic.behavioral.entity.SwitchMotor;
import industries.angelic.mobrewindvanilla.common.Calls;

public final class EntityDrowned extends Undead {

    public static final Behavior<EntityDrowned> BEHAVIOR = Undead.<EntityDrowned>hunter(Mind.SHORE, null)
        .motor(
            SwitchMotor.steering(EntityDrowned::isInWater, DolphinMotor.of(DolphinMotor.Profile.sinking(1.2f, 1, 20))))
        .build();

    // Count natural spawns against the group used by the biome entry.
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.waterCreature : super.isCreatureType(type, false);
    }

    public EntityDrowned(World w) {
        super(w);
        stepHeight = 1;
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.followRange).setBaseValue(35);
        setSize(.6f, 1.95f);
    }

    void inheritEquipment(net.minecraft.nbt.NBTTagCompound saved) {
        net.minecraft.nbt.NBTTagList equipment = saved.getTagList("Equipment", 10),
            chances = saved.getTagList("DropChances", 5);
        for (int i = 0; i < 5 && i < equipment.tagCount(); i++) {
            setCurrentItemOrArmor(i, net.minecraft.item.ItemStack.loadItemStackFromNBT(equipment.getCompoundTagAt(i)));
            if (i < chances.tagCount()) equipmentDropChances[i] = chances.func_150308_e(i);
        }
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, (byte) 0);
    }

    @Override
    public boolean isChild() {
        return dataWatcher.getWatchableObjectByte(20) != 0;
    }

    private static final net.minecraft.entity.ai.attributes.AttributeModifier BABY = new net.minecraft.entity.ai.attributes.AttributeModifier(
        java.util.UUID.fromString("bd26ac23-dc62-4655-b179-6c542aab1701"),
        "Baby speed boost",
        .5,
        1).setSaved(false);

    @Override
    public void func_145781_i(int id) {
        super.func_145781_i(id);
        if (id == 20 && worldObj.isRemote) setSize(isChild() ? .3f : .6f, isChild() ? .975f : 1.95f);
    }

    void young(boolean child) {
        dataWatcher.updateObject(20, (byte) (child ? 1 : 0));
        net.minecraft.entity.ai.attributes.IAttributeInstance speed = getEntityAttribute(
            net.minecraft.entity.SharedMonsterAttributes.movementSpeed);
        if (speed.getModifier(BABY.getID()) != null) speed.removeModifier(BABY);
        if (child) speed.applyModifier(BABY);
        setSize(child ? .3f : .6f, child ? .975f : 1.95f);
    }

    @Override
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("IsBaby", isChild());
    }

    @Override
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        young(tag.getBoolean("IsBaby"));
    }

    @Override
    public net.minecraft.entity.IEntityLivingData onSpawnWithEgg(net.minecraft.entity.IEntityLivingData group) {
        young(rand.nextFloat() < .05f);
        if (rand.nextInt(80) < 3)
            setCurrentItemOrArmor(0, new net.minecraft.item.ItemStack(net.minecraft.init.Items.fishing_rod));
        return super.onSpawnWithEgg(group);
    }

    @Override
    public EntityLivingBase getAttackTarget() {
        EntityLivingBase target = super.getAttackTarget();
        return target != null && worldObj.isDaytime() && !target.isInWater() ? null : target;
    }

    public boolean canBreatheUnderwater() {
        return true;
    }

    public void moveEntityWithHeading(float s, float f) {
        if (isInWater()) DolphinMotor.travel(this, false);
        else super.moveEntityWithHeading(s, f);
    }

    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        boolean river = net.minecraftforge.common.BiomeDictionary
            .isBiomeOfType(worldObj.getBiomeGenForCoords(x, z), net.minecraftforge.common.BiomeDictionary.Type.RIVER);
        int sea = (int) worldObj.provider.getHorizon();
        return worldObj.getBlock(x, y - 1, z)
            .getMaterial() == Material.water
            && (river ? rand.nextInt(15) == 0 : y < (sea > 0 ? sea : 63) - 5 && rand.nextInt(40) == 0)
            && worldObj.difficultySetting != net.minecraft.world.EnumDifficulty.PEACEFUL
            && worldObj
                .getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))
                .getMaterial() == Material.water
            && isValidLightLevel()
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty();
    }

    @Override
    protected String getSwimSound() {
        return Calls.mob("drowned.swim");
    }

    @Override
    protected void dropFewItems(boolean hit, int looting) {
        super.dropFewItems(hit, looting);
        if (hit && industries.angelic.mobrewindvanilla.Efr.copper != null && rand.nextFloat() < .11f + .02f * looting)
            dropItem(industries.angelic.mobrewindvanilla.Efr.copper, 1);
    }

    @Override
    protected String getLivingSound() {
        return Calls.mob(isInWater() ? "drowned.ambient_water" : "drowned.ambient");
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob(isInWater() ? "drowned.hurt_water" : "drowned.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob(isInWater() ? "drowned.death_water" : "drowned.death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("drowned.step"), .15f, 1);
    }
}
