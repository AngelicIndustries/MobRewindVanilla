package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.core.node.Status;
import industries.angelic.behavioral.core.node.Task;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.Senses;
import industries.angelic.behavioral.vanilla.SquidBehavior;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.client.MobLight;
import industries.angelic.mobrewindvanilla.common.Calls;

public final class EntityGlowSquid extends EntitySquid {

    public static final Behavior<EntitySquid> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel("swim", Nodes.<EntitySquid>action("escape", Escape::new), SquidBehavior.BEHAVIOR.root()))
        .channel(SquidBehavior.SWIM, swimBinding()::createSink)
        .rotationOwnedByMob()
        .walk(WalkProfile.DEFAULT.sinking())
        .build();

    @SuppressWarnings("unchecked")
    private static Behavior.Binding<EntitySquid, float[]> swimBinding() {
        for (Behavior.Binding<EntitySquid, ?> b : SquidBehavior.BEHAVIOR.channels())
            if (b.channel() == SquidBehavior.SWIM) return (Behavior.Binding<EntitySquid, float[]>) b;
        throw new IllegalStateException("Missing squid swim channel");
    }

    private static final class Escape extends Task<EntitySquid> {

        Escape(String p) {
            super(p);
        }

        protected Status onTick(Agent<EntitySquid> a) {
            EntitySquid s = a.host();
            EntityLivingBase attacker = s.getAITarget();
            if (attacker != null && ((EntityGlowSquid) s).darkTicks() > 0
                && Senses.present(attacker)
                && s.isInWater()) {
                double d = s.getDistanceToEntity(attacker);
                if (d > 0.01 && d < 10) {
                    double dx = s.posX - attacker.posX, dy = s.posY - attacker.posY, dz = s.posZ - attacker.posZ;
                    int x = MathHelper.floor_double(s.posX + dx), y = MathHelper.floor_double(s.posY + dy),
                        z = MathHelper.floor_double(s.posZ + dz);
                    if (s.worldObj.blockExists(x, y, z)) {
                        Material medium = s.worldObj.getBlock(x, y, z)
                            .getMaterial();
                        float speed = (float) (3 - Math.max(0, d - 5) / 5) / 20;
                        if (medium == Material.water || medium == Material.air) SquidBehavior.drawToward(
                            s,
                            (float) dx * speed,
                            medium == Material.air ? 0 : (float) dy * speed,
                            (float) dz * speed);
                    }
                }
            }
            return Status.RUNNING;
        }
    }

    public EntityGlowSquid(World w) {
        super(w);
    }

    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, 0);
    }

    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        int depth = Habitat.VANILLA_SEA - Content.squidCeiling;
        return Habitat.seaLevel(worldObj) - y >= depth && worldObj.getBlock(x, y, z)
            .getMaterial() == Material.water
            && worldObj.getFullBlockLightValue(x, y, z) == 0
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty();
    }

    protected void dropFewItems(boolean hit, int looting) {
        dropItem(Content.ink, 1 + rand.nextInt(3) + Math.round(rand.nextFloat() * looting));
    }

    public int darkTicks() {
        return MathHelper.clamp_int(dataWatcher.getWatchableObjectInt(20) - (int) worldObj.getTotalWorldTime(), 0, 100);
    }

    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!super.attackEntityFrom(source, amount)) return false;
        if (!worldObj.isRemote && source.getEntity() instanceof EntityLivingBase) {
            dataWatcher.updateObject(20, (int) worldObj.getTotalWorldTime() + 100);
            worldObj.setEntityState(this, (byte) 61);
            playSound(Calls.mob("glow_squid.squirt"), .4f, 1);
        }
        return true;
    }

    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte state) {
        if (state != 61) {
            super.handleHealthUpdate(state);
            return;
        }
        for (int i = 0; i < 30; i++) worldObj.spawnParticle(
            "reddust",
            posX + rand.nextGaussian() * .42,
            posY + rand.nextDouble(),
            posZ + rand.nextGaussian() * .42,
            .01,
            .82,
            .8);
    }

    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote && darkTicks() == 0 && isInWater()) worldObj.spawnParticle(
            "reddust",
            posX + rand.nextGaussian() * .5,
            posY + rand.nextDouble(),
            posZ + rand.nextGaussian() * .5,
            .01,
            .9,
            .95);
    }

    @SideOnly(Side.CLIENT)
    public int glowLevel() {
        return 10 - Math.min(10, darkTicks());
    }

    // Angelica adds these methods to Entity. Keep its defaults when Supernova is absent.
    @Optional.Method(modid = "supernova")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminance() {
        return MobLight.level(this, glowLevel());
    }

    @Optional.Method(modid = "supernova")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminanceRGB() {
        return MobLight.cyan(angelica$getLuminance());
    }

    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender(float partial) {
        int light = super.getBrightnessForRender(partial);
        return (light & 0xffff0000) | Math.max(light & 65535, glowLevel() * 24);
    }

    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Dim", darkTicks());
    }

    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        dataWatcher
            .updateObject(20, (int) worldObj.getTotalWorldTime() + MathHelper.clamp_int(tag.getInteger("Dim"), 0, 100));
    }

    @Override
    protected String getLivingSound() {
        return Calls.mob("glow_squid.ambient");
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob("glow_squid.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob("glow_squid.death");
    }
}
