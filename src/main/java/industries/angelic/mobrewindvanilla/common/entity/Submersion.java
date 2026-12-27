package industries.angelic.mobrewindvanilla.common.entity;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Only ordinary vanilla zombies participate. Do not replace other mods' subclasses. */
public final class Submersion {

    private final Map<EntityZombie, Integer> wet = new WeakHashMap<>();

    @SubscribeEvent
    public void update(LivingEvent.LivingUpdateEvent event) {
        if (event.entityLiving.getClass() != EntityZombie.class || event.entityLiving.worldObj.isRemote) return;
        EntityZombie z = (EntityZombie) event.entityLiving;
        if (!z.isEntityAlive() || z.isVillager()
            || z.isConverting()
            || z.ridingEntity != null
            || z.riddenByEntity != null) return;
        int ticks = wet.getOrDefault(z, 0);
        if (z.isInsideOfMaterial(Material.water)) z.setAir(300);
        else if (ticks < 600) {
            if (ticks > 0) wet.remove(z);
            return;
        }
        if (++ticks < 900) {
            wet.put(z, ticks);
            return;
        }
        EntityDrowned d = new EntityDrowned(z.worldObj);
        d.copyLocationAndAnglesFrom(z);
        d.young(z.isChild());
        if (z.isNoDespawnRequired()) d.func_110163_bv();
        if (z.hasCustomNameTag()) d.setCustomNameTag(z.getCustomNameTag());
        d.setHealth(z.getHealth());
        d.setCanPickUpLoot(z.canPickUpLoot());
        NBTTagCompound saved = new NBTTagCompound();
        z.writeEntityToNBT(saved);
        d.inheritEquipment(saved);
        if (z.worldObj.spawnEntityInWorld(d)) {
            wet.remove(z);
            d.playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("zombie.converted_to_drowned"), 1, 1);
            z.setDead();
        } else wet.put(z, 800);
    }
}
