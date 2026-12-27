package industries.angelic.mobrewindvanilla.common.entity;

import java.util.EnumSet;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;

public abstract class Undead extends EntityMob {

    protected Undead(World w) {
        super(w);
        setSize(.62f, 1.9f);
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.23);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3);
    }

    public boolean isAIEnabled() {
        return true;
    }

    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    protected Item getDropItem() {
        return Items.rotten_flesh;
    }

    protected String getLivingSound() {
        return "mob.zombie.say";
    }

    protected String getHurtSound() {
        return "mob.zombie.hurt";
    }

    protected String getDeathSound() {
        return "mob.zombie.death";
    }

    public void onLivingUpdate() {
        if (!worldObj.isRemote && worldObj.isDaytime()
            && !isWet()
            && !(this instanceof EntityParched)
            && !isChild()
            && getEquipmentInSlot(4) == null
            && rand.nextInt(20) == 0
            && getBrightness(1) > .5f
            && worldObj.canBlockSeeTheSky(
                MathHelper.floor_double(posX),
                MathHelper.floor_double(posY),
                MathHelper.floor_double(posZ)))
            setFire(8);
        super.onLivingUpdate();
    }

    static <T extends Undead> Behavior.Builder<T> hunter(NavProfile nav,
        java.util.function.BiConsumer<T, EntityLivingBase> shoot) {
        ModernGoals.Builder<T> goals = ModernGoals.goalSelector();
        if (shoot != null) goals.add(1, "ranged", p -> new Volley<>(p, nav, shoot));
        ModernGoals.Builder<T> targets = ModernGoals.<T>targetSelector()
            .add(
                1,
                "revenge",
                p -> nav == Mind.SHORE ? new TargetGoals.HurtBy<>(p, nav, true, EntityDrowned.class)
                    : new TargetGoals.HurtBy<>(p, nav, false))
            .add(
                2,
                "player",
                p -> new TargetGoals.NearestAttackable<>(
                    p,
                    nav,
                    EntityPlayer.class,
                    10,
                    true,
                    player -> nav != Mind.SHORE || !player.worldObj.isDaytime() || player.isInWater()))
            .add(
                3,
                "golem",
                p -> new TargetGoals.NearestAttackable<>(
                    p,
                    nav,
                    net.minecraft.entity.monster.EntityIronGolem.class,
                    true));
        if (nav == Mind.SHORE) {
            targets.add(
                3,
                "axolotl",
                p -> new TargetGoals.NearestAttackable<>(
                    p,
                    nav,
                    EntityAxolotl.class,
                    10,
                    true,
                    ax -> !ax.playingDead() && (!ax.worldObj.isDaytime() || ax.isInWater())));
            targets
                .add(
                    3,
                    "villagers",
                    p -> new TargetGoals.NearestAttackable<>(
                        p,
                        nav,
                        net.minecraft.entity.passive.EntityVillager.class,
                        10,
                        false,
                        v -> !v.worldObj.isDaytime() || v.isInWater()))
                .add(
                    3,
                    "traders",
                    p -> new TargetGoals.NearestAttackable<>(
                        p,
                        nav,
                        EntityWanderingTrader.class,
                        10,
                        false,
                        v -> !v.worldObj.isDaytime() || v.isInWater()));
            if (Turtle.type != null) targets.add(
                5,
                "turtles",
                p -> new TargetGoals.NearestAttackable<>(
                    p,
                    nav,
                    Turtle.type,
                    10,
                    true,
                    v -> v.isChild() && !v.isInWater() && !v.worldObj.isDaytime()));
            goals.add(1, "water", p -> new WaterGoal<>(p, nav))
                .add(5, "beach", p -> new ShoreGoal<>(p, false))
                .add(6, "surface", p -> new ShoreGoal<>(p, true));
        }
        return Behavior
            .builder(
                Nodes.parallel(
                    "hunt",
                    targets.build(),
                    goals
                        .add(
                            2,
                            "strike",
                            p -> new MeleeAttackGoal<>(p, nav, nav == Mind.SHORE ? 1 : 1.1, nav != Mind.SHORE))
                        .add(nav == Mind.SHORE ? 7 : 4, "roam", p -> new RandomStrollGoal<>(p, nav, 1))
                        .add(5, "look", p -> new LookGoals.RandomLookAround<>(p, nav))
                        .build(),
                    ModernGoals.controls()))
            .walk(WalkProfile.NATURAL);
    }

    int attackInterval(double range) {
        return 0;
    }

    boolean ranged() {
        return true;
    }

    private static final class Turtle {

        private static final Class<? extends EntityLivingBase> type = find();

        private static Class<? extends EntityLivingBase> find() {
            for (Object entry : net.minecraft.entity.EntityList.stringToClassMapping.entrySet()) {
                java.util.Map.Entry<?, ?> e = (java.util.Map.Entry<?, ?>) entry;
                if (e.getValue() instanceof Class<?>c && EntityLivingBase.class.isAssignableFrom(c)
                    && (c.getSimpleName()
                        .equals("EntityTurtle")
                        || c.getSimpleName()
                            .equals("EntitySeaTurtle")))
                    return c.asSubclass(EntityLivingBase.class);
            }
            return null;
        }
    }

    private static final class ShoreGoal<T extends Undead> extends ModernGoal<T> {

        private final boolean rise;
        private int retry, until, x, y, z;

        ShoreGoal(String path, boolean rise) {
            super(path, Mind.SHORE);
            this.rise = rise;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        private int sea() {
            int horizon = (int) mob.worldObj.provider.getHorizon();
            return horizon > 0 ? horizon : 63;
        }

        private boolean active() {
            return !mob.worldObj.isDaytime() && mob.isInWater() && mob.getAttackTarget() == null;
        }

        public boolean canUse() {
            if (mob.ticksExisted < retry || !active()) return false;
            int shore = sea(), base = MathHelper.floor_double(mob.posY);
            if (rise) {
                if (mob.posY >= shore - 2) return false;
                retry = mob.ticksExisted + 20;
                int cx = MathHelper.floor_double(mob.posX), cz = MathHelper.floor_double(mob.posZ);
                for (int i = 0; i < 10; i++) {
                    x = cx + random().nextInt(9) - 4;
                    z = cz + random().nextInt(9) - 4;
                    y = Math.min(shore - 1, base + 1 + random().nextInt(8));
                    if (mob.worldObj.blockExists(x, y, z) && mob.worldObj.getBlock(x, y, z)
                        .getMaterial() == net.minecraft.block.material.Material.water) return true;
                }
                return false;
            }
            if (mob.posY < shore - 3) return false;
            retry = mob.ticksExisted + 200 + random().nextInt(200);
            int[] ground = industries.angelic.behavioral.entity.act.BlockEdits.nearest(
                mob,
                8,
                2,
                p -> World.doesBlockHaveSolidTopSurface(mob.worldObj, p[0], p[1], p[2])
                    && mob.worldObj.isAirBlock(p[0], p[1] + 1, p[2])
                    && mob.worldObj.isAirBlock(p[0], p[1] + 2, p[2]));
            if (ground == null) {
                if (mob.posY < shore - 2) retry = mob.ticksExisted + 20;
                return false;
            }
            x = ground[0];
            y = ground[1] + 1;
            z = ground[2];
            return true;
        }

        public void start() {
            until = mob.ticksExisted + 160;
            if (!navigation().moveTo(x + .5, y, z + .5, 1) && !atBank()) until = 0;
        }

        public boolean canContinueToUse() {
            return mob.ticksExisted < until && (!navigation().isDone() || atBank())
                && !mob.worldObj.isDaytime()
                && mob.getAttackTarget() == null
                && (!rise || mob.isInWater() && mob.posY < sea() - 2);
        }

        // The amphibious navigator may finish at the last water cell below a
        // solid bank. Give the swimmer the actual landing height for that last step.
        private boolean atBank() {
            return !rise && (!mob.onGround || mob.isInWater()) && mob.getDistanceSq(x + .5, y, z + .5) < 9;
        }

        public void tick() {
            if (atBank()) {
                navigation().stop();
                double dx = x + .5 - mob.posX, dz = z + .5 - mob.posZ;
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (mob.isInWater() && mob.motionY <= .1
                    && distance > 0
                    && distance < 1.65
                    && mob.posY >= y - 1.4
                    && mob.posY < y) {
                    moveControl().launch(.19 * dx / distance, .42, .19 * dz / distance);
                } else moveControl().setWantedPosition(x + .5, mob.isInWater() ? y + .5 : y, z + .5, 1);
            }
        }

        public void stop() {
            navigation().stop();
            moveControl().stop();
            if (!rise && mob.isInWater()) retry = mob.ticksExisted + 40 + random().nextInt(20);
        }
    }

    private static final class WaterGoal<T extends Undead> extends ModernGoal<T> {

        int next, until;
        net.minecraft.util.Vec3 water;

        WaterGoal(String path, NavProfile nav) {
            super(path, nav);
            setFlags(EnumSet.of(Flag.MOVE));
        }

        public boolean canUse() {
            if (mob.ticksExisted < next || !mob.worldObj.isDaytime() || mob.isInWater() || !mob.onGround) return false;
            next = mob.ticksExisted + 100 + random().nextInt(41);
            water = industries.angelic.behavioral.compat.modern.RandomPos.nearestWater(mob, 10, 3);
            return water != null;
        }

        public void start() {
            until = mob.ticksExisted + 160;
            navigation().moveTo(water.xCoord, water.yCoord, water.zCoord, 1);
        }

        public boolean canContinueToUse() {
            return !mob.isInWater() && mob.worldObj.isDaytime() && mob.ticksExisted < until && !navigation().isDone();
        }

        public void stop() {
            navigation().stop();
        }
    }

    private static final class Volley<T extends Undead> extends ModernGoal<T> {

        int next;

        private final java.util.function.BiConsumer<T, EntityLivingBase> shoot;

        Volley(String p, NavProfile nav, java.util.function.BiConsumer<T, EntityLivingBase> shoot) {
            super(p, nav);
            this.shoot = shoot;
            setFlags(EnumSet.of(Flag.LOOK, Flag.MOVE));
        }

        public boolean canUse() {
            EntityLivingBase target = mob.getAttackTarget();
            if (!mob.ranged() || !Mind.valid(mob, target)) return false;
            double d = mob.getDistanceSqToEntity(target);
            return (d > 10 || mob instanceof EntityParched) && d < (mob instanceof EntityFrostbite ? 256 : 225)
                && mob.canEntityBeSeen(target);
        }

        public boolean canContinueToUse() {
            return canUse();
        }

        public void start() {
            navigation().stop();
            if (next == 0) next = mob.ticksExisted + mob.attackInterval(mob.getDistanceToEntity(mob.getAttackTarget()));
        }

        public void tick() {
            EntityLivingBase target = mob.getAttackTarget();
            if (!Mind.valid(mob, target)) return;
            lookControl().setLookAt(target, 35, 35);
            if (mob.ticksExisted >= next) {
                shoot.accept(mob, target);
                next = mob.ticksExisted + mob.attackInterval(mob.getDistanceToEntity(target));
            }
        }
    }
}
