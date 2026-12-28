package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.FlightMotor;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.common.Calls;

/** A free-roaming cave hunter. A charge can cross stone for a few ticks. */
public final class EntityVex extends EntityMob {

    public static final Behavior<EntityVex> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "ambush",
                ModernGoals.<EntityVex>targetSelector()
                    .add(1, "retaliate", p -> new TargetGoals.HurtBy<>(p, Mind.AIR, false))
                    .add(3, "prey", p -> new TargetGoals.NearestAttackable<>(p, Mind.AIR, EntityPlayer.class, true))
                    .build(),
                ModernGoals.<EntityVex>goalSelector()
                    .add(1, "dive", Dive::new)
                    .add(3, "drift", Drift::new)
                    .build(),
                ModernGoals.controls()))
        .motor(FlightMotor.of(FlightMotor.Profile.hovering(.63f, 30)))
        .build();

    public EntityVex(World w) {
        super(w);
        setSize(.4f, .8f);
        setCurrentItemOrArmor(0, new net.minecraft.item.ItemStack(net.minecraft.init.Items.iron_sword));
        setEquipmentDropChance(0, 0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, (byte) 0);
    }

    public boolean charging() {
        return dataWatcher.getWatchableObjectByte(20) != 0;
    }

    public boolean isAIEnabled() {
        return true;
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(14);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(4);
    }

    protected void fall(float n) {}

    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        return posY < Habitat.seaLevel(worldObj) - 25 && super.getCanSpawnHere();
    }

    public void moveEntityWithHeading(float s, float f) {
        FlightMotor.travel(this);
    }

    private static final class Dive extends ModernGoal<EntityVex> {

        int next, until;

        Dive(String p) {
            super(p, Mind.AIR);
            setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        public boolean canUse() {
            return mob.ticksExisted >= next && Mind.valid(mob, mob.getAttackTarget())
                && mob.getDistanceSqToEntity(mob.getAttackTarget()) > 4
                && random().nextInt(4) == 0;
        }

        public boolean canContinueToUse() {
            return mob.ticksExisted < until && Mind.valid(mob, mob.getAttackTarget());
        }

        public void start() {
            until = mob.ticksExisted + 30 + (int) (mob.getDistanceToEntity(mob.getAttackTarget()) * 16);
            mob.noClip = true;
            navigation().stop();
            mob.dataWatcher.updateObject(20, (byte) 1);
            mob.playSound(Calls.mob("vex.charge"), 1, 1);
        }

        public void tick() {
            EntityLivingBase prey = mob.getAttackTarget();
            if (!Mind.valid(mob, prey)) return;
            moveControl().setWantedPosition(prey.posX, prey.posY + prey.getEyeHeight() - mob.height * .5, prey.posZ, 1);
            lookControl().setLookAt(prey, 30, 30);
            if (mob.boundingBox.expand(.35, .35, .35)
                .intersectsWith(prey.boundingBox)) {
                mob.attackEntityAsMob(prey);
                until = 0;
            }
        }

        public void stop() {
            mob.noClip = false;
            mob.dataWatcher.updateObject(20, (byte) 0);
            moveControl().stop();
            next = mob.ticksExisted + 1;
        }
    }

    private static final class Drift extends RandomStrollGoal<EntityVex> {

        Drift(String p) {
            super(p, Mind.AIR, .25, 7);
        }

        @Override
        public boolean canContinueToUse() {
            return (!Mind.valid(mob, mob.getAttackTarget()) || mob.getDistanceSqToEntity(mob.getAttackTarget()) < 5)
                && super.canContinueToUse();
        }

        protected Vec3 getPosition() {
            return RandomPos.hover(mob, 6, 4, 0, 0, (float) Math.PI, 4, 1);
        }
    }

    @Override
    protected String getLivingSound() {
        return Calls.mob("vex.ambient");
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob("vex.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob("vex.death");
    }
}
