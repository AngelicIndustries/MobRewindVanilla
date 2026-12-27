package industries.angelic.mobrewindvanilla.gametest;

import static industries.angelic.mobrewindvanilla.gametest.MrvGameTests.healthy;
import static industries.angelic.mobrewindvanilla.gametest.MrvRosterGameTests.allowTransfers;
import static industries.angelic.mobrewindvanilla.gametest.MrvRosterGameTests.block;
import static industries.angelic.mobrewindvanilla.gametest.MrvRosterGameTests.hold;

import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;

import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem;
import industries.angelic.mobrewindvanilla.common.entity.EntityCrab;
import industries.angelic.mobrewindvanilla.common.entity.EntityMoobloom;

public final class MrvVoteGameTests {

    @GameTest(timeout = 210, description = "mooblooms use cow behavior and breed true, calves cannot be sheared")
    public static void herd(TestContext t) {
        EntityMoobloom a = t.spawn(EntityMoobloom::new, -1, 0), b = t.spawn(EntityMoobloom::new, 1, 0);
        EntityPlayer p = t.player("Ranch", 3, 0)
            .entity();
        hold(p, new ItemStack(Items.wheat, 2));
        t.check(a.interact(p) && b.interact(p) && a.isInLove() && b.isInLove(), "wheat");
        t.check(!a.canMateWith(new EntityCow(t.world())), "no mixed breeding");
        AxisAlignedBB area = a.boundingBox.expand(8, 6, 8);
        t.sequence()
            .waitUntil(
                "calf",
                () -> t.world()
                    .getEntitiesWithinAABB(EntityMoobloom.class, area)
                    .size() == 3,
                175)
            .then(() -> {
                for (Object o : t.world()
                    .getEntitiesWithinAABB(EntityMoobloom.class, area)) {
                    EntityMoobloom m = (EntityMoobloom) o;
                    if (m != a && m != b)
                        t.check(m.isChild() && !m.isShearable(new ItemStack(Items.shears), t.world(), 0, 0, 0), "calf");
                }
                healthy(t, a);
            })
            .succeed();
    }

    @GameTest(timeout = 560, description = "a pair buries a single clutch on sand and the eggs crack in stages")
    public static void burrow(TestContext t) {
        allowTransfers(t);
        t.setBlock(0, -1, 0, Blocks.sand);
        EntityCrab a = t.spawn(EntityCrab::new, -.6, 0), b = t.spawn(EntityCrab::new, .6, 0);
        a.func_146082_f(null);
        b.func_146082_f(null);
        int x = block(t.x(0)), y = block(t.y(0)), z = block(t.z(0));
        AxisAlignedBB area = a.boundingBox.expand(9, 5, 9);
        t.sequence()
            .waitUntil("carrying eggs", () -> a.hasEgg() || b.hasEgg(), 125)
            .then(() -> {
                EntityCrab parent = a.hasEgg() ? a : b;
                t.check(a.hasEgg() != b.hasEgg(), "one parent");
                NBTTagCompound n = new NBTTagCompound();
                parent.writeToNBT(n);
                EntityCrab saved = new EntityCrab(t.world());
                saved.readFromNBT(n);
                t.check(
                    saved.hasEgg() && saved.shellScale() == parent.shellScale() && saved.width == parent.width,
                    "clutch and size saved");
            })
            .waitUntil(
                "burrowed",
                () -> t.world()
                    .getBlock(x, y, z) == Content.crabEggs,
                400)
            .then(() -> {
                int count = 1 + (t.world()
                    .getBlockMetadata(x, y, z) & 3);
                t.check(!a.hasEgg() && !b.hasEgg(), "clutch laid once");
                java.util.Random hatch = new java.util.Random() {

                    @Override
                    public int nextInt(int bound) {
                        return 0;
                    }
                };
                for (int stage = 0; stage < 3; stage++) {
                    t.check(
                        t.world()
                            .getBlockMetadata(x, y, z) >> 2 == stage,
                        "crack stage");
                    Content.crabEggs.updateTick(t.world(), x, y, z, hatch);
                }
                int children = 0;
                for (Object o : t.world()
                    .getEntitiesWithinAABB(EntityCrab.class, area)) if (((EntityCrab) o).isChild()) children++;
                t.check(
                    children == count && t.world()
                        .isAirBlock(x, y, z),
                    "hatch count");
                healthy(t, a);
            })
            .succeed();
    }

    @GameTest(timeout = 85, description = "a crab dances only while a jukebox plays")
    public static void grow(TestContext t) {
        t.world()
            .setBlock(block(t.x(1)), block(t.y(0)), block(t.z(0)), Blocks.jukebox, 1, 3);
        EntityCrab e = t.spawn(EntityCrab::new, 0, 0);
        e.setGrowingAge(-2);
        t.sequence()
            .waitUntil("dance", () -> e.pose() == 2, 40)
            .waitTicks(4)
            .then(() -> { t.setBlock(1, 0, 0, Blocks.air); })
            .waitUntil("dance stopped", () -> e.pose() == 0, 30)
            .succeed();
    }

    @GameTest(timeout = 300, description = "an idle copper golem walks to a button, pulses redstone and lets it reset")
    public static void press(TestContext t) {
        allowTransfers(t);
        t.setBlock(3, 0, 0, Blocks.stone);
        int x = block(t.x(2)), y = block(t.y(0)), z = block(t.z(0));
        t.world()
            .setBlock(x, y, z, Content.copperButton, 2, 3);
        EntityCopperGolem g = t.spawn(EntityCopperGolem::new, -2, 0);
        t.sequence()
            .waitUntil(
                "powered",
                () -> (t.world()
                    .getBlockMetadata(x, y, z) & 8) != 0,
                220)
            .then(() -> t.check(g.getDistanceSq(x + .5, y + .5, z + .5) < 6, "within reach"))
            .waitUntil(
                "released",
                () -> t.world()
                    .getBlockMetadata(x, y, z) == 2,
                50)
            .then(() -> healthy(t, g))
            .succeed();
    }

    @GameTest(timeout = 175, description = "disabled mob griefing prevents nesting and button presses")
    public static void protectedBlocks(TestContext t) {
        t.setBlock(-2, -1, 0, Blocks.sand);
        t.setBlock(3, 0, 0, Blocks.stone);
        int x = block(t.x(2)), y = block(t.y(0)), z = block(t.z(0));
        t.world()
            .setBlock(x, y, z, Content.copperButton, 2, 3);
        t.spawn(EntityCopperGolem::new, 1, 0);
        EntityCrab parent = t.spawn(EntityCrab::new, -2, 0);
        NBTTagCompound save = new NBTTagCompound();
        parent.writeToNBT(save);
        save.setBoolean("HasEgg", true);
        parent.readFromNBT(save);
        t.sequence()
            .waitUntil("no changes", () -> {
                t.check(parent.hasEgg() && parent.pose() != 3, "started digging");
                t.check(
                    t.world()
                        .getBlockMetadata(x, y, z) == 2,
                    "pressed button");
                return parent.ticksExisted >= 130;
            }, 155)
            .succeed();
    }

    @GameTest(timeout = 40, description = "a lightning strike restores a damaged oxidized golem")
    public static void storm(TestContext t) {
        EntityCopperGolem g = t.spawn(EntityCopperGolem::new, 0, 0);
        g.finish(3);
        g.setHealth(4);
        g.onStruckByLightning(null);
        t.check(g.patina() == 0 && g.getHealth() == g.getMaxHealth(), "recovered");
        g.finish(10);
        g.onStruckByLightning(null);
        t.check(g.patina() == 2 && g.waxed(), "wax preserved");
        t.sequence()
            .waitTicks(2)
            .succeed();
    }
}
