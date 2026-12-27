package industries.angelic.mobrewindvanilla.gametest;

import static industries.angelic.mobrewindvanilla.gametest.MrvRosterGameTests.block;
import static industries.angelic.mobrewindvanilla.gametest.MrvRosterGameTests.hold;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.common.entity.EntityAxolotl;
import industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrog;
import industries.angelic.mobrewindvanilla.common.entity.EntityGlowFrame;
import industries.angelic.mobrewindvanilla.common.entity.EntityGlowSquid;

public final class MrvSafetyGameTests {

    public static final class Protection {

        boolean deny = true;
        int calls;

        @SubscribeEvent
        public void protect(BlockEvent.PlaceEvent e) {
            calls++;
            if (deny) e.setCanceled(true);
        }
    }

    @GameTest(timeout = 50, description = "cancelled water placement keeps the axolotl bucket intact")
    public static void blockedBucket(TestContext t) {
        EntityPlayer p = t.player("Aquarist", 2, 0)
            .entity();
        EntityAxolotl a = t.spawn(EntityAxolotl::new, -1, 0);
        a.color(3);
        a.setCustomNameTag("Lake");
        hold(p, new ItemStack(Items.water_bucket));
        t.check(a.interact(p) && a.isDead, "capture");
        int x = block(t.x(0)), y = block(t.y(0)), z = block(t.z(0));
        Protection listener = new Protection();
        MinecraftForge.EVENT_BUS.register(listener);
        t.onEnd(() -> MinecraftForge.EVENT_BUS.unregister(listener));
        ItemStack bucket = p.getHeldItem();
        t.check(!bucket.tryPlaceItemIntoWorld(p, t.world(), x, y - 1, z, 1, 0, 0, 0) && listener.calls == 1, "denied");
        t.check(
            t.world()
                .isAirBlock(x, y, z) && p.getHeldItem() == bucket
                && bucket.stackSize == 1,
            "water or bucket changed");
        listener.deny = false;
        t.check(
            bucket.tryPlaceItemIntoWorld(p, t.world(), x, y - 1, z, 1, 0, 0, 0) && p.getHeldItem()
                .getItem() == Items.bucket,
            "release");
        t.sequence()
            .waitTicks(3)
            .then(() -> {
                java.util.List<?> young = t.world()
                    .getEntitiesWithinAABB(EntityAxolotl.class, a.boundingBox.expand(6, 6, 6));
                t.check(
                    young.size() == 1 && ((EntityAxolotl) young.get(0)).color() == 3
                        && "Lake".equals(((EntityAxolotl) young.get(0)).getCustomNameTag()),
                    "single named axolotl");
            })
            .succeed();
    }

    @GameTest(timeout = 60, description = "glow squid needs complete darkness below the ceiling")
    public static void depth(TestContext t) {
        World w = t.world();
        int x = block(t.x(0)), y = Content.squidCeiling, z = block(t.z(0));
        int base = block(t.y(0));
        t.fill(-2, y - base - 1, -2, 2, y - base + 2, 2, Blocks.stone);
        t.fill(-1, y - base, -1, 1, y - base + 1, 1, Blocks.water);
        EntityGlowSquid squid = new EntityGlowSquid(w);
        for (int h = y; h <= y + 1; h++) {
            w.setLightValue(EnumSkyBlock.Sky, x, h, z, 0);
            w.setLightValue(EnumSkyBlock.Block, x, h, z, 0);
            squid.setPosition(x + .5, h, z + .5);
            t.check(squid.getCanSpawnHere() == (h == y), "spawn at Y " + h);
        }
        squid.setPosition(x + .5, y, z + .5);
        w.setLightValue(EnumSkyBlock.Block, x, y, z, 1);
        t.check(!squid.getCanSpawnHere(), "light one");
        t.sequence()
            .waitTicks(2)
            .succeed();
    }

    @GameTest(timeout = 140, description = "golems leave input chests alone with mobGriefing off")
    public static void protectedChest(TestContext t) {
        t.setBlock(1, 0, 0, Blocks.trapped_chest);
        TileEntityChest c = (TileEntityChest) t.world()
            .getTileEntity(block(t.x(1)), block(t.y(0)), block(t.z(0)));
        c.setInventorySlotContents(0, new ItemStack(Items.emerald, 5));
        EntityCopperGolem g = t.spawn(EntityCopperGolem::new, 0, 0);
        t.sequence()
            .waitTicks(105)
            .then(() -> t.check(!g.carrying() && c.getStackInSlot(0).stackSize == 5, "removed stack"))
            .succeed();
    }

    @GameTest(timeout = 60, description = "a framed map keeps its rotation when saved")
    public static void frame(TestContext t) {
        EntityPlayer p = t.player("Mapper", 2, 0)
            .entity();
        t.setBlock(0, 1, 0, Blocks.stone);
        int x = block(t.x(0)), y = block(t.y(1)), z = block(t.z(0));
        hold(p, new ItemStack(Content.frame));
        t.check(Content.frame.onItemUse(p.getHeldItem(), p, t.world(), x, y, z, 3, 0, 0, 0), "mount");
        EntityGlowFrame f = (EntityGlowFrame) t.world()
            .getEntitiesWithinAABB(EntityGlowFrame.class, p.boundingBox.expand(6, 6, 6))
            .get(0);
        hold(p, new ItemStack(Items.filled_map, 1, 43));
        t.check(f.interactFirst(p) && f.interactFirst(p), "insert, rotate");
        NBTTagCompound n = new NBTTagCompound();
        f.writeToNBT(n);
        EntityGlowFrame copy = new EntityGlowFrame(t.world());
        copy.readFromNBT(n);
        t.check(
            copy.getRotation() == 1 && copy.getDisplayedItem()
                .getItemDamage() == 43 && copy.hangingDirection == f.hangingDirection,
            "saved frame");
        t.sequence()
            .waitTicks(5)
            .then(() -> t.check(!f.isDead, "still mounted"))
            .succeed();
    }

    @GameTest(timeout = 50, description = "all three adult frog colors survive reload")
    public static void climates(TestContext t) {
        int id = t.world()
            .getBiomeGenForCoords(block(t.x(0)), block(t.z(0))).biomeID;
        Integer saved = Content.climates.get(id);
        t.onEnd(() -> {
            if (saved == null) Content.climates.remove(id);
            else Content.climates.put(id, saved);
        });
        for (int i = 0; i < 3; i++) {
            Content.climates.put(id, i);
            EntityFrog f = new EntityFrog(t.world());
            f.setPosition(t.x(0), t.y(0), t.z(0));
            f.onSpawnWithEgg(null);
            NBTTagCompound n = new NBTTagCompound();
            f.writeToNBT(n);
            Content.climates.put(id, (i + 1) % 3);
            EntityFrog copy = new EntityFrog(t.world());
            copy.readFromNBT(n);
            t.check(copy.variant() == i, "variant " + i);
        }
        t.sequence()
            .waitTicks(2)
            .succeed();
    }
}
