package industries.angelic.mobrewindvanilla.gametest;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import industries.angelic.behavioral.gametest.GameTests;

@Mod(
    modid = "mobrewindvanillatests",
    name = "Vanilla game tests",
    version = "1",
    dependencies = "required-after:mobrewindvanilla;required-after:behavioral",
    acceptableRemoteVersions = "*")
public final class VanillaTestsMod {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (cpw.mods.fml.common.Loader.isModLoaded("etfuturum")) GameTests.register(MrvEfrGameTests.class);
        GameTests.register(MrvGameTests.class);
        GameTests.register(MrvParityGameTests.class);
        GameTests.register(MrvCrowdGameTests.class);
        GameTests.register(MrvRosterGameTests.class);
        GameTests.register(MrvVoteGameTests.class);
        GameTests.register(MrvSafetyGameTests.class);
    }
}
