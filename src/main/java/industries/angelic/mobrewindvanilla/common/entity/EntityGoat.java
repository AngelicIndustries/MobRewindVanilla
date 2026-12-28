package industries.angelic.mobrewindvanilla.common.entity;

import java.util.Comparator;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.brain.Memories;
import industries.angelic.behavioral.compat.modern.brain.Targets;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.core.nav.Mobility;
import industries.angelic.behavioral.core.nav.Terrain;
import industries.angelic.behavioral.core.nav.Voxel;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.Senses;
import industries.angelic.behavioral.entity.Walker;
import industries.angelic.behavioral.entity.act.Fling;
import industries.angelic.behavioral.entity.nav.WorldTerrain;
import industries.angelic.behavioral.vanilla.ai.Mate;
import industries.angelic.mobrewindvanilla.Efr;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.common.Calls;

public final class EntityGoat extends Grazer {

    public static final Behavior<EntityGoat> BEHAVIOR = Mind.brain(Mind.LAND, Mountain::new)
        .build();

    private int ramReady, headTicks;

    public EntityGoat(World w) {
        super(w, .9f, 1.3f);
        stepHeight = 1;
        ramReady = 600 + rand.nextInt(5401);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.2);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, 3);
        dataWatcher.addObject(21, (byte) 0);
    }

    public boolean lowered() {
        return (dataWatcher.getWatchableObjectByte(21) & 1) != 0;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) headTicks = MathHelper.clamp_int(headTicks + (lowered() ? 1 : -2), 0, 20);
    }

    public float rammingPitch() {
        return headTicks * (float) Math.toRadians(isChild() ? 52.5 : 30) / 20;
    }

    public boolean screaming() {
        return (dataWatcher.getWatchableObjectByte(21) & 2) != 0;
    }

    public boolean horn(boolean left) {
        return !isChild() && (dataWatcher.getWatchableObjectInt(20) & (left ? 1 : 2)) != 0;
    }

    private String voice(String event) {
        return Calls.mob((screaming() ? "goat.screaming." : "goat.") + event);
    }

    private void prepare(boolean ready) {
        if (ready == lowered()) return;
        dataWatcher.updateObject(21, (byte) ((screaming() ? 2 : 0) + (ready ? 1 : 0)));
    }

    @Override
    public net.minecraft.entity.IEntityLivingData onSpawnWithEgg(net.minecraft.entity.IEntityLivingData group) {
        dataWatcher.updateObject(21, (byte) (rand.nextInt(50) == 0 ? 2 : 0));
        return super.onSpawnWithEgg(group);
    }

    @Override
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound n) {
        super.writeEntityToNBT(n);
        n.setInteger("Horns", dataWatcher.getWatchableObjectInt(20));
        n.setBoolean("Screaming", screaming());
        n.setInteger("RamCooldown", Math.max(0, ramReady - ticksExisted));
    }

    @Override
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound n) {
        super.readEntityFromNBT(n);
        if (n.hasKey("RamCooldown"))
            ramReady = ticksExisted + MathHelper.clamp_int(n.getInteger("RamCooldown"), 0, 6000);
        dataWatcher.updateObject(20, n.hasKey("Horns") ? n.getInteger("Horns") & 3 : 3);
        dataWatcher.updateObject(21, (byte) (n.getBoolean("Screaming") ? 2 : 0));
    }

    private boolean snapsHorn(int x, int y, int z) {
        if (!worldObj.blockExists(x, y, z)) return false;
        Block block = worldObj.getBlock(x, y, z);
        return block == Blocks.stone || block == Blocks.coal_ore
            || block == Blocks.iron_ore
            || block == Efr.copperOre
            || block == Blocks.log
            || block == Blocks.log2
            || block == Blocks.packed_ice
            || block == Blocks.emerald_ore;
    }

    private boolean hitBlock(double dx, double dz) {
        int x = Voxel.block(posX + dx), y = Voxel.block(boundingBox.minY), z = Voxel.block(posZ + dz);
        if (!snapsHorn(x, y, z) && !snapsHorn(x, y + 1, z)) return false;
        int horns = dataWatcher.getWatchableObjectInt(20);
        if (horns != 0 && !isChild()) {
            int lost = horns == 3 ? (rand.nextBoolean() ? 1 : 2) : horns;
            dataWatcher.updateObject(20, horns ^ lost);
            if (worldObj.getGameRules()
                .getGameRuleBooleanValue("doMobLoot"))
                entityDropItem(
                    new net.minecraft.item.ItemStack(
                        industries.angelic.mobrewindvanilla.Content.horn,
                        1,
                        rand.nextInt(4) + (screaming() ? 4 : 0)),
                    .7f);
            playSound(Calls.mob("goat.horn_break"), 1, 1);
        }
        return true;
    }

    private boolean eligible(EntityLivingBase other) {
        if (other instanceof EntityGoat || other instanceof EntityGhast
            || !Mind.valid(this, other)
            || other.isEntityInvulnerable()
            || isOnSameTeam(other)) return false;
        if (other instanceof EntityPlayer)
            return worldObj.difficultySetting != EnumDifficulty.PEACEFUL && Senses.vulnerablePlayer(other);
        return !other.getClass()
            .getName()
            .equals("ganymedes01.etfuturum.entities.EntityArmourStand") || worldObj.getGameRules()
                .getGameRuleBooleanValue("mobGriefing");
    }

    private boolean detectable(EntityLivingBase other, double range) {
        if (other.isSneaking()) range *= .8;
        if (other.isInvisible()) {
            int armor = 0;
            for (int i = 1; i <= 4; i++) if (other.getEquipmentInSlot(i) != null) armor++;
            range *= .7 * Math.max(.1, armor * .25);
        }
        return getDistanceSqToEntity(other) <= Math.max(4, range * range);
    }

    private EntityLivingBase nearestRamTarget() {
        double range = getEntityAttribute(SharedMonsterAttributes.followRange).getAttributeValue();
        List<EntityLivingBase> nearby = worldObj
            .getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(range, range, range));
        nearby.removeIf(other -> !eligible(other) || !detectable(other, range));
        nearby.sort(Comparator.comparingDouble(this::getDistanceSqToEntity));
        for (EntityLivingBase other : nearby) if (canEntityBeSeen(other)) return other;
        return null;
    }

    private int level(Potion effect) {
        return isPotionActive(effect) ? getActivePotionEffect(effect).getAmplifier() + 1 : 0;
    }

    private void strike(EntityLivingBase other, double dx, double dz) {
        boolean blocking = other instanceof EntityPlayer player && player.isBlocking();
        // Java's no-aggro mob attack still credits the goat and scales damage on Hard.
        EntityLivingBase previous = other.getAITarget();
        other.attackEntityFrom(new EntityDamageSource("mob", this) {

            @Override
            public boolean isDifficultyScaled() {
                // 1.7 Easy adds a point after halving, even when that would increase the damage.
                return worldObj.difficultySetting != EnumDifficulty.EASY;
            }
        }, isChild() ? 1 : 2);
        if (other.getAITarget() == this && previous != this) other.setRevengeTarget(previous);
        double speed = MathHelper.clamp_float(getAIMoveSpeed() * 1.65f, .2f, 3f)
            + .25 * (level(Potion.moveSpeed) - level(Potion.moveSlowdown));
        double force = (blocking ? .5 : 1) * speed
            * (isChild() ? 1 : 2.5)
            * (1 - other.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
                .getAttributeValue());
        if (force <= 0) return;
        Fling.launch(
            other,
            other.motionX * .5 + dx * force,
            other.onGround ? Math.min(.4, other.motionY * .5 + force) : other.motionY,
            other.motionZ * .5 + dz * force);
    }

    boolean canMilk() {
        return true;
    }

    public EntityGoat createChild(EntityAgeable other) {
        EntityGoat child = new EntityGoat(worldObj);
        boolean inherited = rand.nextBoolean() ? screaming() : other instanceof EntityGoat mate && mate.screaming();
        if (inherited || rand.nextInt(50) == 0) child.dataWatcher.updateObject(21, (byte) 2);
        return child;
    }

    protected void fall(float amount) {
        super.fall(Math.max(0, amount - 10));
    }

    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        return super.getCanSpawnHere()
            || ((worldObj.getBlock(x, y - 1, z) == Blocks.stone || worldObj.getBlock(x, y - 1, z) == Blocks.snow)
                && worldObj.getBlockLightValue(x, y, z) > 8
                && worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                    .isEmpty()
                && !worldObj.isAnyLiquid(boundingBox));
    }

    private static final class Mountain extends Mind<EntityGoat> {

        private static final int[] X = { 1, -1, 0, 0 }, Z = { 0, 0, 1, -1 };
        private int check;
        private final LongJump leap = new LongJump(5, 5, 600, 600);
        private Ram ram;

        @Override
        protected void stop(Agent<EntityGoat> a, long now) {
            if (ram != null) finish(a, ram.charging);
        }

        private void finish(Agent<EntityGoat> a, boolean charged) {
            EntityGoat g = a.host();
            g.prepare(false);
            int min = g.screaming() ? 100 : 600;
            g.ramReady = g.ticksExisted + min
                + (charged ? a.random()
                    .nextInt(g.screaming() ? 201 : 5401) : 0);
            a.memory()
                .remove(Memories.WALK_TARGET);
            a.memory()
                .remove(Memories.LOOK_TARGET);
            ram = null;
        }

        /** Track the victim only until the warning ends. From then on anyone can intercept the ram. */
        private final class Ram {

            private EntityLivingBase target;
            private int deadline, launch;
            private int x, y, z, startX, startZ;
            private final int[] distances = new int[4];
            private boolean charging;
            private double endX, endZ, dx, dz;
            private double lastX, lastY, lastZ;

            Ram(EntityLivingBase target, int tick) {
                this.target = target;
                deadline = tick + 160;
            }

            private boolean clear(Mobility body, Terrain terrain, int x, int z) {
                return body.valid(terrain, x, y, z) && !body.costsExtra(terrain, x, y, z);
            }

            void lineUp(Agent<EntityGoat> a) {
                EntityGoat g = a.host();
                g.prepare(false);
                a.memory()
                    .remove(Memories.WALK_TARGET);
                a.memory()
                    .set(Memories.LOOK_TARGET, Targets.Position.of(target));
                x = Voxel.block(target.posX);
                y = Voxel.block(target.boundingBox.minY);
                z = Voxel.block(target.posZ);
                Terrain terrain = WorldTerrain.cached(g.worldObj);
                Mobility body = LAND.mobility()
                    .resized(g.width, g.height);
                if (!clear(body, terrain, x, z)) {
                    finish(a, false);
                    return;
                }
                for (int i = 0; i < 4; i++) {
                    int distance = 0;
                    while (distance < 7 && clear(body, terrain, x + X[i] * (distance + 1), z + Z[i] * (distance + 1)))
                        ++distance;
                    distances[i] = distance;
                }
                nextStart(a);
            }

            // Let the shared navigator try lanes nearest first, one path at a time.
            private void nextStart(Agent<EntityGoat> a) {
                EntityGoat g = a.host();
                int best = -1;
                double nearest = Double.MAX_VALUE;
                for (int i = 0; i < 4; i++) {
                    int d = distances[i];
                    if (d < 4) continue;
                    double distance = g.getDistanceSq(x + X[i] * d + .5, y, z + Z[i] * d + .5);
                    if (distance < nearest) {
                        best = i;
                        nearest = distance;
                    }
                }
                if (best < 0) {
                    finish(a, false);
                    return;
                }
                startX = x + X[best] * distances[best];
                startZ = z + Z[best] * distances[best];
                distances[best] = 0;
                endX = x + .5 - .5 * X[best];
                endZ = z + .5 - .5 * Z[best];
                a.memory()
                    .set(
                        Memories.WALK_TARGET,
                        new Targets.Walk(Targets.Position.at(startX + .5, y, startZ + .5), 1.25f, 0));
            }

            void advance(Agent<EntityGoat> a) {
                EntityGoat g = a.host();
                int t = g.ticksExisted;
                if (charging) {
                    rush(a);
                    return;
                }
                if (t > deadline || !g.eligible(target)) {
                    finish(a, false);
                    return;
                }
                if (Voxel.block(target.posX) != x || Voxel.block(target.boundingBox.minY) != y
                    || Voxel.block(target.posZ) != z) {
                    lineUp(a);
                    return;
                }
                if (Voxel.block(g.posX) != startX || Voxel.block(g.boundingBox.minY) != y
                    || Voxel.block(g.posZ) != startZ) {
                    if (g.lowered()) lineUp(a);
                    else if (!a.memory()
                        .has(Memories.WALK_TARGET)) nextStart(a);
                    return;
                }
                a.memory()
                    .remove(Memories.WALK_TARGET);
                if (!g.lowered()) {
                    launch = t + 20;
                    g.prepare(true);
                }
                if (t < launch) {
                    request(
                        a,
                        Walker.MOVE,
                        Move.face((float) Math.toDegrees(Math.atan2(g.posX - endX, endZ - g.posZ))));
                    return;
                }
                charging = true;
                target = null;
                deadline = t + 200;
                double length = Math.hypot(endX - g.posX, endZ - g.posZ);
                dx = (endX - g.posX) / length;
                dz = (endZ - g.posZ) / length;
                a.memory()
                    .set(Memories.LOOK_TARGET, Targets.Position.at(endX, y + g.getEyeHeight(), endZ));
                g.playSound(g.voice("prepare_ram"), 1, 1);
                move(a);
            }

            private void move(Agent<EntityGoat> a) {
                EntityGoat g = a.host();
                lastX = g.posX;
                lastY = g.boundingBox.minY;
                lastZ = g.posZ;
                request(a, Walker.MOVE, Move.toward(endX, y, endZ, 3));
            }

            private void rush(Agent<EntityGoat> a) {
                EntityGoat g = a.host();
                // A teleport must not turn the whole gap into a collision query.
                if (g.getDistanceSq(lastX, lastY, lastZ) > 81) {
                    finish(a, true);
                    return;
                }
                // Sweep just the distance travelled since the last brain tick, including at reduced detail.
                AxisAlignedBB sweep = g.boundingBox
                    .addCoord(lastX - g.posX, lastY - g.boundingBox.minY, lastZ - g.posZ);
                EntityLivingBase first = null;
                double closest = Double.MAX_VALUE;
                for (Entity entity : g.worldObj.getEntitiesWithinAABBExcludingEntity(g, sweep)) {
                    if (!(entity instanceof EntityLivingBase other) || !g.eligible(other)) continue;
                    double along = (other.posX - lastX) * dx + (other.posZ - lastZ) * dz - other.width * .5;
                    if (along < closest && g.canEntityBeSeen(other)) {
                        first = other;
                        closest = along;
                    }
                }
                if (first != null) g.strike(first, dx, dz);
                else if (!g.hitBlock(dx, dz)) {
                    if ((endX - g.posX) * dx + (endZ - g.posZ) * dz <= .25 || g.isCollidedHorizontally
                        || g.ticksExisted > deadline) finish(a, true);
                    else move(a);
                    return;
                }
                g.playSound(g.voice("ram_impact"), 1, 1);
                finish(a, true);
            }
        }

        protected void tick(Agent<EntityGoat> a, long now) {
            EntityGoat g = a.host();
            int t = g.ticksExisted;
            if (leap.busy() && leap.tick(a, g.voice("long_jump"))) return;
            if (ram != null) {
                ram.advance(a);
                return;
            }
            if (t < check || !g.onGround && !g.isInWater()) return;
            check = t + 16
                + a.random()
                    .nextInt(10);
            if (g.isInLove()) {
                EntityGoat mate = nearest(g, EntityGoat.class, 8, g::canMateWith);
                if (mate != null) {
                    if (g.getDistanceSqToEntity(mate) < 5) Mate.breed(g, mate);
                    else follow(a, mate, 1);
                    return;
                }
            }
            if (tempt(a, Items.wheat, 1.25f)) return;
            if (g.onGround && t >= g.ramReady) {
                EntityLivingBase target = g.nearestRamTarget();
                if (target != null) {
                    ram = new Ram(target, t);
                    ram.lineUp(a);
                } else finish(a, false);
                return;
            }
            if (leap.tick(a, g.voice("long_jump"))) return;
            wander(a, LAND, RandomPos.Where.LAND, 1);
        }
    }

    @Override
    protected String getLivingSound() {
        return voice("ambient");
    }

    @Override
    protected String getHurtSound() {
        return voice("hurt");
    }

    @Override
    protected String getDeathSound() {
        return voice("death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("goat.step"), .15f, 1);
    }

    public boolean interact(EntityPlayer p) {
        boolean food = wheat(p.getHeldItem());
        boolean milk = p.getHeldItem() != null && p.getHeldItem()
            .getItem() == Items.bucket;
        boolean result = super.interact(p);
        if (result && !worldObj.isRemote && (food || milk)) playSound(voice(food ? "eat" : "milk"), 1, 1);
        return result;
    }
}
