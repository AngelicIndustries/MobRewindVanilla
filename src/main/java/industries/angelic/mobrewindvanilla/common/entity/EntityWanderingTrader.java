package industries.angelic.mobrewindvanilla.common.entity;

import java.util.EnumSet;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.INpc;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.AvoidEntityGoal;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindvanilla.common.Calls;

public final class EntityWanderingTrader extends EntityCreature implements IMerchant, INpc {

    public static final Behavior<EntityWanderingTrader> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "market",
                ModernGoals.<EntityWanderingTrader>goalSelector()
                    .add(0, "float", p -> new FloatGoal<>(p, Mind.LAND))
                    .add(1, "trade", Trade::new)
                    .add(1, "zombies", p -> new AvoidEntityGoal<>(p, Mind.LAND, EntityZombie.class, 8, .5, .5))
                    .add(1, "drowned", p -> new AvoidEntityGoal<>(p, Mind.LAND, EntityDrowned.class, 8, .5, .5))
                    .add(1, "vex", p -> new AvoidEntityGoal<>(p, Mind.LAND, EntityVex.class, 8, .5, .5))
                    .add(1, "panic", p -> new PanicGoal<>(p, Mind.LAND, .5))
                    .add(2, "visit", Visit::new)
                    .add(8, "wander", p -> new RandomStrollGoal<>(p, Mind.LAND, .35))
                    .add(9, "watch", p -> new LookGoals.LookAtPlayer<>(p, Mind.LAND, EntityPlayer.class, 3))
                    .build(),
                ModernGoals.controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    private EntityPlayer customer;
    private MerchantRecipeList offers;
    private int remaining = 48000, drink, response;
    private boolean bringLlamas = true, approaching;

    public EntityWanderingTrader(World world) {
        super(world);
        setSize(.6f, 1.95f);
        setEquipmentDropChance(0, 0);
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.5);
    }

    public boolean isAIEnabled() {
        return true;
    }

    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean allowLeashing() {
        return false;
    }

    public int remaining() {
        return remaining;
    }

    void visit(int x, int y, int z) {
        setHomeArea(x, y, z, 16);
        approaching = true;
    }

    public boolean interact(EntityPlayer player) {
        if (!isEntityAlive() || customer != null) return false;
        if (!worldObj.isRemote) {
            setCustomer(player);
            player.displayGUIMerchant(this, getCommandSenderName());
        }
        return true;
    }

    public void setCustomer(EntityPlayer player) {
        customer = player;
    }

    public EntityPlayer getCustomer() {
        return customer;
    }

    public MerchantRecipeList getRecipes(EntityPlayer player) {
        if (offers == null) offers = TraderOffers.roll(rand);
        return offers;
    }

    @SideOnly(Side.CLIENT)
    public void setRecipes(MerchantRecipeList recipes) {
        offers = recipes;
    }

    public void useRecipe(MerchantRecipe deal) {
        deal.incrementToolUses();
        sound("trade");
        response = 20;
        worldObj.spawnEntityInWorld(new EntityXPOrb(worldObj, posX, posY + .5, posZ, 3 + rand.nextInt(4)));
    }

    public void func_110297_a_(ItemStack result) {
        if (!worldObj.isRemote && response == 0 && customer != null) {
            sound(result == null ? "no" : "yes");
            response = 20;
        }
    }

    private void sound(String action) {
        playSound(Calls.mob("wandering_trader." + action), 1, 1);
    }

    protected String getLivingSound() {
        return Calls.mob("wandering_trader.ambient");
    }

    protected String getHurtSound() {
        return Calls.mob("wandering_trader.hurt");
    }

    protected String getDeathSound() {
        return Calls.mob("wandering_trader.death");
    }

    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (customer != null && (!customer.isEntityAlive() || customer.worldObj != worldObj
            || getDistanceSqToEntity(customer) > 16
            || !(customer.openContainer instanceof ContainerMerchant)
            || isInWater()
            || hurtTime > 0)) customer = null;
        if (customer == null && remaining > 0 && --remaining == 0) {
            setDead();
            return;
        }
        if (bringLlamas) {
            bringLlamas = false;
            TraderVisits.escort(this);
            TraderVisits.escort(this);
        }
        if (response > 0) response--;
        if (drink > 0) {
            if (--drink == 0) {
                ItemStack held = getHeldItem();
                setCurrentItemOrArmor(0, null);
                if (held != null && held.getItem() == Items.milk_bucket) {
                    removePotionEffect(Potion.invisibility.id);
                    sound("reappeared");
                } else if (held != null && held.getItem() == Items.potionitem) {
                    addPotionEffect(new PotionEffect(Potion.invisibility.id, 3600));
                    sound("disappeared");
                }
            }
        } else if (worldObj.isDaytime() == isPotionActive(Potion.invisibility)) {
            boolean milk = worldObj.isDaytime();
            setCurrentItemOrArmor(
                0,
                milk ? new ItemStack(Items.milk_bucket) : new ItemStack(Items.potionitem, 1, 8206));
            sound(milk ? "drink_milk" : "drink_potion");
            drink = 32;
        }
    }

    public void setDead() {
        customer = null;
        super.setDead();
    }

    public void writeEntityToNBT(NBTTagCompound n) {
        super.writeEntityToNBT(n);
        n.setInteger("DespawnDelay", remaining);
        n.setBoolean("Escorted", !bringLlamas);
        n.setInteger("Drinking", drink);
        if (offers != null) n.setTag("Offers", offers.getRecipiesAsTags());
        if (hasHome()) {
            ChunkCoordinates h = getHomePosition();
            n.setIntArray("Visit", new int[] { h.posX, h.posY, h.posZ });
            n.setBoolean("Approaching", approaching);
        }
    }

    public void readEntityFromNBT(NBTTagCompound n) {
        super.readEntityFromNBT(n);
        if (n.hasKey("DespawnDelay")) remaining = n.getInteger("DespawnDelay");
        bringLlamas = !n.getBoolean("Escorted");
        drink = n.getInteger("Drinking");
        if (n.hasKey("Offers")) offers = new MerchantRecipeList(n.getCompoundTag("Offers"));
        int[] h = n.getIntArray("Visit");
        if (h.length == 3) {
            visit(h[0], h[1], h[2]);
            approaching = n.getBoolean("Approaching");
        }
    }

    private static final class Trade extends ModernGoal<EntityWanderingTrader> {

        Trade(String path) {
            super(path, Mind.LAND);
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        public boolean canUse() {
            return mob.customer != null;
        }

        public void start() {
            navigation().stop();
        }

        public void tick() {
            if (mob.customer != null) lookControl().setLookAt(mob.customer, 40, 40);
        }
    }

    private static final class Visit extends ModernGoal<EntityWanderingTrader> {

        private int retry;

        Visit(String path) {
            super(path, Mind.LAND);
            setFlags(EnumSet.of(Flag.MOVE));
        }

        public boolean canUse() {
            if (!mob.hasHome() || mob.ticksExisted < retry) return false;
            ChunkCoordinates h = mob.getHomePosition();
            double d = mob.getDistanceSq(h.posX + .5, h.posY, h.posZ + .5);
            if (d < 4) mob.approaching = false;
            return mob.approaching || d > 256;
        }

        public void tick() {
            if (!navigation().isDone()) return;
            ChunkCoordinates h = mob.getHomePosition();
            double dx = h.posX + .5 - mob.posX, dy = h.posY - mob.posY, dz = h.posZ + .5 - mob.posZ;
            double scale = Math.min(1, 10 / Math.sqrt(dx * dx + dy * dy + dz * dz));
            if (!navigation().moveTo(mob.posX + scale * dx, mob.posY + scale * dy, mob.posZ + scale * dz, .35))
                retry = mob.ticksExisted + 60;
        }

        public void stop() {
            navigation().stop();
        }
    }
}
