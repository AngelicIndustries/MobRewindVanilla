package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindvanilla.Config;
import industries.angelic.mobrewindvanilla.SpawnRules;

public final class EntityFrostbite extends Undead {

    public static final Behavior<EntityFrostbite> BEHAVIOR = Undead
        .<EntityFrostbite>hunter(Mind.LAND, EntityFrostbite::shot)
        .build();
    private int wet;

    public EntityFrostbite(World w) {
        super(w);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        // Just Another Spawner can retain entries imported before the weight was set to zero.
        return Config.instance.wildFrostbite && super.getCanSpawnHere();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.maxHealth).setBaseValue(24);
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.movementSpeed).setBaseValue(.21);
    }

    @Override
    public net.minecraft.entity.IEntityLivingData onSpawnWithEgg(net.minecraft.entity.IEntityLivingData group) {
        if (rand.nextFloat() > .75f) equipIce();
        return super.onSpawnWithEgg(group);
    }

    private void equipIce() {
        setCurrentItemOrArmor(0, new net.minecraft.item.ItemStack(industries.angelic.mobrewindvanilla.Content.iceBall));
    }

    boolean ranged() {
        return getHeldItem() != null && getHeldItem().getItem() == industries.angelic.mobrewindvanilla.Content.iceBall;
    }

    @Override
    int attackInterval(double range) {
        if (worldObj.difficultySetting == net.minecraft.world.EnumDifficulty.EASY) return 60;
        int min = worldObj.difficultySetting == net.minecraft.world.EnumDifficulty.HARD ? 15 : 20;
        return min + (int) (min * Math.min(1, range / 16));
    }

    void shot(EntityLivingBase target) {
        EntityVolley.shoot(this, target, EntityVolley.ICE);
    }

    public boolean attackEntityAsMob(Entity e) {
        if (!super.attackEntityAsMob(e)) return false;
        if (e instanceof EntityLivingBase target) EntityVolley.chill(target);
        return true;
    }

    protected void dropFewItems(boolean hit, int looting) {
        super.dropFewItems(hit, looting);
        if (rand.nextBoolean()) dropItem(industries.angelic.mobrewindvanilla.Content.iceBall, 1);
    }

    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (!isInsideOfMaterial(Material.water)) {
            wet = 0;
            return;
        }
        if (++wet >= 900) {
            EntityZombie zombie = new EntityZombie(worldObj);
            zombie.copyLocationAndAnglesFrom(this);
            if (hasCustomNameTag()) {
                zombie.setCustomNameTag(getCustomNameTag());
                zombie.func_110163_bv();
            }
            zombie.setHealth(getHealth());
            if (worldObj.spawnEntityInWorld(zombie)) {
                playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("frostbite.converted_to_zombie"), 1, 1);
                setDead();
            } else wet = 200;
        }
    }

    public void writeEntityToNBT(NBTTagCompound n) {
        super.writeEntityToNBT(n);
        n.setInteger("Wet", wet);
    }

    public void readEntityFromNBT(NBTTagCompound n) {
        super.readEntityFromNBT(n);
        if (getHeldItem() == null && n.getInteger("Ice") > 0) equipIce();
        wet = n.getInteger("Wet");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("frostbite.step"), .15f, 1);
    }

    @Override
    protected String getLivingSound() {
        return industries.angelic.mobrewindvanilla.common.Calls.mob("frostbite.ambient");
    }

    @Override
    protected String getHurtSound() {
        return industries.angelic.mobrewindvanilla.common.Calls.mob("frostbite.hurt");
    }

    @Override
    protected String getDeathSound() {
        return industries.angelic.mobrewindvanilla.common.Calls.mob("frostbite.death");
    }
}
