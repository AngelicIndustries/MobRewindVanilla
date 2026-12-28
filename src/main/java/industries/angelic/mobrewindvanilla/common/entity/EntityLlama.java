package industries.angelic.mobrewindvanilla.common.entity;

import java.util.EnumSet;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

import com.cleanroommc.modularui.api.IGuiHolder;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.item.ItemStackHandler;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.goal.BreedGoal;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.FollowParentGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TemptGoal;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.common.Calls;

public class EntityLlama extends Grazer implements IGuiHolder<LlamaPack.Data> {

    public static final Behavior<EntityLlama> BEHAVIOR = walking(
        ModernGoals.<EntityLlama>goalSelector()
            .add(0, "float", p -> new FloatGoal<>(p, Mind.LAND))
            .add(1, "buck", Buck::new)
            .add(2, "caravan", Caravan::new)
            .add(3, "spit", Spit::new)
            .add(3, "panic", p -> new PanicGoal<>(p, Mind.LAND, 1.2))
            .add(4, "breed", p -> new BreedGoal<>(p, Mind.LAND, 1))
            .add(
                5,
                "food",
                p -> new TemptGoal<>(
                    p,
                    Mind.LAND,
                    1.25,
                    s -> s != null && s.getItem() == Item.getItemFromBlock(Blocks.hay_block),
                    false))
            .add(6, "parent", p -> new FollowParentGoal<>(p, Mind.LAND, 1))
            .add(7, "graze", p -> new RandomStrollGoal<>(p, Mind.LAND, .7))
            .add(8, "look", p -> new LookGoals.LookAtPlayer<>(p, Mind.LAND, EntityPlayer.class, 6))
            .add(9, "idle", p -> new LookGoals.RandomLookAround<>(p, Mind.LAND)));
    private int temper;
    private final ItemStackHandler decor = new ItemStackHandler(1) {

        public int getSlotLimit(int slot) {
            return 1;
        }

        public boolean isItemValid(int slot, ItemStack stack) {
            return stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.carpet);
        }

        protected void onContentsChanged(int slot) {
            ItemStack rug = getStackInSlot(0);
            if (!worldObj.isRemote) dataWatcher.updateObject(22, rug == null ? -1 : rug.getItemDamage() & 15);
        }
    };

    // Both sides allocate the maximum. Only the synchronized strength's slots are bound.
    private final InventoryBasic bags = new InventoryBasic("container.mobrewindvanilla.pack", false, 15) {

        @Override
        public boolean isUseableByPlayer(EntityPlayer p) {
            return EntityLlama.this.isEntityAlive() && packed() && p.getDistanceSqToEntity(EntityLlama.this) < 64;
        }
    };

    public EntityLlama(World w) {
        super(w, .9f, 1.87f);
        stepHeight = 1;
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.175);
    }

    protected int health() {
        return 15 + rand.nextInt(8) + rand.nextInt(9);
    }

    public EntityLlama createChild(EntityAgeable other) {
        EntityLlama calf = new EntityLlama(worldObj);
        calf.dataWatcher.updateObject(21, rand.nextBoolean() ? coat() : ((EntityLlama) other).coat());
        int inherited = 1 + rand.nextInt(Math.max(strength(), ((EntityLlama) other).strength()));
        calf.strength(inherited + (rand.nextFloat() < .03f ? 1 : 0));
        double a = Math.max(15, Math.min(30, getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue()));
        double b = Math.max(
            15,
            Math.min(
                30,
                other.getEntityAttribute(SharedMonsterAttributes.maxHealth)
                    .getBaseValue()));
        double health = (a + b) * .5
            + (Math.abs(a - b) + 4.5) * ((rand.nextDouble() + rand.nextDouble() + rand.nextDouble()) / 3 - .5);
        if (health < 15) health = 30 - health;
        if (health > 30) health = 60 - health;
        calf.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(health);
        calf.setHealth(calf.getMaxHealth());
        return calf;
    }

    public boolean isBreedingItem(ItemStack s) {
        return s != null && s.getItem() == Item.getItemFromBlock(Blocks.hay_block);
    }

    protected Item getDropItem() {
        return Items.leather;
    }

    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, (byte) 0);
        dataWatcher.addObject(21, rand.nextInt(4));
        dataWatcher.addObject(22, -1);
        dataWatcher.addObject(23, (byte) 0);
        dataWatcher.addObject(24, (byte) (1 + rand.nextInt(rand.nextFloat() < .04f ? 5 : 3)));
    }

    public int strength() {
        return dataWatcher.getWatchableObjectByte(24);
    }

    private void strength(int value) {
        dataWatcher.updateObject(24, (byte) Math.max(1, Math.min(5, value)));
    }

    @Override
    public ModularPanel buildUI(LlamaPack.Data data, PanelSyncManager sync, UISettings settings) {
        return LlamaPack.build(data, sync, bags, decor, data.columns);
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public ModularScreen createScreen(LlamaPack.Data data, ModularPanel panel) {
        return new ModularScreen(industries.angelic.mobrewindvanilla.MobRewindVanilla.MODID, panel);
    }

    @Override
    public boolean canMateWith(net.minecraft.entity.passive.EntityAnimal other) {
        return other != this && other instanceof EntityLlama mate && ready() && mate.ready();
    }

    private boolean ready() {
        return tamed() && isInLove()
            && !isChild()
            && getHealth() >= getMaxHealth()
            && ridingEntity == null
            && riddenByEntity == null;
    }

    public boolean tamed() {
        return dataWatcher.getWatchableObjectByte(23) != 0;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || tamed()) return;
        if (!(riddenByEntity instanceof EntityPlayer rider) || rand.nextInt(50) != 0) return;
        if (rand.nextInt(30) < temper) {
            dataWatcher.updateObject(23, (byte) 1);
            func_110163_bv();
            worldObj.setEntityState(this, (byte) 7);
        } else {
            temper = Math.min(30, temper + 5);
            playSound(Calls.mob("llama.angry"), 1, 1);
            rider.mountEntity(null);
            worldObj.setEntityState(this, (byte) 6);
        }
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void handleHealthUpdate(byte state) {
        if (state != 6 && state != 7) {
            super.handleHealthUpdate(state);
            return;
        }
        for (int i = 0; i < 7; i++) worldObj.spawnParticle(
            state == 7 ? "heart" : "smoke",
            posX + rand.nextGaussian() * .35,
            posY + 1.65 + rand.nextFloat() * .4,
            posZ + rand.nextGaussian() * .35,
            0,
            .05,
            0);
    }

    public int carpet() {
        return dataWatcher.getWatchableObjectInt(22);
    }

    public boolean packed() {
        return dataWatcher.getWatchableObjectByte(20) != 0;
    }

    public int coat() {
        return dataWatcher.getWatchableObjectInt(21);
    }

    public boolean interact(EntityPlayer p) {
        ItemStack s = p.getHeldItem();
        if (tamed() && !isChild() && p.isSneaking() && (s == null || s.getItem() != Items.shears)) {
            if (!worldObj.isRemote && p instanceof net.minecraft.entity.player.EntityPlayerMP && isEntityAlive())
                LlamaPack.INSTANCE.open(p, this);
            return true;
        }
        if (tamed() && !isChild()
            && s != null
            && (s.getItem() == Item.getItemFromBlock(Blocks.carpet) || s.getItem() == Items.shears && carpet() >= 0)) {
            int next = s.getItem() == Items.shears ? -1 : s.getItemDamage() & 15;
            if (!worldObj.isRemote && next != carpet()) {
                if (decor.getStackInSlot(0) != null) entityDropItem(
                    decor.getStackInSlot(0)
                        .copy(),
                    .5f);
                if (next < 0) decor.setStackInSlot(0, null);
                if (next >= 0) {
                    ItemStack one = s.copy();
                    one.stackSize = 1;
                    decor.setStackInSlot(0, one);
                }
                if (next >= 0) Content.consume(p);
                playSound(Calls.mob("llama.swag"), 1, 1);
            }
            return true;
        }
        boolean hay = isBreedingItem(s);
        if (wheat(s) || hay) {
            boolean breed = hay && tamed() && getGrowingAge() == 0 && !isInLove();
            if (!worldObj.isRemote && (breed || getHealth() < getMaxHealth() || !tamed() && temper < 30 || isChild())) {
                if (breed) func_146082_f(p);
                heal(hay ? 10 : 2);
                if (isChild()) setGrowingAge(Math.min(0, getGrowingAge() + (hay ? 1800 : 200)));
                if (!tamed()) temper = Math.min(30, temper + (hay ? 6 : 3));
                playSound(Calls.mob("llama.eat"), 1, 1);
                Content.consume(p);
            }
            return true;
        }
        if (tamed() && !isChild() && !packed() && s != null && s.getItem() == Item.getItemFromBlock(Blocks.chest)) {
            if (!worldObj.isRemote) {
                dataWatcher.updateObject(20, (byte) 1);
                playSound(Calls.mob("llama.chest"), 1, 1);
                Content.consume(p);
            }
            return true;
        }
        if (s == null && !isChild()) {
            if (!worldObj.isRemote) {
                if (riddenByEntity == null) p.mountEntity(this);
            }
            return true;
        }
        return super.interact(p);
    }

    protected void dropFewItems(boolean hit, int looting) {
        super.dropFewItems(hit, looting);
        if (decor.getStackInSlot(0) != null) entityDropItem(
            decor.getStackInSlot(0)
                .copy(),
            .5f);
        if (packed()) {
            dropItem(Item.getItemFromBlock(Blocks.chest), 1);
            for (int i = 0; i < bags.getSizeInventory(); i++) {
                ItemStack s = bags.getStackInSlotOnClosing(i);
                if (s != null) entityDropItem(s, 0);
            }
        }
    }

    public void writeEntityToNBT(NBTTagCompound n) {
        super.writeEntityToNBT(n);
        n.setInteger("Strength", strength());
        if (decor.getStackInSlot(0) != null) n.setTag(
            "Decor",
            decor.getStackInSlot(0)
                .writeToNBT(new NBTTagCompound()));
        n.setBoolean("Packed", packed());
        n.setBoolean("Tame", tamed());
        n.setInteger("Temper", temper);
        n.setInteger("Coat", coat());
        n.setInteger("Carpet", carpet());
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < bags.getSizeInventory(); i++) {
            ItemStack s = bags.getStackInSlot(i);
            if (s != null) {
                NBTTagCompound row = s.writeToNBT(new NBTTagCompound());
                row.setInteger("Slot", i);
                list.appendTag(row);
            }
        }
        n.setTag("Bags", list);
    }

    public void readEntityFromNBT(NBTTagCompound n) {
        super.readEntityFromNBT(n);
        dataWatcher.updateObject(20, (byte) (n.getBoolean("Packed") ? 1 : 0));
        dataWatcher.updateObject(21, n.getInteger("Coat") & 3);
        dataWatcher.updateObject(23, (byte) (n.getBoolean("Tame") || packed() ? 1 : 0));
        temper = net.minecraft.util.MathHelper.clamp_int(n.getInteger("Temper"), 0, 30);
        dataWatcher.updateObject(
            22,
            n.hasKey("Carpet") ? net.minecraft.util.MathHelper.clamp_int(n.getInteger("Carpet"), -1, 15) : -1);
        ItemStack rug = n.hasKey("Decor") ? ItemStack.loadItemStackFromNBT(n.getCompoundTag("Decor")) : null;
        decor.setStackInSlot(0, rug != null ? rug : carpet() >= 0 ? new ItemStack(Blocks.carpet, 1, carpet()) : null);
        strength(n.hasKey("Strength") ? n.getInteger("Strength") : packed() ? 3 : strength());
        for (int i = 0; i < bags.getSizeInventory(); i++) bags.setInventorySlotContents(i, null);
        NBTTagList list = n.getTagList("Bags", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound row = list.getCompoundTagAt(i);
            int slot = row.getInteger("Slot");
            if (slot >= 0 && slot < bags.getSizeInventory()) {
                if (slot >= strength() * 3) strength(slot / 3 + 1);
                bags.setInventorySlotContents(slot, ItemStack.loadItemStackFromNBT(row));
            }
        }
    }

    private static final class Buck extends ModernGoal<EntityLlama> {

        private net.minecraft.util.Vec3 destination;
        private int retry;

        Buck(String path) {
            super(path, Mind.LAND);
            setFlags(EnumSet.of(Flag.MOVE));
        }

        public boolean canUse() {
            if (mob.tamed() || mob.riddenByEntity == null || mob.ticksExisted < retry) return false;
            retry = mob.ticksExisted + 20;
            destination = RandomPos.find(mob, Mind.LAND, 5, 4, RandomPos.Where.LAND);
            return destination != null;
        }

        public boolean canContinueToUse() {
            return !mob.tamed() && mob.riddenByEntity != null && !navigation().isDone();
        }

        public void start() {
            navigation().moveTo(destination.xCoord, destination.yCoord, destination.zCoord, 1.2);
        }

        public void stop() {
            navigation().stop();
        }
    }

    private static final class Spit extends ModernGoal<EntityLlama> {

        int next, scan, responded = -1;
        EntityLivingBase target;

        Spit(String p) {
            super(p, Mind.LAND);
            // A shot needs only the head. A caravan can keep moving during retaliation.
            setFlags(EnumSet.of(Flag.LOOK));
        }

        public boolean canUse() {
            if (mob.ticksExisted < next) return false;
            target = responded == mob.func_142015_aE() ? null : mob.getAITarget();
            if (!Mind.valid(mob, target) && mob.ticksExisted >= scan) {
                scan = mob.ticksExisted + 30 + random().nextInt(21);
                target = Mind.nearest(
                    mob,
                    net.minecraft.entity.passive.EntityWolf.class,
                    8,
                    w -> !w.isTamed() && mob.canEntityBeSeen(w));
                if (target == null && mob instanceof EntityTraderLlama) target = Mind.nearest(
                    mob,
                    net.minecraft.entity.monster.EntityZombie.class,
                    16,
                    z -> !(z instanceof net.minecraft.entity.monster.EntityPigZombie) && mob.canEntityBeSeen(z));
            }
            return Mind.valid(mob, target) && mob.getDistanceSqToEntity(target) < 400 && mob.canEntityBeSeen(target);
        }

        public void start() {
            next = mob.ticksExisted + 40;
            if (target == mob.getAITarget()) responded = mob.func_142015_aE();
            lookControl().setLookAt(target, 30, 30);
            EntityVolley.shoot(mob, target, EntityVolley.SPIT);
            target = null;
        }
    }

    private EntityLlama head, tail;

    private boolean anchored() {
        EntityLlama p = this;
        for (int hops = 0; hops < 8 && p != null; hops++) {
            if (!Mind.valid(this, p)) return false;
            if (p.getLeashed()) return true;
            p = p.head;
        }
        return false;
    }

    private static final class Caravan extends ModernGoal<EntityLlama> {

        private int next, retry, far;
        private double speed;
        private EntityLlama lead;

        Caravan(String p) {
            super(p, Mind.LAND);
            setFlags(EnumSet.of(Flag.MOVE));
        }

        public boolean canUse() {
            if (mob.getLeashed() || mob.head != null || mob.ticksExisted < next) return false;
            next = mob.ticksExisted + 100 + random().nextInt(25);
            lead = Mind.nearest(
                mob,
                EntityLlama.class,
                9,
                l -> l.tail == null && l.anchored() && mob.getDistanceSqToEntity(l) >= 4);
            return lead != null;
        }

        public void start() {
            mob.head = lead;
            lead.tail = mob;
            lead = null;
            speed = 2.1;
            retry = far = 0;
        }

        public boolean canContinueToUse() {
            return !mob.getLeashed() && mob.head != null && mob.head.anchored() && (far == 0 || mob.ticksExisted < far);
        }

        public void tick() {
            EntityLlama h = mob.head;
            if (h == null) return;
            double d = mob.getDistanceToEntity(h);
            if (d < 2) {
                navigation().stop();
                far = 0;
                return;
            }
            if (mob.ticksExisted < retry) return;
            if (d > 26) {
                if (speed <= 3) speed *= 1.2;
                if (far == 0) far = mob.ticksExisted + 40;
            } else far = 0;
            double k = (d - 2) / d;
            boolean started = navigation().moveTo(
                mob.posX + (h.posX - mob.posX) * k,
                mob.posY + (h.posY - mob.posY) * k,
                mob.posZ + (h.posZ - mob.posZ) * k,
                speed);
            retry = mob.ticksExisted + (started ? 10 : 100);
        }

        public void stop() {
            navigation().stop();
            if (mob.head != null && mob.head.tail == mob) mob.head.tail = null;
            mob.head = null;
        }
    }

    @Override
    protected String getLivingSound() {
        return Calls.mob("llama.ambient");
    }

    @Override
    protected String getHurtSound() {
        return Calls.mob("llama.hurt");
    }

    @Override
    protected String getDeathSound() {
        return Calls.mob("llama.death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("llama.step"), .15f, 1);
    }

    @Override
    public boolean getCanSpawnHere() {
        return SpawnRules.builtin(getClass()) ? super.getCanSpawnHere() : SpawnRules.accepts(this);
    }
}
