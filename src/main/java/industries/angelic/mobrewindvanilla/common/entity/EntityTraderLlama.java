package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public final class EntityTraderLlama extends EntityLlama {

    public EntityTraderLlama(World w) {
        super(w);
    }

    private int lastHit, despawn = 47999;

    @Override
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound n) {
        super.writeEntityToNBT(n);
        n.setInteger("DespawnDelay", despawn);
    }

    @Override
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound n) {
        super.readEntityFromNBT(n);
        if (n.hasKey("DespawnDelay")) despawn = n.getInteger("DespawnDelay");
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (getLeashedToEntity() instanceof EntityWanderingTrader && player.getHeldItem() == null) return true;
        return super.interact(player);
    }

    @Override
    protected void updateLeashedState() {
        // Vanilla resolves a saved leash after tracking can start, without sending an attach packet.
        boolean restoring = getLeashed() && getLeashedToEntity() == null;
        super.updateLeashedState();
        if (restoring && getLeashedToEntity() instanceof EntityWanderingTrader trader) setLeashedToEntity(trader, true);
    }

    @Override
    public void onLivingUpdate() {
        // If only the trader reloaded, vanilla still points at its discarded instance.
        if (!worldObj.isRemote && getLeashedToEntity() instanceof EntityWanderingTrader old && old.isDead) {
            EntityWanderingTrader restored = Mind.nearest(
                this,
                EntityWanderingTrader.class,
                10,
                trader -> trader.getUniqueID()
                    .equals(old.getUniqueID()));
            if (restored != null) setLeashedToEntity(restored, true);
        }
        super.onLivingUpdate();
        if (worldObj.isRemote) return;
        if (!tamed() && (!getLeashed() || getLeashedToEntity() instanceof EntityWanderingTrader)
            && !(riddenByEntity instanceof EntityPlayer)
            && !hasCustomNameTag()
            && !isNoDespawnRequired()) {
            if (getLeashedToEntity() instanceof EntityWanderingTrader trader) {
                despawn = trader.remaining() > 0 ? trader.remaining() - 1 : 47999;
            } else despawn--;
            if (despawn <= 0) {
                clearLeashed(true, false);
                setDead();
                return;
            }
        }
        if (getLeashedToEntity() instanceof net.minecraft.entity.EntityLivingBase p && p.getAITarget() != null
            && p.func_142015_aE() != lastHit) {
            lastHit = p.func_142015_aE();
            setRevengeTarget(p.getAITarget());
        }
    }
}
