package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.brain.Targets;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.DolphinMotor;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.common.Calls;
import industries.angelic.mobrewindvanilla.common.item.CreatureBucket;

public final class EntityTadpole extends EntityWaterMob {

    public static final int ADULT = 24000;
    public static final Behavior<EntityTadpole> BEHAVIOR = Mind.brain(Mind.WATER, Swim::new)
        .motor(
            DolphinMotor.of(
                DolphinMotor.Profile.dolphin()
                    .withPitchTurn(85)))
        .build();
    private int age;

    public EntityTadpole(World world) {
        super(world);
        setSize(.4f, .3f);
        func_110163_bv();
    }

    public int age() {
        return age;
    }

    public void age(int value) {
        age = MathHelper.clamp_int(value, 0, ADULT);
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(6);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1);
    }

    public boolean isAIEnabled() {
        return true;
    }

    public void moveEntityWithHeading(float strafe, float forward) {
        if (isInWater()) DolphinMotor.travel(this, false);
        else super.moveEntityWithHeading(strafe, forward);
    }

    public void onLivingUpdate() {
        boolean landed = !onGround;
        super.onLivingUpdate();
        if (!worldObj.isRemote && landed && onGround && !isInWater()) playSound(Calls.mob("tadpole.flop"), 1, 1);
        if (!worldObj.isRemote && isEntityAlive() && ++age >= ADULT) {
            EntityFrog frog = new EntityFrog(worldObj);
            frog.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
            frog.onSpawnWithEgg(null);
            frog.func_110163_bv();
            if (hasCustomNameTag()) frog.setCustomNameTag(getCustomNameTag());
            if (worldObj.spawnEntityInWorld(frog)) {
                playSound(Calls.mob("tadpole.grow_up"), 1, 1);
                setDead();
            } else age = ADULT - 100;
        }
    }

    public boolean interact(EntityPlayer player) {
        if (CreatureBucket.capture(player, this, Content.tadpole)) return true;
        if (player.getHeldItem() != null && player.getHeldItem()
            .getItem() == Items.slime_ball) {
            if (!worldObj.isRemote) {
                age(age + Math.max(1, (ADULT - age) / 10));
                Content.consume(player);
            }
            return true;
        }
        return super.interact(player);
    }

    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Growth", age);
    }

    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        age(tag.getInteger("Growth"));
    }

    private static final class Swim extends Mind<EntityTadpole> {

        int check;

        protected void tick(Agent<EntityTadpole> a, long now) {
            EntityTadpole t = a.host();
            if (t.ticksExisted < check) return;
            check = t.ticksExisted + 12
                + a.random()
                    .nextInt(10);
            EntityLivingBase source = t.getAITarget();
            if (valid(t, source)) {
                Vec3 v = RandomPos.away(t, WATER, 6, 2, RandomPos.Where.WATER, source.posX, source.posZ);
                if (v != null) go(a, Targets.Position.at(v.xCoord, v.yCoord, v.zCoord), 2);
            } else if (!tempt(a, Items.slime_ball, 1.25f)) wander(a, WATER, RandomPos.Where.WATER, .5f);
        }
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob("tadpole.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob("tadpole.death");
    }
}
