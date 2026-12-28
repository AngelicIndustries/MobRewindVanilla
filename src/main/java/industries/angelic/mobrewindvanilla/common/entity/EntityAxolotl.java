package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.brain.Memories;
import industries.angelic.behavioral.compat.modern.brain.Targets;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.DolphinMotor;
import industries.angelic.behavioral.entity.SwitchMotor;
import industries.angelic.behavioral.vanilla.ai.Mate;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.common.Calls;
import industries.angelic.mobrewindvanilla.common.item.CreatureBucket;

public final class EntityAxolotl extends Grazer {

    public static final Behavior<EntityAxolotl> BEHAVIOR = Mind.brain(Mind.SHORE, Hunt::new)
        .motor(
            SwitchMotor.steering(
                EntityAxolotl::isInWater,
                DolphinMotor.of(
                    DolphinMotor.Profile.dolphin()
                        .withPitchTurn(85)
                        .holdingDepth())))
        .build();
    private int airLeft = 6000;
    private EntityLivingBase hunting;
    private int huntingUntil;

    private void assist() {
        if (hunting == null) return;
        if (hunting.isEntityAlive() && ticksExisted < huntingUntil) return;
        if (hunting.getHealth() <= 0 && hunting.getAITarget() instanceof EntityPlayer p
            && p.isEntityAlive()
            && getDistanceSqToEntity(p) <= 400) {
            PotionEffect regen = p.getActivePotionEffect(Potion.regeneration);
            int duration = regen == null ? 0 : regen.getDuration();
            if (duration < 2400)
                p.addPotionEffect(new PotionEffect(Potion.regeneration.id, Math.min(2400, duration + 100), 0));
            p.removePotionEffect(Potion.digSlowdown.id);
        }
        hunting = null;
    }

    // Count natural spawns against the group used by the biome entry.
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.waterCreature : super.isCreatureType(type, false);
    }

    public EntityAxolotl(World w) {
        super(w, .75f, .42f);
        stepHeight = 1;
    }

    protected int health() {
        return 14;
    }

    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, rand.nextInt(4));
        dataWatcher.addObject(21, 0);
    }

    public int color() {
        return dataWatcher.getWatchableObjectInt(20);
    }

    public void color(int c) {
        dataWatcher.updateObject(20, MathHelper.clamp_int(c, 0, 4));
    }

    public boolean playingDead() {
        return dataWatcher.getWatchableObjectInt(21) - (int) worldObj.getTotalWorldTime() > 0;
    }

    public boolean canBreatheUnderwater() {
        return true;
    }

    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        return posY < Habitat.seaLevel(worldObj)
            && worldObj
                .getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))
                .getMaterial() == Material.water
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty();
    }

    public EntityAxolotl createChild(EntityAgeable mate) {
        EntityAxolotl child = new EntityAxolotl(worldObj);
        child.color(rand.nextInt(1200) == 0 ? 4 : rand.nextBoolean() ? color() : ((EntityAxolotl) mate).color());
        return child;
    }

    public boolean isBreedingItem(ItemStack s) {
        return s != null && s.getItem() == Items.fish && s.getItemDamage() == 2;
    }

    public boolean interact(EntityPlayer p) {
        return CreatureBucket.capture(p, this, Content.axolotl) || super.interact(p);
    }

    public void moveEntityWithHeading(float s, float f) {
        if (isInWater()) DolphinMotor.travel(this, playingDead());
        else super.moveEntityWithHeading(s, f);
    }

    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) return;
        assist();
        if (isWet()) airLeft = 6000;
        else if (--airLeft <= 0) {
            attackEntityFrom(DamageSource.drown, 2);
            airLeft = 20;
        }
    }

    public boolean attackEntityFrom(DamageSource src, float damage) {
        boolean feign = !worldObj.isRemote && isInWater()
            && damage < getHealth()
            && !playingDead()
            && (src.getEntity() != null || src.getSourceOfDamage() != null)
            && rand.nextInt(3) == 0
            && (rand.nextInt(3) < damage || getHealth() < getMaxHealth() / 2);
        if (!super.attackEntityFrom(src, damage)) return false;
        if (feign && isEntityAlive()) {
            dataWatcher.updateObject(21, (int) worldObj.getTotalWorldTime() + 200);
            addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 0));
            if (src.getEntity() instanceof EntityLiving attacker && attacker.getAttackTarget() == this)
                attacker.setAttackTarget(null);
        }
        return true;
    }

    public void writeEntityToNBT(NBTTagCompound n) {
        super.writeEntityToNBT(n);
        n.setInteger("Morph", color());
        n.setInteger("AirLeft", airLeft);
        n.setInteger("RecoverAt", dataWatcher.getWatchableObjectInt(21));
    }

    public void readEntityFromNBT(NBTTagCompound n) {
        super.readEntityFromNBT(n);
        color(n.getInteger("Morph"));
        if (n.hasKey("AirLeft")) airLeft = n.getInteger("AirLeft");
        dataWatcher.updateObject(21, n.getInteger("RecoverAt"));
    }

    private static final class Hunt extends Mind<EntityAxolotl> {

        int next, hunt, water;

        protected void tick(Agent<EntityAxolotl> a, long now) {
            EntityAxolotl e = a.host();
            int t = e.ticksExisted;
            if (e.playingDead()) {
                a.memory()
                    .remove(Memories.WALK_TARGET);
                return;
            }
            if (t < next) return;
            next = t + 13
                + a.random()
                    .nextInt(8);
            if (!e.isInWater() && t >= water) {
                Vec3 v = RandomPos.nearestWater(e, 6, 3);
                water = t + (v == null ? 110 : 40);
                if (v != null) {
                    go(a, Targets.Position.at(v.xCoord, v.yCoord, v.zCoord), 1);
                    return;
                }
            }
            if (e.isInLove()) {
                EntityAxolotl other = nearest(e, EntityAxolotl.class, 8, e::canMateWith);
                if (other != null) {
                    if (e.getDistanceSqToEntity(other) < 4) Mate.breed(e, other);
                    else follow(a, other, 3);
                    return;
                }
            }
            if (tempt(a, Items.fish)) return;
            if (!e.isChild() && e.isInWater()) {
                EntityLivingBase prey = nearest(e, EntityDrowned.class, 8, Entity::isInWater);
                if (prey == null && t >= hunt) prey = nearest(e, EntitySquid.class, 8, Entity::isInWater);
                if (prey != null) {
                    e.hunting = prey;
                    e.huntingUntil = t + 40;
                    if (e.getDistanceSqToEntity(prey) < 2.5 && e.canEntityBeSeen(prey)) {
                        if (prey.attackEntityFrom(DamageSource.causeMobDamage(e), 2))
                            e.playSound(Calls.mob("axolotl.attack"), 1, 1);
                        if (prey instanceof EntitySquid && !prey.isEntityAlive()) hunt = t + 2400;
                    } else follow(a, prey, 3.5f);
                    return;
                }
            }
            wander(a, SHORE, RandomPos.Where.WATER, 2.4f);
        }
    }

    @Override
    protected String getLivingSound() {
        return Calls.mob(isInWater() ? "axolotl.idle_water" : "axolotl.idle_air");
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob("axolotl.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob("axolotl.death");
    }

    protected String getSwimSound() {
        return Calls.mob("axolotl.swim");
    }

    protected String getSplashSound() {
        return Calls.mob("axolotl.splash");
    }
}
