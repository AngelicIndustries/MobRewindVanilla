package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import industries.angelic.behavioral.core.steer.Ballistics;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.act.Projectiles;
import industries.angelic.mobrewindvanilla.Efr;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.common.Calls;

public final class EntityParched extends Undead {

    public static final Behavior<EntityParched> BEHAVIOR = Undead.<EntityParched>hunter(Mind.LAND, EntityParched::shot)
        .build();

    public EntityParched(World w) {
        super(w);
        setCurrentItemOrArmor(0, new ItemStack(Items.bow));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.maxHealth).setBaseValue(16);
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.movementSpeed).setBaseValue(.25);
    }

    @Override
    int attackInterval(double range) {
        return worldObj.difficultySetting == net.minecraft.world.EnumDifficulty.HARD ? 50 : 70;
    }

    void shot(EntityLivingBase target) {
        playSound(Calls.mob("skeleton.shoot"), 1, 1 / (rand.nextFloat() * .4f + .8f));
        EntityArrow shot = Efr.weaknessArrow(worldObj);
        if (shot == null) {
            Projectiles.arrow(this, target, 1.6f, 3, 1.7);
            return;
        }
        double y = posY + getEyeHeight() - .1;
        Ballistics.Solution aim = Projectiles
            .aim(this, y, target, 1.6f, Projectiles.ARROW_GRAVITY, Projectiles.ARROW_DRAG);
        if (aim == null) return;
        shot.shootingEntity = this;
        shot.canBePickedUp = 0;
        shot.setLocationAndAngles(posX, y, posZ, rotationYaw, rotationPitch);
        shot.setThrowableHeading(aim.vx, aim.vy, aim.vz, 1.6f, 3);
        shot.setDamage(1.7);
        worldObj.spawnEntityInWorld(shot);
    }

    protected Item getDropItem() {
        return Items.bone;
    }

    @Override
    protected String getLivingSound() {
        return Calls.mob("parched.ambient");
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob("parched.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob("parched.death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("parched.step"), .15f, 1);
    }

    @Override
    public boolean getCanSpawnHere() {
        return SpawnRules.builtin(getClass()) ? super.getCanSpawnHere() : SpawnRules.accepts(this);
    }
}
