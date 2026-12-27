package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import industries.angelic.behavioral.core.steer.Ballistics;
import industries.angelic.behavioral.entity.act.Projectiles;

public final class EntityVolley extends EntityThrowable {

    public static final int SPIT = 0, ICE = 1;

    public EntityVolley(World w) {
        super(w);
    }

    public EntityVolley(EntityLivingBase from, int kind) {
        super(from.worldObj, from);
        dataWatcher.updateObject(20, kind);
    }

    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, 0);
    }

    public int kind() {
        return dataWatcher.getWatchableObjectInt(20);
    }

    static void shoot(EntityLiving from, EntityLivingBase to, int kind) {
        EntityVolley shot = new EntityVolley(from, kind);
        float speed = kind == SPIT ? 1.5f : 1.35f;
        Ballistics.Solution aim = Projectiles.aim(from, shot.posY, to, speed, .03, .99);
        if (aim == null) return;
        shot.setThrowableHeading(aim.vx, aim.vy, aim.vz, speed, 1);
        from.worldObj.spawnEntityInWorld(shot);
        from.playSound(
            kind == ICE ? industries.angelic.mobrewindvanilla.common.Calls.mob("frostbite.throw")
                : industries.angelic.mobrewindvanilla.common.Calls.mob("llama.spit"),
            1,
            1);
    }

    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        if (hit.entityHit instanceof EntityLivingBase target && target != getThrower()) {
            if (target.attackEntityFrom(
                DamageSource.causeThrownDamage(this, getThrower()),
                kind() == SPIT ? 1
                    : Math.max(
                        1,
                        Math.round(
                            (float) Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ) * 1.5f)))
                && kind() == ICE) {
                if (getThrower() != null)
                    industries.angelic.behavioral.entity.act.Fling.awayFrom(target, getThrower(), .32, .12);
                chill(target);
            }
        }
        if (kind() == ICE) {
            playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("ice_ball.break"), .6f, 1.4f);
            worldObj.setEntityState(this, (byte) 3);
        }
        setDead();
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void handleHealthUpdate(byte state) {
        if (state != 3) {
            super.handleHealthUpdate(state);
            return;
        }
        for (int n = 0; n < 9; n++) worldObj
            .spawnParticle("snowballpoof", posX, posY, posZ, rand.nextGaussian() * .1, .08, rand.nextGaussian() * .1);
    }

    private static final class Cold {

        static final Potion effect = find();

        private static Potion find() {
            for (Potion effect : Potion.potionTypes) {
                if (effect != null && "potion.uraltezauber.frost".equals(effect.getName())) return effect;
            }
            return Potion.moveSlowdown;
        }
    }

    static void chill(EntityLivingBase target) {
        if (target instanceof EntityFrostbite || target.isBurning()) return;
        for (int slot = 1; slot <= 4; slot++) {
            net.minecraft.item.ItemStack equipped = target.getEquipmentInSlot(slot);
            if (equipped != null && equipped.getItem() instanceof net.minecraft.item.ItemArmor armor
                && armor.getArmorMaterial() == net.minecraft.item.ItemArmor.ArmorMaterial.CLOTH) return;
        }
        target.addPotionEffect(new PotionEffect(Cold.effect.id, 90, Cold.effect == Potion.moveSlowdown ? 1 : 0));
    }

    public void writeEntityToNBT(NBTTagCompound n) {
        super.writeEntityToNBT(n);
        n.setInteger("Kind", kind());
    }

    public void readEntityFromNBT(NBTTagCompound n) {
        super.readEntityFromNBT(n);
        int saved = n.getInteger("Kind");
        if (saved != SPIT && saved != ICE) setDead();
        else dataWatcher.updateObject(20, saved);
    }
}
