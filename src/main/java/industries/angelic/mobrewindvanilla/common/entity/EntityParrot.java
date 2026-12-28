package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.goal.FollowOwnerGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.SitWhenOrderedToGoal;
import industries.angelic.behavioral.compat.modern.goal.TemptGoal;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.FlightMotor;
import industries.angelic.behavioral.entity.Motor;
import industries.angelic.behavioral.entity.SwitchMotor;
import industries.angelic.behavioral.entity.body.WingFlight;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.common.Calls;

public final class EntityParrot extends EntityTameable {

    public static final Behavior<EntityParrot> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "bird",
                ModernGoals.<EntityParrot>goalSelector()
                    // All goals share the navigator created by the first one, including when leaving a perch.
                    .add(0, "perch", p -> new SitWhenOrderedToGoal<>(p, Mind.AIR))
                    .add(1, "follow", p -> new FollowOwnerGoal<>(p, Mind.AIR, 1, 5, 1, true))
                    .add(2, "seed", p -> new TemptGoal<>(p, Mind.AIR, 1, EntityParrot::seed, false))
                    .add(3, "hover", Hover::new)
                    .add(4, "watch", p -> new LookGoals.LookAtPlayer<>(p, Mind.AIR, EntityPlayer.class, 5))
                    .build(),
                ModernGoals.controls()))
        .motor(SwitchMotor.steering(EntityParrot::flying, (bird, behavior) -> bird.new Flight()))
        .build();

    private boolean powered;
    private float phase, previousPhase, flapSpeed, previousSpeed, flapping = 1;

    // Only a move request suspends gravity. An idle parrot settles even while it can fly.
    private final class Flight implements Motor {

        private final FlightMotor motor = new FlightMotor(EntityParrot.this, FlightMotor.Profile.hovering(.4f, 10));

        @Override
        public void commit(Move move) {
            powered = move != null && move.speed() > 0 && !move.isInputs() && !move.isArriving();
            if (powered && onGround && motionY < 0) motionY = 0;
            motor.commit(move);
        }

        @Override
        public void rest() {
            powered = false;
            motor.rest();
        }
    }

    public EntityParrot(World w) {
        super(w);
        setSize(.5f, .83f);
    }

    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, rand.nextInt(5));
        dataWatcher.addObject(21, (byte) 0);
        dataWatcher.addObject(22, (byte) 0);
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(6);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.2);
    }

    public boolean isAIEnabled() {
        return true;
    }

    public int color() {
        return dataWatcher.getWatchableObjectInt(20);
    }

    private int remount = 100;
    private int[] jukebox;

    public boolean dancing() {
        return dataWatcher.getWatchableObjectByte(21) != 0;
    }

    public boolean airborne() {
        return dataWatcher.getWatchableObjectByte(22) != 0;
    }

    public float flapAngle(float age) {
        float partial = MathHelper.clamp_float(age - ticksExisted, 0, 1);
        float angle = previousPhase + (phase - previousPhase) * partial;
        return (1 + MathHelper.sin(angle)) * (previousSpeed + (flapSpeed - previousSpeed) * partial);
    }

    private void updateWings() {
        previousSpeed = flapSpeed;
        previousPhase = phase;
        boolean flying = airborne();
        flapSpeed = MathHelper.clamp_float(flapSpeed + (flying ? 1.2f : -.3f), 0, 1);
        flapping = flying ? .9f : flapping * .9f;
        phase += 2 * flapping;
        if (phase >= 2 * Math.PI) {
            phase -= (float) (2 * Math.PI);
            previousPhase -= (float) (2 * Math.PI);
        }
    }

    public static void hear(World w, int x, int y, int z) {
        net.minecraft.util.AxisAlignedBB area = net.minecraft.util.AxisAlignedBB
            .getBoundingBox(x, y, z, x + 1, y + 1, z + 1)
            .expand(3, 3, 3);
        for (Object bird : w.getEntitiesWithinAABB(EntityParrot.class, area))
            ((EntityParrot) bird).jukebox = new int[] { x, y, z };
    }

    private boolean canRide(EntityPlayer p) {
        return p.isEntityAlive() && !p.isSneaking()
            && !p.isInWater()
            && !p.capabilities.isFlying
            && p.fallDistance < .5
            && !p.isPlayerSleeping()
            && p.hurtTime == 0
            && !p.isRiding();
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer p) {
        super.onCollideWithPlayer(p);
        if (!worldObj.isRemote && p.getDistanceSqToEntity(this) <= 2.25
            && ticksExisted >= remount
            && isTamed()
            && !isSitting()
            && !SitWhenOrderedToGoal.isOrderedToSit(this)
            && !getLeashed()
            && !isRiding()
            && p.riddenByEntity == null
            && canRide(p)
            && func_152114_e(p)) mountEntity(p);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) {
            updateWings();
            return;
        }
        boolean inFlight = !onGround && !isRiding() && !isSitting();
        if (inFlight != airborne()) dataWatcher.updateObject(22, (byte) (inFlight ? 1 : 0));
        if (inFlight && motionY < 0) motionY *= .6;
        if (inFlight && powered && ticksExisted >= nextFlap) {
            nextFlap = ticksExisted + 10;
            playSound(Calls.mob("parrot.fly"), .15f, 1);
        }
        if (rand.nextInt(400) == 0 && rand.nextBoolean()) imitate();
        if (ridingEntity instanceof EntityPlayer p && (!canRide(p) || isSitting() || hurtTime > 0)) {
            mountEntity(null);
            remount = ticksExisted + 100;
        }
        if (jukebox != null) {
            int x = jukebox[0], y = jukebox[1], z = jukebox[2];
            boolean active = getDistanceSq(x + .5, y + .5, z + .5) < 12 && worldObj.blockExists(x, y, z)
                && worldObj.getBlock(x, y, z) == net.minecraft.init.Blocks.jukebox
                && worldObj.getBlockMetadata(x, y, z) > 0;
            if (active != dancing()) dataWatcher.updateObject(21, (byte) (active ? 1 : 0));
            if (!active) jukebox = null;
        }
    }

    public boolean flying() {
        return !isRiding() && !isSitting() && !SitWhenOrderedToGoal.isOrderedToSit(this) && WingFlight.canFly(this);
    }

    protected void fall(float f) {}

    public void moveEntityWithHeading(float s, float f) {
        if ((worldObj.isRemote || powered) && flying()) FlightMotor.travel(this);
        else super.moveEntityWithHeading(s, f);
    }

    public EntityAgeable createChild(EntityAgeable mate) {
        return null;
    }

    public boolean isBreedingItem(ItemStack s) {
        return false;
    }

    protected Item getDropItem() {
        return Items.feather;
    }

    private static final java.util.Map<String, String> MIMICS = new java.util.HashMap<>();
    static {
        for (String sound : Calls.MIMICS) MIMICS.put("entity" + sound.replace("_", ""), sound);
        MIMICS.put("entitydragon", "ender_dragon");
        MIMICS.put("entitylavaslime", "magma_cube");
    }

    private static String mimic(net.minecraft.entity.EntityLiving mob) {
        if (mob instanceof net.minecraft.entity.monster.EntitySkeleton s && s.getSkeletonType() == 1)
            return "wither_skeleton";
        if (mob instanceof net.minecraft.entity.monster.EntityZombie z && z.isVillager()) return "zombie_villager";
        if (mob instanceof net.minecraft.entity.monster.EntityPigZombie) return null;
        if (mob instanceof net.minecraft.entity.passive.EntityHorse h && h.getHorseType() == 3) return "zombie_horse";
        for (Class<?> type = mob.getClass(); type
            != net.minecraft.entity.EntityLiving.class; type = type.getSuperclass()) {
            String name = MIMICS.get(
                type.getSimpleName()
                    .toLowerCase(java.util.Locale.ROOT));
            if (name != null) return name;
        }
        return null;
    }

    private int nextFlap;

    private void imitate() {
        String sound = null;
        int seen = 0;
        for (Object o : worldObj
            .getEntitiesWithinAABB(net.minecraft.entity.EntityLiving.class, boundingBox.expand(20, 20, 20))) {
            net.minecraft.entity.EntityLiving mob = (net.minecraft.entity.EntityLiving) o;
            if (mob == this || !mob.isEntityAlive()) continue;
            String candidate = mimic(mob);
            if (candidate != null && rand.nextInt(++seen) == 0) sound = candidate;
        }
        if (sound != null) playSound(Calls.mob("parrot.imitate." + sound), .7f, getSoundPitch());
    }

    protected String getLivingSound() {
        if (worldObj.difficultySetting != net.minecraft.world.EnumDifficulty.PEACEFUL && rand.nextInt(1000) == 0)
            return Calls.mob("parrot.imitate." + Calls.MIMICS[rand.nextInt(Calls.MIMICS.length)]);
        return Calls.mob("parrot.ambient");
    }

    protected float getSoundPitch() {
        return 1 + (rand.nextFloat() - rand.nextFloat()) * .2f;
    }

    static boolean seed(ItemStack s) {
        if (s == null) return false;
        Item i = s.getItem();
        return i == Items.wheat_seeds || i == Items.pumpkin_seeds
            || i == Items.melon_seeds
            || i == industries.angelic.mobrewindvanilla.Efr.beetroot;
    }

    public boolean interact(EntityPlayer p) {
        ItemStack s = p.getHeldItem();
        if (s != null && s.getItem() == Items.cookie) {
            if (!worldObj.isRemote) {
                Content.consume(p);
                addPotionEffect(new net.minecraft.potion.PotionEffect(net.minecraft.potion.Potion.poison.id, 900));
                attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(p), Float.MAX_VALUE);
            }
            return true;
        }
        if (!isTamed() && seed(s)) {
            if (!worldObj.isRemote) {
                Content.consume(p);
                playSound(Calls.mob("parrot.eat"), 1, 1);
                if (rand.nextInt(10) == 0) {
                    func_152115_b(
                        p.getUniqueID()
                            .toString());
                    setTamed(true);
                    worldObj.setEntityState(this, (byte) 7);
                } else worldObj.setEntityState(this, (byte) 6);
            }
            return true;
        }
        if (func_152114_e(p) && s == null) {
            if (!worldObj.isRemote) {
                boolean sit = !SitWhenOrderedToGoal.isOrderedToSit(this);
                aiSit.setSitting(sit);
                setSitting(sit);
            }
            return true;
        }
        return super.interact(p);
    }

    public void writeEntityToNBT(NBTTagCompound n) {
        super.writeEntityToNBT(n);
        n.setInteger("Plumage", color());
    }

    public void readEntityFromNBT(NBTTagCompound n) {
        super.readEntityFromNBT(n);
        dataWatcher.updateObject(20, MathHelper.clamp_int(n.getInteger("Plumage"), 0, 4));
    }

    private static final class Hover extends RandomStrollGoal<EntityParrot> {

        Hover(String path) {
            super(path, Mind.AIR, 1, 40);
        }

        protected Vec3 getPosition() {
            return mob.flying() ? RandomPos.hover(mob, 7, 4, 0, 0, (float) Math.PI, 4, 1) : null;
        }
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob("parrot.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob("parrot.death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("parrot.step"), .15f, 1);
    }

    @Override
    public boolean getCanSpawnHere() {
        return SpawnRules.builtin(getClass()) ? super.getCanSpawnHere() : SpawnRules.accepts(this);
    }
}
