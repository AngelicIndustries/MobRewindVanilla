package industries.angelic.mobrewindvanilla.gametest;

import static industries.angelic.mobrewindvanilla.gametest.MrvRosterGameTests.block;
import static industries.angelic.mobrewindvanilla.gametest.MrvRosterGameTests.hold;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindvanilla.common.entity.EntityAllay;
import industries.angelic.mobrewindvanilla.common.entity.EntityDrowned;
import industries.angelic.mobrewindvanilla.common.entity.EntityLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityParrot;

public final class MrvParityGameTests {

    @GameTest(timeout = 160, description = "a parrot takes off for seeds above it and settles after losing interest")
    public static void flight(TestContext t) {
        t.fill(-1, 0, 2, 1, 2, 4, Blocks.stone);
        EntityPlayer p = t.player("Falconer", 0, 3)
            .entity();
        p.setPosition(t.x(0), t.y(3), t.z(3));
        hold(p, new ItemStack(Items.wheat_seeds));
        EntityParrot bird = t.spawn(EntityParrot::new, 0, -4);
        t.sequence()
            .waitUntil("climbed toward the seeds", () -> bird.airborne() && bird.posY >= t.y(2), 60)
            .then(() -> hold(p, null))
            .waitUntil("landed", () -> bird.onGround && !bird.airborne(), 90)
            .succeed();
    }

    @GameTest(
        timeout = 270,
        description = "helping an axolotl finish its prey removes mining fatigue and grants regeneration")
    public static void support(TestContext t) {
        t.fill(-7, 0, -7, 7, 4, 7, Blocks.water);
        EntityPlayer p = t.player("Rescuer", 3, 0)
            .entity();
        p.addPotionEffect(new net.minecraft.potion.PotionEffect(net.minecraft.potion.Potion.digSlowdown.id, 500, 0));
        t.spawnAt(industries.angelic.mobrewindvanilla.common.entity.EntityAxolotl::new, -1, 2, 0, false);
        net.minecraft.entity.passive.EntitySquid prey = t
            .spawnAt(net.minecraft.entity.passive.EntitySquid::new, 0, 2, 0, false);
        t.sequence()
            .waitUntil("axolotl attacked", () -> prey.getHealth() < 10, 200)
            .then(() -> { prey.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(p), 50); })
            .waitTicks(4)
            .then(
                () -> t.check(
                    p.isPotionActive(net.minecraft.potion.Potion.regeneration)
                        && !p.isPotionActive(net.minecraft.potion.Potion.digSlowdown),
                    "support"))
            .succeed();
    }

    @GameTest(timeout = 155, description = "a tame bird rides its owner and gets off when they sneak")
    public static void shoulder(TestContext t) {
        EntityPlayer p = t.player("Shoulder", 1, 0)
            .entity();
        EntityParrot e = t.spawn(EntityParrot::new, 0, 0);
        e.func_152115_b(
            p.getUniqueID()
                .toString());
        e.setTamed(true);
        t.sequence()
            .waitTicks(105)
            .then(() -> {
                if (!e.isRiding()) {
                    e.setPosition(p.posX, p.posY, p.posZ);
                    e.onCollideWithPlayer(p);
                }
                t.check(p.riddenByEntity == e, "parrot mounted");
                p.setSneaking(true);
            })
            .waitTicks(4)
            .then(() -> {
                t.check(p.riddenByEntity == null && e.ridingEntity == null, "dismount");
                MrvGameTests.healthy(t, e);
            })
            .succeed();
    }

    @GameTest(timeout = 180, description = "allay heals over time and delivers to a played note block before the owner")
    public static void note(TestContext t) {
        MrvRosterGameTests.allowTransfers(t);
        t.setBlock(2, 0, 0, Blocks.noteblock);
        EntityPlayer p = t.player("Music", -4, 0)
            .entity();
        EntityAllay a = t.spawn(EntityAllay::new, 0, 0);
        a.setHealth(2);
        hold(p, new ItemStack(Items.diamond));
        t.check(a.interact(p), "owner");
        int x = block(t.x(2)), y = block(t.y(0)), z = block(t.z(0));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS
            .post(new net.minecraftforge.event.world.NoteBlockEvent.Play(t.world(), x, y, z, 0, 10, 0));
        EntityItem item = new EntityItem(t.world(), t.x(0), t.y(0), t.z(0), new ItemStack(Items.diamond, 4));
        t.world()
            .spawnEntityInWorld(item);
        t.sequence()
            .waitUntil("returns cargo to note block", () -> item.isDead && !a.carrying(), 135)
            .waitTicks(22)
            .then(() -> {
                java.util.List<?> result = t.world()
                    .getEntitiesWithinAABB(
                        EntityItem.class,
                        net.minecraft.util.AxisAlignedBB.getBoundingBox(x - 1, y, z - 1, x + 2, y + 3, z + 2));
                int count = 0;
                for (Object drop : result) {
                    ItemStack stack = ((EntityItem) drop).getEntityItem();
                    if (stack.getItem() == Items.diamond) count += stack.stackSize;
                }
                t.check(count == 4 && !p.inventory.hasItem(Items.diamond), "cargo location and quantity");
            })
            .waitTicks(12)
            .then(() -> t.check(a.getHealth() > 2, "healing"))
            .succeed();
    }

    @GameTest(timeout = 60, description = "goat pauses and lowers its head before charging")
    public static void warning(TestContext t) {
        industries.angelic.mobrewindvanilla.common.entity.EntityGoat goat = t
            .spawn(industries.angelic.mobrewindvanilla.common.entity.EntityGoat::new, -2, 0);
        NBTTagCompound ready = new NBTTagCompound();
        goat.writeToNBT(ready);
        ready.setInteger("RamCooldown", 0);
        goat.readFromNBT(ready);
        net.minecraft.entity.passive.EntityCow cow = t.spawn(net.minecraft.entity.passive.EntityCow::new, 2, 0);
        t.sequence()
            .waitUntil("lowers head", goat::lowered, 30)
            .waitTicks(12)
            .then(() -> t.check(goat.lowered() && cow.getHealth() == cow.getMaxHealth(), "warning interval"))
            .succeed();
    }

    @GameTest(timeout = 850, description = "pack and carpet save independently on a llama")
    public static void decor(TestContext t) {
        EntityPlayer p = t.player("Carpet", 2, 0)
            .entity();
        EntityLlama l = t.spawn(EntityLlama::new, 0, 0);
        hold(p, new ItemStack(Blocks.chest));
        t.check(!l.interact(p) && !l.packed(), "wild llama refused pack");
        hold(p, new ItemStack(Items.wheat, 10));
        for (int i = 0; i < 10; i++) l.interact(p);
        t.check(l.interact(p) && p.ridingEntity == l, "mounted");
        t.sequence()
            .waitUntil("tame", l::tamed, 800)
            .then(() -> {
                p.mountEntity(null);
                hold(p, new ItemStack(Blocks.carpet, 1, 14));
                t.check(l.interact(p) && p.getHeldItem() == null, "equipped");
                hold(p, new ItemStack(Blocks.chest));
                t.check(l.interact(p), "packed");
                NBTTagCompound data = new NBTTagCompound();
                l.writeToNBT(data);
                EntityLlama other = new EntityLlama(t.world());
                other.readFromNBT(data);
                t.check(other.tamed() && other.carpet() == 14 && other.packed(), "saved pack");
                hold(p, new ItemStack(Items.shears));
                t.check(l.interact(p) && l.carpet() == -1 && l.packed(), "removed only carpet");
            })
            .succeed();
    }

    @GameTest(timeout = 30, description = "cookies poison parrots")
    public static void cookie(TestContext t) {
        EntityPlayer p = t.player("Baker", 2, 0)
            .entity();
        EntityParrot e = t.spawn(EntityParrot::new, 0, 0);
        hold(p, new ItemStack(Items.cookie));
        t.check(e.interact(p) && !e.isEntityAlive() && p.getHeldItem() == null, "lethal cookie");
        t.sequence()
            .waitTicks(2)
            .succeed();
    }

    @GameTest(timeout = 980, description = "a submerged zombie converts after 45 seconds with its equipment and name")
    public static void submerged(TestContext t) {
        t.fill(-6, 0, -6, 6, 5, 6, Blocks.water);
        t.fill(-6, 6, -6, 6, 6, 6, Blocks.stone);
        net.minecraft.entity.monster.EntityZombie z = t
            .spawnAt(net.minecraft.entity.monster.EntityZombie::new, 0, 1, 0, false);
        z.setCustomNameTag("Diver");
        z.setCurrentItemOrArmor(0, new ItemStack(Items.iron_axe));
        t.sequence()
            .waitTicks(880)
            .then(() -> t.check(z.isEntityAlive(), "premature conversion"))
            .waitUntil("conversion", () -> z.isDead, 75)
            .then(() -> {
                java.util.List<?> converted = t.world()
                    .getEntitiesWithinAABB(EntityDrowned.class, z.boundingBox.expand(4, 4, 4));
                t.check(converted.size() == 1, "exactly one drowned");
                EntityDrowned d = (EntityDrowned) converted.get(0);
                t.check(
                    d.getHeldItem() != null && d.getHeldItem()
                        .getItem() == Items.iron_axe && "Diver".equals(d.getCustomNameTag()),
                    "equipment and name");
            })
            .succeed();
    }
}
