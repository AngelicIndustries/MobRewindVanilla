package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.brain.Memories;
import industries.angelic.behavioral.compat.modern.brain.Targets;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.FlightMotor;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.common.Calls;

public final class EntityAllay extends EntityCreature {

    public static final Behavior<EntityAllay> BEHAVIOR = Mind.brain(Mind.AIR.withRange(48), Delivery::new)
        .motor(
            FlightMotor.of(
                FlightMotor.Profile.thrust(.2f)
                    .brakingVertically()
                    .facingCourse()
                    .withTurnRate(20)))
        .build();
    private java.util.UUID owner;
    private ItemStack sample, cargo;
    private static final float[] THROW_PITCH = { .5625f, .625f, .75f, .9375f, 1, 1, 1.125f, 1.25f, 1.5f, 1.875f, 2,
        2.25f, 2.5f, 3, 3.75f, 4 };
    private int cooldown, regen, noteUntil, pickupAfter, nextCall;
    private int[] jukebox, note;

    public ItemStack sample() {
        return dataWatcher.getWatchableObjectItemStack(21);
    }

    public boolean dancing() {
        return dataWatcher.getWatchableObjectByte(22) != 0;
    }

    public int cooldown() {
        return cooldown;
    }

    public static void hear(World world, int x, int y, int z, boolean record) {
        double range = record ? 10 : 16;
        net.minecraft.util.AxisAlignedBB area = net.minecraft.util.AxisAlignedBB
            .getBoundingBox(x, y, z, x + 1, y + 1, z + 1)
            .expand(range, range, range);
        for (Object o : world.getEntitiesWithinAABB(EntityAllay.class, area)) {
            EntityAllay e = (EntityAllay) o;
            if (e.getDistanceSq(x + .5, y + .5, z + .5) > range * range) continue;
            if (record) e.jukebox = new int[] { x, y, z };
            else if (e.note == null || e.noteUntil <= e.ticksExisted
                || e.note[0] == x && e.note[1] == y && e.note[2] == z) {
                    e.note = new int[] { x, y, z };
                    e.noteUntil = e.ticksExisted + 600;
                }
        }
    }

    private boolean near(int[] pos, net.minecraft.block.Block block, double range) {
        return pos != null && getDistanceSq(pos[0] + .5, pos[1] + .5, pos[2] + .5) <= range * range
            && worldObj.blockExists(pos[0], pos[1], pos[2])
            && worldObj.getBlock(pos[0], pos[1], pos[2]) == block;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (cooldown > 0) cooldown--;
        if (++regen >= 10) {
            regen = 0;
            if (getHealth() < getMaxHealth()) heal(1);
        }
        if (jukebox != null) {
            boolean active = hurtTime == 0 && !isBurning()
                && near(jukebox, net.minecraft.init.Blocks.jukebox, 10)
                && worldObj.getBlockMetadata(jukebox[0], jukebox[1], jukebox[2]) > 0;
            if (dancing() != active) dataWatcher.updateObject(22, (byte) (active ? 1 : 0));
            if (!active) jukebox = null;
        }
        if (note != null && (noteUntil <= ticksExisted || Math.abs(Math.floor(posX) - note[0]) > 1024
            || Math.abs(Math.floor(posY) - note[1]) > 1024
            || Math.abs(Math.floor(posZ) - note[2]) > 1024
            || !worldObj.blockExists(note[0], note[1], note[2])
            || worldObj.getBlock(note[0], note[1], note[2]) != net.minecraft.init.Blocks.noteblock)) note = null;
    }

    // Count natural spawns against the group used by the biome entry.
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.creature : super.isCreatureType(type, false);
    }

    public EntityAllay(World w) {
        super(w);
        setSize(.5f, .65f);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.movementSpeed).setBaseValue(.1);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, (byte) 0);
        dataWatcher.addObjectByDataType(21, 5);
        dataWatcher.addObject(22, (byte) 0);
    }

    private void loaded(ItemStack item) {
        cargo = item;
        dataWatcher.updateObject(20, (byte) (item == null ? 0 : 1));
    }

    public boolean isAIEnabled() {
        return true;
    }

    protected boolean canDespawn() {
        return false;
    }

    protected void fall(float d) {}

    public void moveEntityWithHeading(float s, float f) {
        double drag = isInWater() ? .8 : handleLavaMovement() ? .5 : .91;
        FlightMotor.travel(this, drag, drag);
        industries.angelic.behavioral.entity.MobLocomotion.updateHorizontalGait(this);
    }

    public boolean interact(EntityPlayer p) {
        if (!isEntityAlive()) return false;
        ItemStack held = p.getHeldItem();
        if (dancing() && cooldown == 0
            && held != null
            && held.getItem() == industries.angelic.mobrewindvanilla.Efr.amethyst) {
            if (!worldObj.isRemote) {
                EntityAllay child = new EntityAllay(worldObj);
                child.copyLocationAndAnglesFrom(this);
                child.func_110163_bv();
                if (worldObj.spawnEntityInWorld(child)) {
                    child.cooldown = cooldown = 6000;
                    Content.consume(p);
                    worldObj.setEntityState(this, (byte) 18);
                    playSound(Calls.SOUNDS + ":block.amethyst_block.chime", 2, 1);
                }
            }
            return true;
        }
        if (sample() == null && held != null) {
            if (!worldObj.isRemote) {
                owner = p.getUniqueID();
                sample = held.copy();
                sample.stackSize = 1;
                dataWatcher.updateObject(21, sample.copy());
                Content.consume(p);
                playSound(Calls.mob("allay.item_given"), 2, 1);
            }
            return true;
        }
        if (held == null && sample() != null) {
            if (!worldObj.isRemote) {
                ItemStack returned = sample;
                sample = null;
                owner = null;
                dataWatcher.updateObject(21, null);
                playSound(Calls.mob("allay.item_taken"), 2, 1);
                give(p, returned);
                if (cargo != null) {
                    ItemStack collected = cargo;
                    loaded(null);
                    entityDropItem(collected, getEyeHeight() - .3f);
                }
            }
            return true;
        }
        return super.interact(p);
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void handleHealthUpdate(byte state) {
        if (state != 18) {
            super.handleHealthUpdate(state);
            return;
        }
        for (int i = 0; i < 3; i++) worldObj
            .spawnParticle("heart", posX + rand.nextFloat() - .5, posY + .6, posZ + rand.nextFloat() - .5, 0, .04, 0);
    }

    private void give(EntityPlayer p, ItemStack stack) {
        if (!p.inventory.addItemStackToInventory(stack)) p.dropPlayerItemWithRandomChoice(stack, false);
    }

    boolean bound() {
        return owner != null;
    }

    public boolean carrying() {
        return dataWatcher.getWatchableObjectByte(20) != 0;
    }

    public boolean attackEntityFrom(DamageSource src, float damage) {
        if (src.getEntity() instanceof EntityPlayer p && p.getUniqueID()
            .equals(owner)) return false;
        return super.attackEntityFrom(src, damage);
    }

    protected void dropFewItems(boolean hit, int looting) {
        if (cargo != null) entityDropItem(cargo, 0);
        if (sample != null) entityDropItem(sample, 0);
        sample = null;
        loaded(null);
    }

    public void writeEntityToNBT(NBTTagCompound n) {
        super.writeEntityToNBT(n);
        n.setInteger("PickupCooldown", Math.max(0, pickupAfter - ticksExisted));
        n.setInteger("DuplicateCooldown", cooldown);
        if (note != null) {
            n.setIntArray("Note", note);
            n.setInteger("NoteTime", noteUntil - ticksExisted);
        }
        if (sample != null && owner != null) {
            n.setString("HelperOwner", owner.toString());
            n.setTag("Sample", sample.writeToNBT(new NBTTagCompound()));
        }
        if (cargo != null) n.setTag("Delivery", cargo.writeToNBT(new NBTTagCompound()));
    }

    public void readEntityFromNBT(NBTTagCompound n) {
        super.readEntityFromNBT(n);
        pickupAfter = ticksExisted + n.getInteger("PickupCooldown");
        cooldown = n.getInteger("DuplicateCooldown");
        note = null;
        owner = null;
        if (n.getIntArray("Note").length == 3) {
            note = n.getIntArray("Note");
            noteUntil = ticksExisted + n.getInteger("NoteTime");
        }
        sample = ItemStack.loadItemStackFromNBT(n.getCompoundTag("Sample"));
        loaded(ItemStack.loadItemStackFromNBT(n.getCompoundTag("Delivery")));
        if (sample != null) try {
            owner = java.util.UUID.fromString(n.getString("HelperOwner"));
        } catch (IllegalArgumentException bad) {
            sample = null;
            owner = null;
        }
        dataWatcher.updateObject(21, sample == null ? null : sample.copy());
    }

    private static final class Delivery extends Mind<EntityAllay> {

        // Allay.travelFlying uses its current speed for both input and air acceleration.
        // A thrust profile of 0.2 supplies the base 0.1 squared. The ordinary hover
        // profile's 0.02 air factor falls below 1.7's velocity cutoff at this speed.
        private static float flight(float modifier) {
            return modifier * modifier;
        }

        int next, unreachable;
        EntityItem target;

        protected void tick(Agent<EntityAllay> a, long now) {
            EntityAllay e = a.host();
            int t = e.ticksExisted;
            if (t < next) return;
            next = t + 6
                + a.random()
                    .nextInt(5);
            EntityPlayer p = e.owner == null ? null : e.worldObj.func_152378_a(e.owner);
            if (p != null && (!p.isEntityAlive() || e.getDistanceSqToEntity(p) >= 4096)) p = null;
            if (e.hurtTime > 0 || e.isBurning()) {
                Vec3 v = RandomPos.hover(e, 6, 4, 0, 0, (float) Math.PI, 4, 1);
                if (v != null) go(a, Targets.Position.at(v.xCoord, v.yCoord, v.zCoord), flight(2.5f));
                return;
            }
            if (e.sample == null || e.cargo != null && p == null && e.note == null) {
                target = null;
                next = t + 28;
                if (!a.memory()
                    .has(Memories.WALK_TARGET)) {
                    Vec3 v = RandomPos.hover(e, 6, 4, 0, 0, (float) Math.PI, 4, 1);
                    if (v != null) go(a, Targets.Position.at(v.xCoord, v.yCoord, v.zCoord), 1);
                }
                return;
            }

            if (e.cargo != null) {
                int[] block = e.note;
                double x = block == null ? p.posX : block[0] + .5;
                double y = block == null ? p.posY + p.getEyeHeight() : block[1] + 1.5;
                double z = block == null ? p.posZ : block[2] + .5;
                if (e.getDistanceSq(x, y - e.getEyeHeight(), z) < 9) {
                    a.memory()
                        .remove(Memories.WALK_TARGET);
                    if (e.toss(x, y + 1, z)) next = t + 1;
                } else if (block == null) follow(a, p, flight(2.25f));
                else go(a, Targets.Position.at(x, y, z), flight(2.25f));
                return;
            }

            if (t >= unreachable && t >= e.pickupAfter
                && e.worldObj.getGameRules()
                    .getGameRuleBooleanValue("mobGriefing")) {
                if (!valid(e, target) || !matches(e, target) || e.getDistanceSqToEntity(target) >= 1024)
                    target = find(e);
                if (target != null) {
                    if (e.boundingBox.expand(1, 1, 1)
                        .intersectsWith(target.boundingBox) && e.canEntityBeSeen(target)) {
                        ItemStack stack = target.getEntityItem();
                        int count = Math.min(stack.stackSize, stack.getMaxStackSize());
                        e.loaded(stack.splitStack(count));
                        e.onItemPickup(target, count);
                        if (stack.stackSize == 0) target.setDead();
                        else target.setEntityItemStack(stack);
                        target = null;
                        a.memory()
                            .remove(Memories.WALK_TARGET);
                        next = t + 1;
                    } else if (a.memory()
                        .has(Memories.CANT_REACH_WALK_TARGET_SINCE)) {
                            a.memory()
                                .remove(Memories.CANT_REACH_WALK_TARGET_SINCE);
                            unreachable = t + 110;
                            target = null;
                        } else follow(a, target, flight(1.75f));
                    return;
                }
            }
            if (e.note != null) {
                int[] b = e.note;
                if (e.getDistanceSq(b[0] + .5, b[1] + 1.5, b[2] + .5) > 16)
                    go(a, Targets.Position.at(b[0] + .5, b[1] + 1.5, b[2] + .5), flight(2.25f));
            } else if (p != null && e.getDistanceSqToEntity(p) > 16) follow(a, p, flight(2.25f));
        }

        private EntityItem find(EntityAllay e) {
            EntityItem best = null;
            double range = 1024;
            for (Object o : e.worldObj.getEntitiesWithinAABB(EntityItem.class, e.boundingBox.expand(32, 16, 32))) {
                EntityItem item = (EntityItem) o;
                double distance = e.getDistanceSqToEntity(item);
                if (distance < range && !item.isDead && matches(e, item) && e.canEntityBeSeen(item)) {
                    best = item;
                    range = distance;
                }
            }
            return best;
        }

        private static boolean matches(EntityAllay e, EntityItem item) {
            ItemStack s = item.getEntityItem();
            if (item.delayBeforeCanPickup > 0 || s.stackSize <= 0 || s.getItem() != e.sample.getItem()) return false;
            if (s.getItem() instanceof net.minecraft.item.ItemPotion)
                return s.isItemEqual(e.sample) && java.util.Objects.equals(
                    s.hasTagCompound() ? s.getTagCompound()
                        .getTag("CustomPotionEffects") : null,
                    e.sample.hasTagCompound() ? e.sample.getTagCompound()
                        .getTag("CustomPotionEffects") : null);
            // Flattened blocks such as wool colors are distinct items in modern Java.
            return !s.getHasSubtypes() || s.getItemDamage() == e.sample.getItemDamage();
        }
    }

    private boolean toss(double x, double y, double z) {
        ItemStack one = cargo.copy();
        one.stackSize = 1;
        EntityItem drop = new EntityItem(worldObj, posX, posY + getEyeHeight() - .2, posZ, one);
        Vec3 aim = Vec3.createVectorHelper(x - posX, y - posY, z - posZ)
            .normalize();
        drop.addVelocity(
            .2 * aim.xCoord - drop.motionX,
            .3 * aim.yCoord - drop.motionY,
            .2 * aim.zCoord - drop.motionZ);
        drop.delayBeforeCanPickup = 10;
        if (!worldObj.spawnEntityInWorld(drop)) return false;
        if (--cargo.stackSize == 0) loaded(null);
        pickupAfter = ticksExisted + 60;
        if (ticksExisted >= nextCall && rand.nextFloat() < .9f) {
            nextCall = ticksExisted + 7;
            playSound(Calls.mob("allay.item_thrown"), 1, THROW_PITCH[rand.nextInt(THROW_PITCH.length)]);
        }
        return true;
    }

    @Override
    protected String getLivingSound() {
        return Calls.mob(sample() == null ? "allay.ambient_without_item" : "allay.ambient_with_item");
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob("allay.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob("allay.death");
    }

    @Override
    public boolean getCanSpawnHere() {
        return SpawnRules.builtin(getClass()) ? super.getCanSpawnHere() : SpawnRules.accepts(this);
    }
}
