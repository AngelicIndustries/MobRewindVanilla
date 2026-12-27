package industries.angelic.mobrewindvanilla;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = MobRewindVanilla.MODID,
    name = "Mob Rewind: Vanilla",
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:behavioral;required-after:modularui2@[2.4.4-1.7.10,);after:IronChest;after:biomic;after:etfuturum;after:nimble-spiders;after:uraltezauber;required-after:depensurer@[0.0.1,)",
    guiFactory = "industries.angelic.mobrewindvanilla.gui.GuiFactory",
    customProperties = { @Mod.CustomProperty(k = "license", v = "LGPLv3"),
        @Mod.CustomProperty(k = "issueTrackerUrl", v = "https://github.com/AngelicIndustries/MobRewindVanilla/issues"),
        @Mod.CustomProperty(k = "iconFile", v = "assets/mobrewindvanilla/logo.png"),
        @Mod.CustomProperty(k = "backgroundFile", v = "assets/mobrewindvanilla/background.png") })
public final class MobRewindVanilla {

    public static final String MODID = "mobrewindvanilla", MODGROUP = "industries.angelic";
    public static final Logger LOG = LogManager.getLogger(MODID);
    @Mod.Instance(MODID)
    public static MobRewindVanilla instance;
    @SidedProxy(
        clientSide = "industries.angelic.mobrewindvanilla.ClientProxy",
        serverSide = "industries.angelic.mobrewindvanilla.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void construct(cpw.mods.fml.common.event.FMLConstructionEvent e) {
        if (e.getSide()
            .isClient()) industries.angelic.mobrewindvanilla.client.ModernAssets.request();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        proxy.preInit(e);
    }

    @Mod.EventHandler
    public void removedItems(cpw.mods.fml.common.event.FMLMissingMappingsEvent event) {
        for (cpw.mods.fml.common.event.FMLMissingMappingsEvent.MissingMapping entry : event.get())
            if ((MODID + ":crab_claw").equals(entry.name)) entry.ignore();
    }

    @Mod.EventHandler
    public void ready(cpw.mods.fml.common.event.FMLPostInitializationEvent event) {
        industries.angelic.mobrewindvanilla.common.entity.SortingChests.init();
        industries.angelic.mobrewindvanilla.common.entity.EntityCrab.findKelp();
    }

    // Mo' Creatures registers its mobs during post-init.
    @Mod.EventHandler
    public void loadComplete(cpw.mods.fml.common.event.FMLLoadCompleteEvent event) {
        industries.angelic.mobrewindvanilla.common.entity.FrogDiet.init();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        proxy.init();
    }
}
