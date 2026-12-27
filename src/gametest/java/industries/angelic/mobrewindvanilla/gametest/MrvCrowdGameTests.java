package industries.angelic.mobrewindvanilla.gametest;

import net.minecraft.init.Blocks;

import industries.angelic.behavioral.gametest.CrowdCost;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindvanilla.common.entity.EntityAllay;
import industries.angelic.mobrewindvanilla.common.entity.EntityAxolotl;
import industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem;
import industries.angelic.mobrewindvanilla.common.entity.EntityCrab;
import industries.angelic.mobrewindvanilla.common.entity.EntityDrowned;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrog;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrostbite;
import industries.angelic.mobrewindvanilla.common.entity.EntityGlowSquid;
import industries.angelic.mobrewindvanilla.common.entity.EntityGoat;
import industries.angelic.mobrewindvanilla.common.entity.EntityLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityMoobloom;
import industries.angelic.mobrewindvanilla.common.entity.EntityParched;
import industries.angelic.mobrewindvanilla.common.entity.EntityParrot;
import industries.angelic.mobrewindvanilla.common.entity.EntityTadpole;
import industries.angelic.mobrewindvanilla.common.entity.EntityTraderLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityVex;

public final class MrvCrowdGameTests {

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 pregnant frogs without a pool")
    public static void noPool(TestContext t) {
        CrowdCost.check(t, 100, 1.5, w -> {
            EntityFrog f = new EntityFrog(w);
            net.minecraft.nbt.NBTTagCompound n = new net.minecraft.nbt.NBTTagCompound();
            f.writeEntityToNBT(n);
            n.setBoolean("Clutch", true);
            f.readEntityFromNBT(n);
            return f;
        });
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 GlowSquid against vanilla zombies")
    public static void crowdGlowSquid(TestContext t) {
        t.fill(-20, 0, -20, 20, 3, 20, Blocks.water);
        CrowdCost.check(t, 100, 1.5, EntityGlowSquid::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Frog against vanilla zombies")
    public static void crowdFrog(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityFrog::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Tadpole against vanilla zombies")
    public static void crowdTadpole(TestContext t) {
        t.fill(-20, 0, -20, 20, 3, 20, Blocks.water);
        CrowdCost.check(t, 100, 1.5, EntityTadpole::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Moobloom against vanilla zombies")
    public static void crowdMoobloom(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityMoobloom::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Crab against vanilla zombies")
    public static void crowdCrab(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityCrab::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Goat against vanilla zombies")
    public static void crowdGoat(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityGoat::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Llama against vanilla zombies")
    public static void crowdLlama(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityLlama::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 TraderLlama against vanilla zombies")
    public static void crowdTraderLlama(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityTraderLlama::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Parrot against vanilla zombies")
    public static void crowdParrot(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityParrot::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Axolotl against vanilla zombies")
    public static void crowdAxolotl(TestContext t) {
        t.fill(-20, 0, -20, 20, 3, 20, Blocks.water);
        CrowdCost.check(t, 100, 1.5, EntityAxolotl::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Allay against vanilla zombies")
    public static void crowdAllay(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityAllay::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 CopperGolem against vanilla zombies")
    public static void crowdCopperGolem(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityCopperGolem::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Drowned against vanilla zombies")
    public static void crowdDrowned(TestContext t) {
        t.fill(-20, 0, -20, 20, 3, 20, Blocks.water);
        CrowdCost.check(t, 100, 1.5, EntityDrowned::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Frostbite against vanilla zombies")
    public static void crowdFrostbite(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityFrostbite::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Parched against vanilla zombies")
    public static void crowdParched(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityParched::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "100 Vex against vanilla zombies")
    public static void crowdVex(TestContext t) {
        CrowdCost.check(t, 100, 1.5, EntityVex::new);
    }
}
