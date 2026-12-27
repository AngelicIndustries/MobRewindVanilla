package industries.angelic.mobrewindvanilla.gametest;

import static industries.angelic.mobrewindvanilla.gametest.MrvGameTests.healthy;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.behavioral.gametest.TestPlayer;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.common.block.GlowSign;
import industries.angelic.mobrewindvanilla.common.entity.EntityAllay;
import industries.angelic.mobrewindvanilla.common.entity.EntityAxolotl;
import industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem;
import industries.angelic.mobrewindvanilla.common.entity.EntityCrab;
import industries.angelic.mobrewindvanilla.common.entity.EntityDrowned;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrostbite;
import industries.angelic.mobrewindvanilla.common.entity.EntityGoat;
import industries.angelic.mobrewindvanilla.common.entity.EntityLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityMoobloom;
import industries.angelic.mobrewindvanilla.common.entity.EntityParched;
import industries.angelic.mobrewindvanilla.common.entity.EntityParrot;
import industries.angelic.mobrewindvanilla.common.entity.EntityTraderLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityVex;

public final class MrvRosterGameTests {

    static void allowTransfers(TestContext t) {
        net.minecraft.world.GameRules rules = t.world()
            .getGameRules();
        String old = rules.getGameRuleStringValue("mobGriefing");
        t.onEnd(() -> rules.setOrCreateGameRule("mobGriefing", old));
        rules.setOrCreateGameRule("mobGriefing", "true");
    }

    static int block(double n) {
        return MathHelper.floor_double(n);
    }

    static void hold(EntityPlayer p, ItemStack stack) {
        p.inventory.setInventorySlotContents(p.inventory.currentItem, stack);
    }

    @GameTest(timeout = 300, description = "copper helper transfers each item once and merges into its matching slot")
    public static void sort(TestContext t) {
        allowTransfers(t);
        t.setBlock(-2, 0, 0, Blocks.trapped_chest);
        t.setBlock(2, 0, 0, Blocks.chest);
        TileEntityChest src = (TileEntityChest) t.world()
            .getTileEntity(block(t.x(-2)), block(t.y(0)), block(t.z(0)));
        TileEntityChest dst = (TileEntityChest) t.world()
            .getTileEntity(block(t.x(2)), block(t.y(0)), block(t.z(0)));
        src.setInventorySlotContents(0, new ItemStack(Items.apple, 6));
        dst.setInventorySlotContents(3, new ItemStack(Items.apple, 60));
        EntityCopperGolem helper = t.spawn(EntityCopperGolem::new, -1, 0);
        t.sequence()
            .waitUntil("all apples sorted", () -> dst.getStackInSlot(0) != null, 260)
            .then(() -> {
                t.check(
                    src.getStackInSlot(0) == null && !helper.carrying()
                        && dst.getStackInSlot(3).stackSize == 64
                        && dst.getStackInSlot(0).stackSize == 2,
                    "apple counts");
                healthy(t, helper);
            })
            .succeed();
    }

    @GameTest(
        timeout = 400,
        description = "allay collects the requested type, leaves the other one and returns its sample")
    public static void delivery(TestContext t) {
        allowTransfers(t);
        EntityPlayer p = t.player("Collector", -4, 0)
            .entity();
        EntityAllay e = t.spawn(EntityAllay::new, 0, 0);
        hold(p, new ItemStack(Items.diamond));
        t.check(e.interact(p), "sample");
        EntityItem wanted = new EntityItem(t.world(), t.x(2), t.y(0), t.z(0), new ItemStack(Items.diamond, 3));
        EntityItem other = new EntityItem(t.world(), t.x(2), t.y(0), t.z(1), new ItemStack(Items.emerald));
        t.world()
            .spawnEntityInWorld(wanted);
        t.world()
            .spawnEntityInWorld(other);
        t.sequence()
            .waitUntil("returns cargo", () -> wanted.isDead && p.inventory.hasItem(Items.diamond), 350)
            .then(() -> {
                t.check(!other.isDead && !e.carrying(), "wrong cargo");
                p.inventory.currentItem = 1;
                t.check(e.interact(p), "return sample");
                t.check(p.inventory.getStackInSlot(0).stackSize == 4, "sample count");
                healthy(t, e);
            })
            .succeed();
    }

    @GameTest(timeout = 220, description = "goat charges a nearby animal")
    public static void ram(TestContext t) {
        EntityGoat goat = t.spawn(EntityGoat::new, -1.5, 0);
        NBTTagCompound ready = new NBTTagCompound();
        goat.writeToNBT(ready);
        ready.setInteger("RamCooldown", 0);
        goat.readFromNBT(ready);
        EntityCow cow = t.spawn(EntityCow::new, 2, 0);
        t.sequence()
            .waitUntil("ram hits", () -> cow.getHealth() < cow.getMaxHealth(), 170)
            .then(() -> healthy(t, goat))
            .succeed();
    }

    @GameTest(timeout = 200, description = "parrot accepts a perch command and remembers its owner")
    public static void perch(TestContext t) {
        EntityPlayer p = t.player("Birder", 1, 0)
            .entity();
        EntityParrot bird = t.spawn(EntityParrot::new, 0, 0);
        bird.getRNG()
            .setSeed(42);
        hold(p, new ItemStack(Items.wheat_seeds, 64));
        for (int i = 0; i < 64 && !bird.isTamed(); i++) bird.interact(p);
        hold(p, null);
        t.check(bird.interact(p), "perch request");
        t.sequence()
            .waitTicks(28)
            .then(() -> {
                NBTTagCompound data = new NBTTagCompound();
                bird.writeToNBT(data);
                EntityParrot copy = new EntityParrot(t.world());
                copy.readFromNBT(data);
                t.check(copy.isSitting() && copy.func_152114_e(p) && copy.color() == bird.color(), "perch state");
                healthy(t, bird);
            })
            .succeed();
    }

    @GameTest(timeout = 220, description = "llama spits back, trader llama defends its handler")
    public static void spit(TestContext t) {
        EntityPlayer p = t.player("Caravan", 2, 0)
            .entity();
        EntityLlama lead = t.spawn(EntityLlama::new, -2, -2);
        EntityTraderLlama trader = t.spawn(EntityTraderLlama::new, -2, 2);
        EntityCow first = t.spawn(EntityCow::new, 1, -2), second = t.spawn(EntityCow::new, 1, 2);
        NBTTagCompound tamed = new NBTTagCompound();
        lead.writeToNBT(tamed);
        tamed.setBoolean("Tame", true);
        lead.readFromNBT(tamed);
        hold(p, new ItemStack(Blocks.chest));
        t.check(lead.interact(p) && lead.packed(), "packs");
        trader.setLeashedToEntity(p, true);
        t.sequence()
            .waitTicks(3)
            .then(() -> {
                lead.attackEntityFrom(DamageSource.causeMobDamage(first), 1);
                p.attackEntityFrom(DamageSource.causeMobDamage(second), 1);
            })
            .waitUntil("both spit hits", () -> first.getHealth() < 10 && second.getHealth() < 10, 160)
            .then(() -> {
                healthy(t, lead);
                healthy(t, trader);
            })
            .succeed();
    }

    @GameTest(timeout = 80, description = "shearing yields five flowers and one named cow with its health intact")
    public static void shear(TestContext t) {
        EntityPlayer p = t.player("Gardener", 1, 0)
            .entity();
        EntityMoobloom cow = t.spawn(EntityMoobloom::new, 0, 0);
        cow.setCustomNameTag("Daisy");
        cow.setHealth(7);
        hold(p, new ItemStack(Items.bucket));
        t.check(
            cow.interact(p) && p.getHeldItem()
                .getItem() == Items.milk_bucket,
            "milked");
        hold(p, new ItemStack(Items.shears));
        t.check(
            cow.interact(p) && cow.isDead
                && p.getHeldItem()
                    .getItemDamage() == 1,
            "shorn once");
        t.check(
            cow.onSheared(p.getHeldItem(), t.world(), 0, 0, 0, 0)
                .isEmpty(),
            "no duplicate flowers");
        t.sequence()
            .waitTicks(3)
            .then(() -> {
                java.util.List<?> cows = t.world()
                    .getEntitiesWithinAABB(EntityCow.class, cow.boundingBox.expand(4, 4, 4));
                t.check(
                    cows.size() == 1 && cows.get(0)
                        .getClass() == EntityCow.class,
                    "one regular cow");
                EntityCow normal = (EntityCow) cows.get(0);
                t.check(normal.getHealth() == 7 && "Daisy".equals(normal.getCustomNameTag()), "cow identity");
                int flowers = 0;
                for (Object o : t.world()
                    .getEntitiesWithinAABB(EntityItem.class, cow.boundingBox.expand(4, 4, 4))) {
                    ItemStack stack = ((EntityItem) o).getEntityItem();
                    if (stack.getItem() == net.minecraft.item.Item.getItemFromBlock(Content.buttercup))
                        flowers += stack.stackSize;
                }
                t.check(flowers == 5, "flowers");
            })
            .succeed();
    }

    @GameTest(timeout = 240, description = "crab swims toward fish around a submerged wall")
    public static void crabSwims(TestContext t) {
        t.fill(-6, 0, -5, 6, 3, 5, Blocks.water);
        t.fill(0, 0, -1, 0, 4, 1, Blocks.stone);
        EntityPlayer p = t.player("Fisher", 3, 0)
            .undying()
            .entity();
        hold(p, new ItemStack(Items.fish));
        EntityCrab crab = t.spawnAt(EntityCrab::new, -3, 1, 0, false);
        t.sequence()
            .waitUntil("cross the wall", () -> crab.posX > t.x(1), 210)
            .then(() -> healthy(t, crab))
            .succeed();
    }

    @GameTest(timeout = 240, description = "an axolotl hunts squid, then plays dead when injured")
    public static void hunt(TestContext t) {
        t.fill(-7, 0, -7, 7, 4, 7, Blocks.water);
        EntityAxolotl ax = t.spawnAt(EntityAxolotl::new, -2, 2, 0, false);
        EntitySquid squid = t.spawnAt(EntitySquid::new, 1, 2, 0, false);
        t.sequence()
            .waitUntil("hunt", () -> squid.getHealth() < 10, 190)
            .then(() -> {
                ax.getRNG()
                    .setSeed(0); // Exercise the one-in-three feign branch.
                ax.attackEntityFrom(DamageSource.causeMobDamage(squid), 8);
                t.check(ax.playingDead() && ax.isPotionActive(Potion.regeneration), "recovers");
                healthy(t, ax);
            })
            .succeed();
    }

    @GameTest(timeout = 220, description = "a frostbite slows a target at range")
    public static void ice(TestContext t) {
        t.fill(-10, 4, -6, 10, 4, 6, Blocks.stone);
        EntityFrostbite e = t.spawn(EntityFrostbite::new, -4, 0);
        e.setCurrentItemOrArmor(0, new ItemStack(Content.iceBall));
        TestPlayer p = t.player("Cold", 4, 0);
        t.sequence()
            .waitUntil(
                "snowball",
                () -> p.entity()
                    .isPotionActive(Potion.moveSlowdown),
                190)
            .then(() -> healthy(t, e))
            .succeed();
    }

    @GameTest(timeout = 220, description = "a parched arrow inflicts weakness")
    public static void arrow(TestContext t) {
        EntityParched e = t.spawn(EntityParched::new, -4, 0);
        TestPlayer p = t.player("Dry", 4, 0);
        t.sequence()
            .waitUntil(
                "weakness",
                () -> p.entity()
                    .isPotionActive(Potion.weakness),
                190)
            .then(() -> healthy(t, e))
            .succeed();
    }

    @GameTest(timeout = 220, description = "a drowned hits an underwater target")
    public static void dive(TestContext t) {
        t.fill(-8, 0, -5, 8, 3, 5, Blocks.water);
        EntityDrowned e = t.spawnAt(EntityDrowned::new, -2, 0, 0, false);
        TestPlayer p = t.player("Wet", 2, 0);
        t.sequence()
            .waitUntil("drowned attack", () -> p.hits() > 0, 180)
            .then(() -> {
                t.check(e.getDistanceSqToEntity(p.entity()) < 6, "closed to melee range");
                healthy(t, e);
            })
            .succeed();
    }

    @GameTest(timeout = 260, description = "a free vex dives on a player without a summoner")
    public static void vex(TestContext t) {
        EntityVex e = t.spawnAt(EntityVex::new, -3, 2, 0, false);
        TestPlayer p = t.player("Ghost", 2, 0);
        t.sequence()
            .waitUntil("dive hits", () -> p.hits() > 0, 215)
            .then(() -> healthy(t, e))
            .succeed();
    }

    @GameTest(timeout = 50, description = "sign ink preserves four lines and orientation through both changes")
    public static void signs(TestContext t) {
        int x = block(t.x(0)), y = block(t.y(0)), z = block(t.z(0));
        EntityPlayer p = t.player("Writer", 2, 0)
            .entity();
        t.world()
            .setBlock(x, y, z, Blocks.standing_sign, 7, 3);
        String[] lines = { "one", "two", "three", "four" };
        ((TileEntitySign) t.world()
            .getTileEntity(x, y, z)).signText = lines.clone();
        for (int i = 0; i < 2; i++) {
            hold(p, new ItemStack(i == 0 ? Content.ink : Items.dye));
            GlowSign
                .apply(new PlayerInteractEvent(p, PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK, x, y, z, 3, t.world()));
            TileEntitySign s = (TileEntitySign) t.world()
                .getTileEntity(x, y, z);
            t.check(
                (s instanceof GlowSign.Text) == (i == 0) && s.getBlockMetadata() == 7
                    && java.util.Arrays.equals(lines, s.signText),
                "sign changed");
        }
        t.sequence()
            .waitTicks(3)
            .succeed();
    }

    @GameTest(
        timeout = 100,
        description = "scraping a loaded golem before it becomes a statue retains the stack across reload")
    public static void weathering(TestContext t) {
        allowTransfers(t);
        t.setBlock(1, 0, 0, Blocks.chest);
        TileEntityChest c = (TileEntityChest) t.world()
            .getTileEntity(block(t.x(1)), block(t.y(0)), block(t.z(0)));
        EntityPlayer p = t.player("Smith", -2, 0)
            .entity();
        EntityCopperGolem helper = t.spawn(EntityCopperGolem::new, 0, 0);
        NBTTagCompound n = new NBTTagCompound();
        helper.writeToNBT(n);
        n.setInteger("Patina", 3);
        n.setTag("Sorting", new ItemStack(Items.quartz, 13).writeToNBT(new NBTTagCompound()));
        helper.readFromNBT(n);
        t.check(c.getStackInSlot(0) == null && helper.carrying(), "cargo reloaded");
        hold(p, new ItemStack(Items.iron_axe));
        t.check(helper.interact(p) && helper.patina() == 2, "axe");
        t.sequence()
            .waitUntil("unloads", () -> !helper.carrying(), 50)
            .then(() -> {
                t.check(
                    c.getStackInSlot(0).stackSize == 13 && c.getStackInSlot(0)
                        .getItem() == Items.quartz,
                    "cargo");
                healthy(t, helper);
            })
            .succeed();
    }

    @GameTest(timeout = 100, description = "a submerged frostbite thaws into one named zombie")
    public static void thaw(TestContext t) {
        t.fill(-6, 0, -6, 6, 4, 6, Blocks.water);
        EntityFrostbite e = t.spawnAt(EntityFrostbite::new, 0, 1, 0, false);
        e.setCustomNameTag("Rime");
        NBTTagCompound n = new NBTTagCompound();
        e.writeToNBT(n);
        n.setInteger("Wet", 895);
        e.readFromNBT(n);
        t.sequence()
            .waitUntil("thaws", () -> e.isDead, 45)
            .then(() -> {
                java.util.List<?> zombies = t.world()
                    .getEntitiesWithinAABB(
                        net.minecraft.entity.monster.EntityZombie.class,
                        e.boundingBox.expand(6, 6, 6));
                t.check(
                    zombies.size() == 1 && "Rime"
                        .equals(((net.minecraft.entity.monster.EntityZombie) zombies.get(0)).getCustomNameTag()),
                    "named zombie");
            })
            .succeed();
    }
}
