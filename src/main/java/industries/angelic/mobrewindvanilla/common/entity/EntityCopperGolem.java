package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.brain.Memories;
import industries.angelic.behavioral.compat.modern.brain.Targets;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.Efr;
import industries.angelic.mobrewindvanilla.common.Calls;

public final class EntityCopperGolem extends EntityCreature {

    public static final Behavior<EntityCopperGolem> BEHAVIOR = Mind.brain(Mind.LAND.withRange(48), Sorting::new)
        .build();
    private ItemStack cargo;
    int[] input;
    private int charged, nextSpin;
    private long weatherAt;
    private int reachEnd, reachDirection;

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void handleHealthUpdate(byte state) {
        if (state == 62 || state == 63) {
            reachDirection = state == 62 ? 1 : -1;
            reachEnd = ticksExisted + 20;
        } else super.handleHealthUpdate(state);
    }

    public float pressAngle() {
        int left = reachEnd - ticksExisted;
        if (left <= 0) return 0;
        return (reachDirection > 0 ? -2.18f : -1.04f) * MathHelper.sin(left * .15707963f);
    }

    public EntityCopperGolem(World w) {
        super(w);
        setSize(.74f, 1.18f);
        stepHeight = 1;
        func_110163_bv();
    }

    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, 0);
        dataWatcher.addObject(21, (byte) 0);
        dataWatcher.addObjectByDataType(22, 5);
        dataWatcher.addObject(23, (byte) 0);
        dataWatcher.addObject(24, 0);
    }

    public ItemStack display() {
        return dataWatcher.getWatchableObjectItemStack(22);
    }

    public void finish(int metal) {
        dataWatcher.updateObject(20, metal & 3);
        adjustSpeed();
        dataWatcher.updateObject(23, (byte) ((metal & 8) == 0 ? 0 : 1));
    }

    public boolean waxed() {
        return dataWatcher.getWatchableObjectByte(23) != 0;
    }

    public int patina() {
        return dataWatcher.getWatchableObjectInt(20);
    }

    public boolean carrying() {
        return worldObj.isRemote ? dataWatcher.getWatchableObjectByte(21) != 0 : cargo != null;
    }

    public boolean isAIEnabled() {
        return true;
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(12);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.2);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    private void adjustSpeed() {
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(charged > 0 ? .3 : .2 - patina() / 30.0);
    }

    public int spinRemaining() {
        return MathHelper.clamp_int(dataWatcher.getWatchableObjectInt(24) - (int) worldObj.getTotalWorldTime(), 0, 20);
    }

    @Override
    public void onStruckByLightning(net.minecraft.entity.effect.EntityLightningBolt lightning) {
        if (worldObj.isRemote) return;
        extinguish();
        setHealth(getMaxHealth());
        charged = 1200 + rand.nextInt(1201);
        if (!waxed()) dataWatcher.updateObject(20, 0);
        adjustSpeed();
    }

    public boolean canBreatheUnderwater() {
        return true;
    }

    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!worldObj.isRemote && (dataWatcher.getWatchableObjectByte(21) != 0) != (cargo != null))
            dataWatcher.updateObject(21, (byte) (cargo == null ? 0 : 1));
        if (!worldObj.isRemote && !ItemStack.areItemStacksEqual(cargo, display()))
            dataWatcher.updateObject(22, cargo == null ? null : cargo.copy());
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (charged > 0 && --charged == 0) adjustSpeed();
        if (waxed() || charged > 0) weatherAt = 0;
        else if (patina() < 3) {
            long now = worldObj.getTotalWorldTime();
            if (weatherAt == 0) weatherAt = now + 504000 + rand.nextInt(48001);
            if (now >= weatherAt) {
                dataWatcher.updateObject(20, patina() + 1);
                playSound("friendsandfoes:entity.copper_golem.oxidation", 1, 1);
                weatherAt += 504000 + rand.nextInt(48001);
                adjustSpeed();
            }
        } else if (rand.nextFloat() < .0058f
            && industries.angelic.mobrewindvanilla.common.block.CopperStatue.place(this)) {
                if (cargo != null) {
                    entityDropItem(cargo, .5f);
                    cargo = null;
                }
                if (getLeashed()) clearLeashed(
                    true,
                    worldObj.getGameRules()
                        .getGameRuleBooleanValue("doMobLoot"));
                setDead();
                return;
            }
        if (ticksExisted >= nextSpin) {
            if (nextSpin != 0 && cargo == null) {
                dataWatcher.updateObject(24, (int) worldObj.getTotalWorldTime() + 20);
                playSound(voice("spin"), .6f, 1);
            }
            nextSpin = ticksExisted + 160 + rand.nextInt(161);
        }
    }

    public boolean interact(EntityPlayer p) {
        ItemStack held = p.getHeldItem();
        if (held != null && held.getItem() == industries.angelic.mobrewindvanilla.Efr.honeycomb && !waxed()) {
            if (!worldObj.isRemote) {
                dataWatcher.updateObject(23, (byte) 1);
                playSound(Calls.item("honeycomb.wax_on"), 1, 1);
                industries.angelic.mobrewindvanilla.Content.consume(p);
            }
            return true;
        }
        if (held != null && getHealth() < getMaxHealth() && isCopper(held)) {
            if (!worldObj.isRemote) {
                heal(5);
                playSound("friendsandfoes:entity.copper_golem.repair", 1, 1);
                industries.angelic.mobrewindvanilla.Content.consume(p);
            }
            return true;
        }
        if (held != null && held.getItem() instanceof ItemAxe && (waxed() || patina() > 0)) {
            if (!worldObj.isRemote) {
                boolean removeWax = waxed();
                weatherAt = 0;
                if (removeWax) dataWatcher.updateObject(23, (byte) 0);
                else dataWatcher.updateObject(20, patina() - 1);
                adjustSpeed();
                p.getHeldItem()
                    .damageItem(1, p);
                playSound(Calls.item(removeWax ? "axe.wax_off" : "axe.scrape"), 1, 1);
            }
            return true;
        }
        if (p.getHeldItem() == null && cargo != null) {
            if (!worldObj.isRemote) {
                ItemStack s = cargo;
                cargo = null;
                entityDropItem(s, .5f);
            }
            return true;
        }
        return super.interact(p);
    }

    private boolean isCopper(ItemStack stack) {
        if (stack.getItem() == Efr.copper) return true;
        for (ItemStack ingot : net.minecraftforge.oredict.OreDictionary.getOres("ingotCopper"))
            if (net.minecraftforge.oredict.OreDictionary.itemMatches(ingot, stack, false)) return true;
        return false;
    }

    protected void dropFewItems(boolean hit, int looting) {
        if (Efr.copper != null) dropItem(Efr.copper, 1 + rand.nextInt(3));
        else {
            java.util.List<ItemStack> copper = net.minecraftforge.oredict.OreDictionary.getOres("ingotCopper");
            if (!copper.isEmpty()) {
                ItemStack drop = copper.get(0)
                    .copy();
                drop.stackSize = 1 + rand.nextInt(3);
                entityDropItem(drop, 0);
            }
        }
        if (cargo != null) {
            ItemStack s = cargo;
            cargo = null;
            entityDropItem(s, .5f);
        }
    }

    public void writeEntityToNBT(NBTTagCompound n) {
        super.writeEntityToNBT(n);
        if (input != null) n.setIntArray("InputChest", input);
        n.setLong("NextWeather", weatherAt);
        n.setInteger("Patina", patina());
        n.setInteger("Charged", charged);
        n.setBoolean("Waxed", waxed());
        if (cargo != null) n.setTag("Sorting", cargo.writeToNBT(new NBTTagCompound()));
    }

    public void readEntityFromNBT(NBTTagCompound n) {
        super.readEntityFromNBT(n);
        dataWatcher.updateObject(20, MathHelper.clamp_int(n.getInteger("Patina"), 0, 3));
        weatherAt = n.getLong("NextWeather");
        int[] saved = n.getIntArray("InputChest");
        input = saved.length == 3 ? saved : null;
        charged = MathHelper.clamp_int(n.getInteger("Charged"), 0, 2400);
        adjustSpeed();
        dataWatcher.updateObject(23, (byte) (n.getBoolean("Waxed") ? 1 : 0));
        cargo = ItemStack.loadItemStackFromNBT(n.getCompoundTag("Sorting"));
    }

    private static final class Sorting extends Mind<EntityCopperGolem> {

        int next, retry;
        int[] failed;
        int[] destination;
        int until, nextButton;
        boolean button, reaching;

        // Sample without building a list or loading chunks. Only run this after the idle cooldown.
        private int[] pickButton(EntityCopperGolem g) {
            int cx = MathHelper.floor_double(g.posX), cy = MathHelper.floor_double(g.posY),
                cz = MathHelper.floor_double(g.posZ);
            int minY = Math.max(0, cy - 8), maxY = Math.min(g.worldObj.getHeight() - 1, cy + 8);
            int count = 0;
            int[] chosen = null;
            for (int sx = (cx - 16) >> 4; sx <= ((cx + 16) >> 4); sx++)
                for (int sz = (cz - 16) >> 4; sz <= ((cz + 16) >> 4); sz++) {
                    if (!g.worldObj.blockExists(sx << 4, 0, sz << 4)) continue;
                    net.minecraft.world.chunk.Chunk chunk = g.worldObj.getChunkFromChunkCoords(sx, sz);
                    if (chunk.getAreLevelsEmpty(minY, maxY)) continue;
                    for (int x = Math.max(cx - 16, sx << 4); x <= Math.min(cx + 16, (sx << 4) + 15); x++)
                        for (int z = Math.max(cz - 16, sz << 4); z <= Math.min(cz + 16, (sz << 4) + 15); z++)
                            for (int y = minY; y <= maxY; y++) {
                                if (chunk.getBlock(x & 15, y, z & 15) != Content.copperButton
                                    || (chunk.getBlockMetadata(x & 15, y, z & 15) & 8) != 0) continue;
                                if (g.getRNG()
                                    .nextInt(++count) == 0) chosen = new int[] { x, y, z };
                            }
                }
            return chosen;
        }

        private boolean visible(EntityCopperGolem g, int x, int y, int z) {
            net.minecraft.util.MovingObjectPosition hit = g.worldObj.rayTraceBlocks(
                net.minecraft.util.Vec3.createVectorHelper(g.posX, g.posY + g.getEyeHeight(), g.posZ),
                net.minecraft.util.Vec3.createVectorHelper(x + .5, y + .5, z + .5));
            return hit == null || hit.blockX == x && hit.blockY == y && hit.blockZ == z;
        }

        protected void tick(Agent<EntityCopperGolem> a, long now) {
            EntityCopperGolem g = a.host();
            int t = g.ticksExisted;
            if (t < next) return;
            next = t + 12;
            if (g.cargo == null && Efr.honeycomb != null && tempt(a, Efr.honeycomb)) {
                destination = null;
                return;
            }
            if (!g.worldObj.getGameRules()
                .getGameRuleBooleanValue("mobGriefing")) {
                if (destination != null) a.memory()
                    .remove(Memories.WALK_TARGET);
                destination = null;
                wander(a, LAND, industries.angelic.behavioral.compat.modern.RandomPos.Where.LAND, 1);
                return;
            }
            if (destination == null) {
                button = reaching = false;
                destination = SortingChests
                    .nearest(g, g.cargo == null, c -> slot(c, g.cargo) >= 0, t < retry ? failed : null);
                if (destination == null && g.cargo == null && t >= nextButton) {
                    nextButton = t + 200
                        + a.random()
                            .nextInt(21);
                    destination = pickButton(g);
                    button = destination != null;
                }
                until = t + (button ? 180 : 600);
                if (destination == null) {
                    if (g.cargo == null)
                        wander(a, LAND, industries.angelic.behavioral.compat.modern.RandomPos.Where.LAND, 1);
                    next = t + 100
                        + a.random()
                            .nextInt(60);
                    return;
                }
            }
            int x = destination[0], y = destination[1], z = destination[2];
            if (t > until || !g.worldObj.blockExists(x, y, z)
                || button && (g.worldObj.getBlock(x, y, z) != Content.copperButton || g.cargo != null)) {
                failed = destination;
                retry = t + 200;
                destination = null;
                a.memory()
                    .remove(Memories.WALK_TARGET);
                next = t + 120;
                return;
            }
            if (g.getDistanceSq(x + .5, y + .5, z + .5) > (button ? 4 : 5)) {
                reaching = false;
                if (!a.memory()
                    .has(Memories.WALK_TARGET))
                    a.memory()
                        .set(Memories.WALK_TARGET, new Targets.Walk(Targets.Position.at(x + .5, y, z + .5), 1, 1));
                return;
            }
            a.memory()
                .remove(Memories.WALK_TARGET);
            next = t + 24;
            if (button) {
                if (!visible(g, x, y, z) || (g.worldObj.getBlockMetadata(x, y, z) & 8) != 0) {
                    destination = null;
                    return;
                }
                if (!reaching) {
                    reaching = true;
                    a.memory()
                        .setFor(Memories.LOOK_TARGET, Targets.Position.at(x + .5, y + .5, z + .5), 20);
                    g.worldObj.setEntityState(g, (byte) (y > MathHelper.floor_double(g.posY) ? 62 : 63));
                    next = t + 8
                        + a.random()
                            .nextInt(5);
                    return;
                }
                destination = null;
                if (Content.copperButton.press(g.worldObj, x, y, z)) nextButton = t + 300
                    + a.random()
                        .nextInt(301);
                return;
            }
            if (!visible(g, x, y, z)) {
                failed = destination;
                retry = t + 200;
                destination = null;
                return;
            }
            destination = null;
            IInventory chest = SortingChests.inventory(g, x, y, z, g.cargo == null);
            if (chest == null) return;
            int i = slot(chest, g.cargo);
            if (i < 0) return;
            boolean taking = g.cargo == null;
            if (taking) g.cargo = chest.decrStackSize(i, 16);
            else {
                ItemStack existing = chest.getStackInSlot(i);
                int room = existing == null ? g.cargo.getMaxStackSize()
                    : existing.getMaxStackSize() - existing.stackSize;
                ItemStack moved = g.cargo.splitStack(Math.min(room, g.cargo.stackSize));
                if (g.cargo.stackSize == 0) g.cargo = null;
                if (existing == null) chest.setInventorySlotContents(i, moved);
                else existing.stackSize += moved.stackSize;
            }
            chest.markDirty();
            g.playSound(Calls.mob(taking ? "copper_golem.no_item_get" : "copper_golem.item_drop"), .8f, 1);
        }

        private int slot(IInventory c, ItemStack item) {
            int empty = -1;
            boolean match = false, unused = true;
            for (int i = 0; i < c.getSizeInventory(); i++) {
                ItemStack stack = c.getStackInSlot(i);
                if (stack == null) {
                    if (empty < 0) empty = i;
                    continue;
                }
                unused = false;
                if (item == null) return i;
                if (stack.isItemEqual(item) && ItemStack.areItemStackTagsEqual(stack, item)) {
                    if (stack.stackSize < stack.getMaxStackSize()) return i;
                    match = true;
                }
            }
            return item != null && (unused || match) ? empty : -1;
        }
    }

    private String voice(String event) {
        String type = patina() == 3 ? "copper_golem_oxidized"
            : patina() == 2 ? "copper_golem_weathered" : "copper_golem";
        return Calls.mob(type + "." + event);
    }

    @Override
    protected String getHurtSound() {
        return voice("hurt");
    }

    @Override
    protected String getDeathSound() {
        return voice("death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound(voice("step"), .15f, 1);
    }
}
