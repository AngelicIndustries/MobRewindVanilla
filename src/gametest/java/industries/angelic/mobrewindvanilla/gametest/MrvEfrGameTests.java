package industries.angelic.mobrewindvanilla.gametest;

import static industries.angelic.mobrewindvanilla.gametest.MrvRosterGameTests.block;
import static industries.angelic.mobrewindvanilla.gametest.MrvRosterGameTests.hold;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.Efr;
import industries.angelic.mobrewindvanilla.common.block.GlowSign;
import industries.angelic.mobrewindvanilla.common.entity.EntityAllay;
import industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem;
import industries.angelic.mobrewindvanilla.common.entity.EntityMoobloom;
import industries.angelic.mobrewindvanilla.common.entity.EntityParrot;

public final class MrvEfrGameTests {

    private static PlayerInteractEvent click(TestContext t, EntityPlayer p) {
        return new PlayerInteractEvent(
            p,
            PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK,
            block(t.x(0)),
            block(t.y(0)),
            block(t.z(0)),
            1,
            t.world());
    }

    @GameTest(timeout = 50, description = "EFR copper, pumpkin, honeycomb, axe and ingot work on the same golem")
    public static void copper(TestContext t) {
        EntityPlayer p = t.player("Builder", 2, 0)
            .entity();
        t.check(Efr.copperBlock != null && Efr.copper != null && Efr.honeycomb != null, "copper registry");
        t.setBlock(0, 0, 0, Efr.copperBlock);
        hold(p, new ItemStack(Blocks.pumpkin));
        new Content().use(click(t, p));
        java.util.List<?> found = t.world()
            .getEntitiesWithinAABB(EntityCopperGolem.class, p.boundingBox.expand(5, 4, 5));
        t.check(found.size() == 1 && p.getHeldItem() == null, "pumpkin created a golem");
        EntityCopperGolem g = (EntityCopperGolem) found.get(0);
        hold(p, new ItemStack(Efr.honeycomb));
        t.check(g.interact(p) && g.waxed(), "wax");
        hold(p, new ItemStack(Items.iron_axe));
        t.check(g.interact(p) && !g.waxed(), "remove wax");
        g.setHealth(g.getMaxHealth() - 5);
        hold(p, new ItemStack(Efr.copper));
        t.check(g.interact(p) && g.getHealth() == g.getMaxHealth(), "repair");
        t.sequence()
            .waitTicks(2)
            .succeed();
    }

    @GameTest(timeout = 60, description = "a jukebox lets a dancing allay duplicate once with EFR amethyst")
    public static void dance(TestContext t) {
        t.check(Efr.amethyst != null, "amethyst registry");
        EntityPlayer p = t.player("Listener", 3, 0)
            .entity();
        EntityAllay e = t.spawn(EntityAllay::new, 1, 0);
        int x = block(t.x(0)), y = block(t.y(0)), z = block(t.z(0));
        t.world()
            .setBlock(x, y, z, Blocks.jukebox, 1, 3);
        new Content().use(click(t, p));
        t.sequence()
            .waitUntil("dancing", e::dancing, 20)
            .then(() -> {
                hold(p, new ItemStack(Efr.amethyst, 2));
                t.check(e.interact(p) && e.cooldown() == 6000 && p.getHeldItem().stackSize == 1, "duplication");
                java.util.List<?> allays = t.world()
                    .getEntitiesWithinAABB(EntityAllay.class, e.boundingBox.expand(5, 5, 5));
                t.check(
                    allays.size() == 2 && ((EntityAllay) allays.get(0)).cooldown() > 0
                        && ((EntityAllay) allays.get(1)).cooldown() > 0,
                    "both cooling down");
                t.setBlock(0, 0, 0, Blocks.air);
            })
            .waitTicks(4)
            .then(() -> t.check(!e.dancing(), "record ended"))
            .succeed();
    }

    @GameTest(timeout = 50, description = "EFR signs keep their original block, orientation and text")
    public static void signs(TestContext t) {
        EntityPlayer p = t.player("Carver", 2, 0)
            .entity();
        int count = 0;
        int x = block(t.x(0)), y = block(t.y(0)), z = block(t.z(0));
        for (Object b : Block.blockRegistry) {
            if (!(b instanceof GlowSign sign) || sign.original == Blocks.standing_sign
                || sign.original == Blocks.wall_sign) continue;
            int meta = sign.post ? 7 : 2;
            t.setBlock(0, 0, 1, Blocks.stone);
            t.world()
                .setBlock(x, y, z, sign.original, meta, 2);
            ((TileEntitySign) t.world()
                .getTileEntity(x, y, z)).signText[2] = "Pine";
            for (int i = 0; i < 2; i++) {
                hold(p, new ItemStack(i == 0 ? Content.ink : Items.dye));
                GlowSign.apply(click(t, p));
                TileEntitySign text = (TileEntitySign) t.world()
                    .getTileEntity(x, y, z);
                t.check(
                    t.world()
                        .getBlock(x, y, z) == (i == 0 ? sign : sign.original) && text.getBlockMetadata() == meta
                        && "Pine".equals(text.signText[2]),
                    "sign " + sign.texture);
            }
            count++;
        }
        t.check(count > 0, "wood signs");
        t.sequence()
            .waitTicks(2)
            .succeed();
    }

    @GameTest(timeout = 70, description = "EFR bee picks up nectar from an adult Moobloom")
    public static void pollination(TestContext t) throws ReflectiveOperationException {
        t.check(Efr.bees(), "bee class");
        EntityLiving bee = (EntityLiving) Class.forName("ganymedes01.etfuturum.entities.EntityBee")
            .getConstructor(net.minecraft.world.World.class)
            .newInstance(t.world());
        bee.setPosition(t.x(1), t.y(1), t.z(0));
        t.world()
            .spawnEntityInWorld(bee);
        t.check(Efr.visiting(bee), "fresh bee");
        java.lang.reflect.Method nectar = bee.getClass()
            .getMethod("hasNectar");
        t.spawn(EntityMoobloom::new, 0, 0);
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                try {
                    t.check((Boolean) nectar.invoke(bee), "nectar");
                } catch (ReflectiveOperationException ex) {
                    throw new IllegalStateException(ex);
                }
            })
            .succeed();
    }

    @GameTest(timeout = 30, description = "parrots can be tamed with EFR beetroot seeds")
    public static void seeds(TestContext t) {
        EntityPlayer p = t.player("Seeds", 2, 0)
            .entity();
        EntityParrot e = t.spawn(EntityParrot::new, 0, 0);
        t.check(Efr.beetroot != null, "beetroot registry");
        hold(p, new ItemStack(Efr.beetroot, 64));
        e.getRNG()
            .setSeed(42);
        for (int i = 0; i < 64 && !e.isTamed(); i++) e.interact(p);
        t.check(e.isTamed() && e.func_152114_e(p), "tamed");
        t.sequence()
            .waitTicks(2)
            .succeed();
    }
}
