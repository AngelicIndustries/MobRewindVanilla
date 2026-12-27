package industries.angelic.mobrewindvanilla.gametest;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;

import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrog;
import industries.angelic.mobrewindvanilla.common.entity.EntityGlowSquid;
import industries.angelic.mobrewindvanilla.common.entity.EntityTadpole;

public final class MrvGameTests {

    @GameTest(timeout = 250, description = "attacked squid dims, reloads and recovers")
    public static void glowSquid(TestContext t) {
        t.fill(-8, 0, -8, 8, 4, 8, Blocks.water);
        EntityGlowSquid s = t.spawnAt(EntityGlowSquid::new, 0, 2, 0, false);
        EntityPlayer p = t.player("Diver", 2, 0)
            .undying()
            .entity();
        t.sequence()
            .waitTicks(4)
            .then(() -> {
                s.attackEntityFrom(DamageSource.causePlayerDamage(p), 1);
                t.check(s.darkTicks() == 100, "dim timer");
                NBTTagCompound n = new NBTTagCompound();
                s.writeToNBT(n);
                EntityGlowSquid copy = new EntityGlowSquid(t.world());
                copy.readFromNBT(n);
                t.check(copy.darkTicks() == 100, "saved timer");
            })
            .waitTicks(103)
            .then(() -> {
                t.check(s.darkTicks() == 0, "brightness");
                healthy(t, s);
            })
            .succeed();
    }

    static void healthy(TestContext t, EntityLiving e) {
        t.check(
            e.isEntityAlive() && t.brain(e) != null
                && !t.brain(e)
                    .hasFailed()
                && t.brain(e)
                    .foreignWrites() == 0,
            "brain or foreign writes: " + e.getClass()
                .getSimpleName());
    }

    private static void makeTiny(EntitySlime slime) {
        NBTTagCompound tag = new NBTTagCompound();
        slime.writeEntityToNBT(tag);
        tag.setInteger("Size", 0);
        slime.readEntityFromNBT(tag);
    }

    @GameTest(timeout = 500, description = "a frog catches the smallest magma cube and gets one froglight")
    public static void tongue(TestContext t) {
        EntityFrog f = t.spawn(EntityFrog::new, -2, 0);
        EntityMagmaCube slime = t.spawn(EntityMagmaCube::new, -1, 0);
        makeTiny(slime);
        t.sequence()
            .waitUntil("frog strikes", () -> f.eating(slime), 350)
            .then(() -> {
                t.check(slime.isEntityAlive(), "instant bite");
                t.check(f.tongueTime(f.ticksExisted) == 0, "late animation start");
            })
            .waitTicks(6)
            .then(() -> t.check(slime.isEntityAlive() && f.eating(slime), "short catch"))
            .waitTicks(1)
            .then(() -> {
                t.check(!slime.isEntityAlive() && slime.isDead, "cube still visible after bite");
                t.check(f.eating(slime), "animation cut off by bite");
                healthy(t, f);
                int count = 0;
                for (Object obj : t.world()
                    .getEntitiesWithinAABB(EntityItem.class, f.boundingBox.expand(6, 6, 6)))
                    if (((EntityItem) obj).getEntityItem()
                        .getUnlocalizedName()
                        .contains("froglight")) count++;
                t.check(count == 1, "expected one light, got " + count);
            })
            .waitTicks(5)
            .then(() -> t.check(f.tongue() == -1, "tongue stuck after swallow"))
            .succeed();
    }

    @GameTest(timeout = 250, description = "a frog approaches visible prey before casting its tongue")
    public static void tonguePursuit(TestContext t) {
        EntityFrog frog = t.spawn(EntityFrog::new, -3, 0);
        EntitySlime slime = t.spawn(EntitySlime::new, 2, 0);
        makeTiny(slime);
        t.sequence()
            .waitTicks(1)
            .then(() -> t.check(frog.tongue() == -1, "cast from five blocks away"))
            .waitUntil("close the gap", () -> frog.eating(slime), 220)
            .waitTicks(8)
            .then(() -> {
                t.check(slime.isDead, "missed catch");
                healthy(t, frog);
            })
            .succeed();
    }

    @GameTest(timeout = 100, description = "a hit during the catch interrupts the tongue and spares the slime")
    public static void tongueInterrupted(TestContext t) {
        EntityFrog frog = t.spawn(EntityFrog::new, 0, 0);
        EntitySlime slime = t.spawn(EntitySlime::new, 1, 0);
        makeTiny(slime);
        t.sequence()
            .waitUntil("tongue out", () -> frog.eating(slime), 70)
            .waitTicks(2)
            .then(() -> frog.attackEntityFrom(DamageSource.generic, 1))
            .waitTicks(6)
            .then(() -> {
                t.check(frog.tongue() == -1 && slime.isEntityAlive(), "swallowed while panicking");
                healthy(t, frog);
            })
            .succeed();
    }

    @GameTest(timeout = 100, description = "naming prey during a catch protects it before the bite")
    public static void tongueName(TestContext t) {
        EntityFrog frog = t.spawn(EntityFrog::new, 0, 0);
        EntitySlime slime = t.spawn(EntitySlime::new, 1, 0);
        makeTiny(slime);
        t.sequence()
            .waitUntil("tongue out", () -> frog.eating(slime), 70)
            .then(() -> slime.setCustomNameTag("Jelly"))
            .waitTicks(15)
            .then(() -> {
                t.check(slime.isEntityAlive() && frog.tongue() == -1, "ate a named slime");
                healthy(t, frog);
            })
            .succeed();
    }

    @GameTest(timeout = 100, description = "meal color and remaining teleport time survive a save and expire")
    public static void frogMeal(TestContext t) {
        EntityFrog frog = t.spawn(EntityFrog::new, 0, 0);
        NBTTagCompound data = new NBTTagCompound();
        frog.writeEntityToNBT(data);
        data.setInteger("MealColor", 0x589);
        data.setInteger("MealGlow", 27);
        data.setInteger("EndermiteBlinks", 22);
        data.setInteger("NextBlink", 9);
        frog.readEntityFromNBT(data);
        t.sequence()
            .waitTicks(4)
            .then(() -> {
                NBTTagCompound saved = new NBTTagCompound();
                frog.writeEntityToNBT(saved);
                EntityFrog copy = new EntityFrog(t.world());
                copy.readEntityFromNBT(saved);
                t.check(copy.mealColor() == 0x589 && copy.glowTicks() == frog.glowTicks(), "lost glow on load");
                t.check(copy.blinkTicks() > 0 && copy.blinkTicks() == frog.blinkTicks(), "lost blink timer");
            })
            .waitTicks(30)
            .then(() -> {
                t.check(frog.mealColor() == 0 && frog.blinkTicks() == 0, "meal lasted too long");
                healthy(t, frog);
            })
            .succeed();
    }

    @GameTest(timeout = 550, description = "a breeding pair lays one clutch, hatching produces two to five young")
    public static void clutch(TestContext t) {
        t.fill(-4, -1, 2, 4, -1, 4, Blocks.water);
        EntityFrog a = t.spawn(EntityFrog::new, 0, 0), b = t.spawn(EntityFrog::new, 1, 0);
        a.func_146082_f(null);
        b.func_146082_f(null);
        t.sequence()
            .waitUntil("parents finish", () -> !a.isInLove() && !b.isInLove() && !a.carrying() && !b.carrying(), 420)
            .then(() -> {
                int count = 0;
                for (int x = -4; x <= 4; x++) for (int z = 2; z <= 4; z++) {
                    int xx = MathHelper.floor_double(t.x(x)), yy = MathHelper.floor_double(t.y(0)),
                        zz = MathHelper.floor_double(t.z(z));
                    if (t.world()
                        .getBlock(xx, yy, zz) == Content.spawn) {
                        count++;
                        Content.spawn.updateTick(t.world(), xx, yy, zz, t.world().rand);
                    }
                }
                t.check(count == 1, "clutches " + count);
                int young = t.world()
                    .getEntitiesWithinAABB(EntityTadpole.class, a.boundingBox.expand(14, 5, 14))
                    .size();
                t.check(young >= 2 && young <= 5, "young " + young);
            })
            .succeed();
    }

    @GameTest(timeout = 100, description = "a named tadpole survives the bucket and matures once")
    public static void bucket(TestContext t) {
        t.fill(-3, 0, -3, 3, 1, 3, Blocks.water);
        EntityTadpole tad = t.spawnAt(EntityTadpole::new, 0, 1, 0, false);
        EntityPlayer p = t.player("Keeper", 4, 0)
            .entity();
        p.inventory.setInventorySlotContents(0, new ItemStack(Items.water_bucket));
        tad.setCustomNameTag("Sprout");
        tad.age(23999);
        t.check(tad.interact(p) && tad.isDead, "pickup");
        int x = (int) Math.floor(t.x(0)), y = (int) Math.floor(t.y(-1)), z = (int) Math.floor(t.z(0));
        t.check(Content.tadpole.onItemUse(p.getHeldItem(), p, t.world(), x, y, z, 1, 0, 0, 0), "release");
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                java.util.List<?> list = t.world()
                    .getEntitiesWithinAABB(EntityFrog.class, tad.boundingBox.expand(5, 5, 5));
                t.check(
                    list.size() == 1 && "Sprout".equals(((EntityFrog) list.get(0)).getCustomNameTag()),
                    "name or growth");
            })
            .succeed();
    }

    @GameTest(timeout = 300, description = "a frog cannot bite through stone or stay locked on unreachable prey")
    public static void unreachable(TestContext t) {
        t.fill(-1, 0, -1, 1, 3, 1, Blocks.stone);
        t.setBlock(0, 0, 0, Blocks.air);
        t.setBlock(0, 1, 0, Blocks.air);
        EntityMagmaCube cube = t.spawn(EntityMagmaCube::new, 0, 0);
        makeTiny(cube);
        EntityFrog f = t.spawn(EntityFrog::new, -3, 0);
        t.sequence()
            .waitTicks(160)
            .then(() -> {
                healthy(t, f);
                t.check(cube.isEntityAlive() && f.tongue() == -1, "bite through wall");
            })
            .succeed();
    }

    @GameTest(timeout = 100, description = "a pending clutch survives reload, and drained frogspawn never hatches")
    public static void bank(TestContext t) {
        t.setBlock(0, -1, 0, Blocks.water);
        EntityFrog f = t.spawn(EntityFrog::new, 1, 0);
        NBTTagCompound n = new NBTTagCompound();
        f.writeToNBT(n);
        n.setBoolean("Clutch", true);
        f.readFromNBT(n);
        int x = MathHelper.floor_double(t.x(0)), y = MathHelper.floor_double(t.y(0)),
            z = MathHelper.floor_double(t.z(0));
        t.sequence()
            .waitUntil("laid", () -> !f.carrying(), 60)
            .then(() -> {
                t.check(
                    t.world()
                        .getBlock(x, y, z) == Content.spawn,
                    "clutch");
                t.world()
                    .setBlock(x, y - 1, z, Blocks.stone);
                Content.spawn.updateTick(t.world(), x, y, z, t.world().rand);
                t.check(
                    t.world()
                        .isAirBlock(x, y, z)
                        && t.world()
                            .getEntitiesWithinAABB(EntityTadpole.class, f.boundingBox.expand(5, 5, 5))
                            .isEmpty(),
                    "dry hatch");
            })
            .succeed();
    }
}
