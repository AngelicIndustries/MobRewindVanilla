package industries.angelic.mobrewindvanilla.common.entity;

import static industries.angelic.behavioral.compat.modern.brain.Memories.CANT_REACH_WALK_TARGET_SINCE;
import static industries.angelic.behavioral.compat.modern.brain.Memories.LOOK_TARGET;
import static industries.angelic.behavioral.compat.modern.brain.Memories.WALK_TARGET;
import static net.minecraftforge.common.BiomeDictionary.Type.END;
import static net.minecraftforge.common.BiomeDictionary.Type.HOT;
import static net.minecraftforge.common.BiomeDictionary.Type.JUNGLE;
import static net.minecraftforge.common.BiomeDictionary.Type.SAVANNA;
import static net.minecraftforge.common.BiomeDictionary.Type.SNOWY;

import java.util.ArrayDeque;
import java.util.UUID;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.brain.Targets;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.core.nav.Path;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.DolphinMotor;
import industries.angelic.behavioral.entity.SwitchMotor;
import industries.angelic.behavioral.entity.act.BlockEdits;
import industries.angelic.behavioral.entity.act.Fling;
import industries.angelic.behavioral.entity.act.Teleport;
import industries.angelic.behavioral.vanilla.ai.PathMover;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.Efr;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.client.MobLight;
import industries.angelic.mobrewindvanilla.common.Calls;
import industries.angelic.mobrewindvanilla.common.block.Frogspawn;

public class EntityFrog extends EntityAnimal {

    public static final Behavior<EntityFrog> BEHAVIOR = Mind.brain(Mind.SHORE, FrogMind::new)
        .motor(
            SwitchMotor.steering(
                EntityFrog::isInWater,
                DolphinMotor.of(
                    DolphinMotor.Profile.dolphin()
                        .withPitchTurn(85))))
        .walk(
            industries.angelic.behavioral.core.motion.WalkProfile.VANILLA.withTurnRate(10)
                .withAlignment(10, 60)
                .withHead(35, 90, 75))
        .build();
    public static final int TONGUE_TICKS = 10;
    private int tongueStart, floatTicks, blinkTicks, nextBlink;
    private boolean carrying;

    public EntityFrog(World w) {
        super(w);
        setSize(.5f, .5f);
        stepHeight = 1;
    }

    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, 0);
        dataWatcher.addObject(21, -1);
        dataWatcher.addObject(22, 0);
        dataWatcher.addObject(23, (byte) 0);
        dataWatcher.addObject(24, 0f);
        dataWatcher.addObject(25, 0);
        dataWatcher.addObject(26, 0);
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1);
    }

    @Override
    public int getTalkInterval() {
        return 160;
    }

    public boolean canBreatheUnderwater() {
        return true;
    }

    public boolean isAIEnabled() {
        return true;
    }

    protected void fall(float amount) {
        super.fall(Math.max(0, amount - 5));
    }

    private static final net.minecraft.entity.ai.attributes.AttributeModifier LAND_SPEED = new net.minecraft.entity.ai.attributes.AttributeModifier(
        java.util.UUID.fromString("7a0512b3-9a24-475f-9f15-8decf2a24135"),
        "Frog land control",
        -.9,
        2).setSaved(false);

    void startLeap() {
        dataWatcher.updateObject(23, (byte) 1);
    }

    void glowAfterMeal(int ticks, int rgb) {
        dataWatcher.updateObject(26, rgb);
        dataWatcher.updateObject(25, (int) worldObj.getTotalWorldTime() + ticks);
    }

    public int glowTicks() {
        return Math.max(0, dataWatcher.getWatchableObjectInt(25) - (int) worldObj.getTotalWorldTime());
    }

    public int mealColor() {
        return glowTicks() > 0 ? dataWatcher.getWatchableObjectInt(26) : 0;
    }

    private int mealLight() {
        int rgb = mealColor();
        return Math.max(rgb >> 8, Math.max(rgb >> 4 & 15, rgb & 15));
    }

    public int blinkTicks() {
        return blinkTicks;
    }

    void blinkAfterMeal(int ticks) {
        blinkTicks = ticks;
        nextBlink = Math.min(ticks, 12 + rand.nextInt(12));
    }

    private void blink() {
        blinkTicks--;
        if (--nextBlink > 0 || tongue() != -1 || leaping() || isRiding() || riddenByEntity != null) return;
        nextBlink = 22 + rand.nextInt(24);
        int y = MathHelper.floor_double(boundingBox.minY);
        for (int i = 0; i < 12; i++) {
            int x = MathHelper.floor_double(posX) + rand.nextInt(13) - 6;
            int z = MathHelper.floor_double(posZ) + rand.nextInt(13) - 6;
            if (!worldObj.blockExists(x, y, z) || getDistanceSq(x + .5, y, z + .5) < 4) continue;
            for (int at = y + 3; at >= y - 3 && at > 0; at--) {
                if (!World.doesBlockHaveSolidTopSurface(worldObj, x, at - 1, z)) continue;
                if (worldObj.isAirBlock(x, at, z) && Teleport.to(this, x + .5, at, z + .5, "mob.endermen.portal")) {
                    fallDistance = 0;
                    return;
                }
                break;
            }
        }
    }

    void floatAfterMeal(int ticks) {
        if (Efr.levitation != null) addPotionEffect(new PotionEffect(Efr.levitation.id, ticks));
        else floatTicks = ticks;
    }

    public boolean floating() {
        return floatTicks > 0 || Efr.levitation != null && isPotionActive(Efr.levitation);
    }

    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender(float partial) {
        int light = super.getBrightnessForRender(partial);
        return (light & 0xffff0000) | Math.max(light & 65535, mealLight() * 16);
    }

    @Optional.Method(modid = "supernova")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminance() {
        return MobLight.level(this, mealLight());
    }

    @Optional.Method(modid = "supernova")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminanceRGB() {
        int level = angelica$getLuminance();
        return level == 0 ? 0 : level == 15 ? 0xFFF : mealColor();
    }

    public boolean leaping() {
        return dataWatcher.getWatchableObjectByte(23) != 0;
    }

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote) {
            if (blinkTicks > 0) blink();
            if (floatTicks > 0) {
                floatTicks--;
                fallDistance = 0;
                motionY += (.05 - motionY) * .2;
                if (!isInWater() && !handleLavaMovement()) motionY += .08;
            }
            net.minecraft.entity.ai.attributes.IAttributeInstance speed = getEntityAttribute(
                SharedMonsterAttributes.movementSpeed);
            boolean land = speed.getModifier(LAND_SPEED.getID()) != null;
            if (isInWater() && land) speed.removeModifier(LAND_SPEED);
            else if (!isInWater() && !land) speed.applyModifier(LAND_SPEED);
            if (leaping() && (onGround || isInWater())) dataWatcher.updateObject(23, (byte) 0);
            if (croaking() && (isInWater() || hurtTime > 0 || tongue() != -1 || isInLove()))
                dataWatcher.updateObject(22, 0);
        }
        super.onLivingUpdate();
        if (worldObj.isRemote && tongue() != -1) {
            // Hold the strike direction even if the pulled slime passes behind the frog.
            renderYawOffset = dataWatcher.getWatchableObjectFloat(24);
        }
    }

    public void moveEntityWithHeading(float strafe, float forward) {
        if (isInWater()) DolphinMotor.travel(this, false);
        else super.moveEntityWithHeading(strafe, forward);
        if (worldObj.isRemote) {
            // Both travel methods can update the vanilla gait. Replace that contribution exactly once.
            double dx = posX - prevPosX, dz = posZ - prevPosZ;
            float drive = leaping() || isRiding() ? 0 : Math.min(1, MathHelper.sqrt_double(dx * dx + dz * dz) * 25);
            float speed = prevLimbSwingAmount + (drive - prevLimbSwingAmount) * .4f;
            limbSwing += speed - limbSwingAmount;
            limbSwingAmount = speed;
        }
    }

    public int variant() {
        return dataWatcher.getWatchableObjectInt(20);
    }

    public boolean croaking() {
        return dataWatcher.getWatchableObjectInt(22) - (int) worldObj.getTotalWorldTime() > 0;
    }

    public int tongue() {
        return dataWatcher.getWatchableObjectInt(21);
    }

    @Override
    public void func_145781_i(int id) {
        super.func_145781_i(id);
        if (id == 21 && tongue() != -1) tongueStart = ticksExisted;
    }

    public float tongueTime(float age) {
        return tongue() == -1 ? 0 : MathHelper.clamp_float(age - tongueStart, 0, TONGUE_TICKS);
    }

    public boolean carrying() {
        return carrying;
    }

    public boolean isBreedingItem(ItemStack food) {
        return !carrying && food != null && food.getItem() == Items.slime_ball;
    }

    public EntityAgeable createChild(EntityAgeable partner) {
        return null;
    }

    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        dataWatcher.updateObject(20, variantFor(Habitat.biome(this)));
        return super.onSpawnWithEgg(data);
    }

    public static int variantFor(BiomeGenBase b) {
        if (Content.climates.containsKey(b.biomeID)) return Content.climates.get(b.biomeID);
        if (BiomeDictionary.isBiomeOfType(b, SNOWY) || BiomeDictionary.isBiomeOfType(b, END)) return 2;
        if (BiomeDictionary.isBiomeOfType(b, HOT) || BiomeDictionary.isBiomeOfType(b, JUNGLE)
            || BiomeDictionary.isBiomeOfType(b, SAVANNA)
            || b.biomeName.toLowerCase(java.util.Locale.ROOT)
                .contains("mangrove"))
            return 1;
        return 0;
    }

    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Variant", variant());
        tag.setBoolean("Clutch", carrying);
        if (glowTicks() > 0) {
            tag.setInteger("MealGlow", glowTicks());
            tag.setInteger("MealColor", mealColor());
        }
        if (blinkTicks > 0) {
            tag.setInteger("EndermiteBlinks", blinkTicks);
            tag.setInteger("NextBlink", nextBlink);
        }
        if (floatTicks > 0) tag.setInteger("PixieFloat", floatTicks);
    }

    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        dataWatcher.updateObject(20, MathHelper.clamp_int(tag.getInteger("Variant"), 0, 2));
        carrying = tag.getBoolean("Clutch");
        glowAfterMeal(MathHelper.clamp_int(tag.getInteger("MealGlow"), 0, 72000), tag.getInteger("MealColor") & 4095);
        blinkTicks = MathHelper.clamp_int(tag.getInteger("EndermiteBlinks"), 0, 72000);
        nextBlink = MathHelper.clamp_int(tag.getInteger("NextBlink"), 1, 45);
        floatTicks = MathHelper.clamp_int(tag.getInteger("PixieFloat"), 0, 72000);
    }

    public boolean eating(EntityLivingBase prey) {
        return tongue() == prey.getEntityId();
    }

    private static final class FrogMind extends Mind<EntityFrog> {

        private static final double REACH = 1.75;
        private int search, timeout, layAt, panic, findLand, forgetAt;
        private PathMover probe;
        private final ArrayDeque<UUID> unreachable = new ArrayDeque<>(5);
        private final LongJump leap = new LongJump(4, 2, 100, 40);
        private EntityLiving prey;
        private int[] pool;
        private EntityFrog mate;
        private int paired;

        private void release(Agent<EntityFrog> a) {
            EntityFrog f = a.host();
            if (f.tongue() != -1) f.dataWatcher.updateObject(21, -1);
            prey = null;
            a.memory()
                .remove(WALK_TARGET);
            a.memory()
                .remove(LOOK_TARGET);
            a.memory()
                .remove(CANT_REACH_WALK_TARGET_SINCE);
        }

        protected void stop(Agent<EntityFrog> a, long now) {
            release(a);
        }

        // Aim the path at the ground beneath hovering or hopping prey, not a node in midair.
        private double approachY() {
            double feet = prey.boundingBox.minY;
            if (prey.onGround || prey.isInWater()) return feet;
            int x = MathHelper.floor_double(prey.posX), z = MathHelper.floor_double(prey.posZ);
            for (int y = MathHelper.floor_double(feet); y > 0 && feet - y < REACH; y--) {
                if (World.doesBlockHaveSolidTopSurface(prey.worldObj, x, y - 1, z)) return y;
            }
            return feet;
        }

        private boolean canReach(Agent<EntityFrog> a) {
            if (a.host()
                .getDistanceSqToEntity(prey) < REACH * REACH) return true;
            if (probe == null) probe = new PathMover(SHORE);
            Path path = probe.pathNow(a, "frog/tongue", prey.posX, approachY(), prey.posZ);
            probe.clear();
            if (path == null || path.length() == 0) return false;
            int end = path.length() - 1;
            return prey.getDistanceSq(path.centerX(end), path.centerY(end), path.centerZ(end)) < REACH * REACH;
        }

        private void skip(Agent<EntityFrog> a, int t) {
            if (unreachable.size() == 5) unreachable.removeFirst();
            unreachable.addLast(prey.getUniqueID());
            forgetAt = t + 100;
            release(a);
            search = t + 1;
        }

        private void hunt(Agent<EntityFrog> a, EntityFrog f, int t) {
            if (!valid(f, prey) || !FrogDiet.accepts(prey)) {
                release(a);
                return;
            }
            double distance = f.getDistanceToEntity(prey);
            if (distance < REACH && f.canEntityBeSeen(prey)) {
                double dx = f.posX - prey.posX, dy = f.posY - prey.posY, dz = f.posZ - prey.posZ;
                float yaw = dx * dx + dz * dz < 1e-8 ? f.renderYawOffset : (float) Math.toDegrees(Math.atan2(dx, -dz));
                f.dataWatcher.updateObject(24, yaw);
                f.dataWatcher.updateObject(21, prey.getEntityId());
                a.memory()
                    .remove(WALK_TARGET);
                a.memory()
                    .setFor(LOOK_TARGET, Targets.Position.at(prey.posX, prey.posY, prey.posZ), TONGUE_TICKS);
                double pull = distance < 1e-5 ? 0 : .75 / distance;
                Fling.launch(prey, dx * pull, dy * pull, dz * pull);
                f.playSound(Calls.mob("frog.tongue"), 2, 1);
                return;
            }
            boolean failed = a.memory()
                .has(CANT_REACH_WALK_TARGET_SINCE);
            if (t >= timeout || failed) {
                skip(a, t);
            } else if (t >= search) {
                go(a, Targets.Position.at(prey.posX, approachY(), prey.posZ), 2);
                a.memory()
                    .setFor(LOOK_TARGET, Targets.Position.of(prey), 12);
                search = t + 11;
            }
        }

        private void swallow(Agent<EntityFrog> a, EntityFrog f, int t) {
            int elapsed = t - f.tongueStart;
            // Six catch ticks precede the bite. The mouth finishes closing even after the prey is gone.
            if (prey != null && elapsed >= 7) {
                if (valid(f, prey) && FrogDiet.accepts(prey)) {
                    f.playSound(Calls.mob("frog.eat"), 2, 1);
                    if (prey.attackEntityFrom(DamageSource.causeMobDamage(f), 10) && prey.getHealth() <= 0) {
                        FrogDiet.eaten(f, prey);
                        prey.setDead();
                    }
                }
                prey = null;
            }
            if (elapsed > TONGUE_TICKS) {
                release(a);
                search = t + 1;
            }
        }

        protected void tick(Agent<EntityFrog> a, long now) {
            EntityFrog f = a.host();
            int t = f.ticksExisted;
            if (f.hurtTime > 0) {
                if (prey != null || f.tongue() != -1) release(a);
                if (leap.busy()) leap.reset(f);
                if (t >= panic) {
                    Vec3 safe = RandomPos.find(f, SHORE, 6, 4, RandomPos.Where.ANY);
                    if (safe != null) go(a, Targets.Position.at(safe.xCoord, safe.yCoord, safe.zCoord), 2);
                    panic = t + 100;
                }
                return;
            }
            if (leap.busy() && leap.tick(a, Calls.mob("frog.long_jump"))) return;
            if (f.tongue() != -1) {
                swallow(a, f, t);
                return;
            }
            if (prey != null) {
                hunt(a, f, t);
                return;
            }
            if (f.carrying) {
                lay(a, f, t);
                return;
            }
            if (t < search) return;
            search = t + 11
                + a.random()
                    .nextInt(8);
            if (f.isInLove()) {
                if (!valid(f, mate) || !mate.isInLove()) {
                    mate = nearest(f, EntityFrog.class, 9, f::canMateWith);
                    paired = t;
                }
                if (mate != null) {
                    if (f.getDistanceSqToEntity(mate) < 6 && t - paired >= 50) {
                        f.carrying = true;
                        f.setGrowingAge(6000);
                        mate.setGrowingAge(6000);
                        f.resetInLove();
                        mate.resetInLove();
                        mate = null;
                        a.memory()
                            .remove(WALK_TARGET);
                    } else follow(a, mate, 1);
                    return;
                }
            }
            if (tempt(a, Items.slime_ball, 1.25f)) {
                if (f.croaking()) f.dataWatcher.updateObject(22, 0);
                return;
            }
            if (f.croaking()) return;
            if (!unreachable.isEmpty() && t >= forgetAt) unreachable.clear();
            prey = nearest(
                f,
                EntityLiving.class,
                10,
                s -> FrogDiet.accepts(s) && !unreachable.contains(s.getUniqueID()) && f.canEntityBeSeen(s));
            if (prey != null) {
                if (!canReach(a)) {
                    skip(a, t);
                    return;
                }
                a.memory()
                    .remove(CANT_REACH_WALK_TARGET_SINCE);
                timeout = t + 100;
                search = t;
                hunt(a, f, t);
                return;
            }
            if (f.isInWater()) {
                if (!a.memory()
                    .has(WALK_TARGET) && t >= findLand) {
                    findLand = t + 100
                        + a.random()
                            .nextInt(40);
                    Vec3 shore = RandomPos.find(f, SHORE, 8, 3, RandomPos.Where.LAND);
                    if (shore != null) {
                        go(a, Targets.Position.at(shore.xCoord, shore.yCoord, shore.zCoord), 1.5f);
                        return;
                    }
                }
                wander(a, SHORE, RandomPos.Where.WATER, .75f);
                return;
            }
            if (!f.onGround || f.croaking()
                || leap.tick(a, Calls.mob("frog.long_jump"))
                || a.memory()
                    .has(WALK_TARGET))
                return;
            int idle = a.random()
                .nextInt(7);
            if (idle >= 4) {
                f.dataWatcher.updateObject(22, (int) f.worldObj.getTotalWorldTime() + 60);
                return;
            }
            if (idle >= 2) return;
            if (idle == 1) {
                net.minecraft.entity.player.EntityPlayer p = f.worldObj.getClosestPlayerToEntity(f, 6);
                if (p != null && f.getDistanceSqToEntity(p) > 9 && f.canEntityBeSeen(p)) {
                    follow(a, p, 1);
                    return;
                }
            }
            wander(a, LAND, RandomPos.Where.LAND, 1);
        }

        private void lay(Agent<EntityFrog> a, EntityFrog f, int t) {
            if (t < layAt) return;
            World w = f.worldObj;
            if (pool == null) {
                pool = BlockEdits.nearest(f, 8, 3, p -> Frogspawn.site(w, p[0], p[1] + 1, p[2]));
                if (pool == null) {
                    layAt = t + 100
                        + a.random()
                            .nextInt(60);
                    wander(a, SHORE, RandomPos.Where.ANY, 1);
                    return;
                }
                timeout = t + 180;
            }
            int x = pool[0], y = pool[1] + 1, z = pool[2];
            if (t > timeout || !Frogspawn.site(w, x, y, z)) {
                pool = null;
                layAt = t + 110;
                return;
            }
            if (f.getDistanceSq(x + .5, y, z + .5) < 3.1) {
                if (w.setBlock(x, y, z, Content.spawn)) {
                    f.carrying = false;
                    f.playSound(Calls.mob("frog.lay_spawn"), 1, 1);
                    pool = null;
                    a.memory()
                        .remove(WALK_TARGET);
                }
            } else if (!a.memory()
                .has(WALK_TARGET)) go(a, Targets.Position.at(x + .5, y - 1, z + .5), 1.25f);
            layAt = t + 12;
        }
    }

    @Override
    protected String getLivingSound() {
        if (!onGround || tongue() != -1 || isInWater()) return null;
        if (leaping()) return null;
        return Calls.mob("frog.ambient");
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob("frog.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob("frog.death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("frog.step"), .15f, 1);
    }

    @Override
    public boolean getCanSpawnHere() {
        return SpawnRules.builtin(getClass()) ? super.getCanSpawnHere() : SpawnRules.accepts(this);
    }
}
