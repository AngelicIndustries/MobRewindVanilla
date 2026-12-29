package industries.angelic.mobrewindvanilla;

import static industries.angelic.mobrewindvanilla.MobRewindVanilla.MODID;
import static net.minecraftforge.common.BiomeDictionary.Type.BEACH;
import static net.minecraftforge.common.BiomeDictionary.Type.COLD;
import static net.minecraftforge.common.BiomeDictionary.Type.FOREST;
import static net.minecraftforge.common.BiomeDictionary.Type.HILLS;
import static net.minecraftforge.common.BiomeDictionary.Type.JUNGLE;
import static net.minecraftforge.common.BiomeDictionary.Type.LUSH;
import static net.minecraftforge.common.BiomeDictionary.Type.MAGICAL;
import static net.minecraftforge.common.BiomeDictionary.Type.MOUNTAIN;
import static net.minecraftforge.common.BiomeDictionary.Type.OCEAN;
import static net.minecraftforge.common.BiomeDictionary.Type.RIVER;
import static net.minecraftforge.common.BiomeDictionary.Type.SANDY;
import static net.minecraftforge.common.BiomeDictionary.Type.SAVANNA;
import static net.minecraftforge.common.BiomeDictionary.Type.SNOWY;
import static net.minecraftforge.common.BiomeDictionary.Type.SPOOKY;
import static net.minecraftforge.common.BiomeDictionary.Type.SWAMP;

import java.io.File;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.entity.MobLocomotion;
import industries.angelic.behavioral.host.Replacements;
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
import industries.angelic.mobrewindvanilla.common.entity.EntityWanderingTrader;

public class CommonProxy {

    private Config config;
    private File mooblooms;

    public void preInit(FMLPreInitializationEvent e) {
        config = new Config(e.getSuggestedConfigurationFile());
        config.load();
        config.setCategoryRequiresMcRestart(Config.Categories.SPAWNING, true);
        config.setCategoryRequiresMcRestart(Config.Categories.HABITAT, true);
        config.setCategoryRequiresMcRestart(Config.Categories.FROGS, true);
        industries.angelic.mobrewindvanilla.common.entity.FrogDiet.configure(config);
        mooblooms = new File(e.getModConfigurationDirectory(), MODID + "/mooblooms.json");
        MobLocomotion.protectPackage("industries.angelic.mobrewindvanilla.common.entity");
        Content.register(config);
        industries.angelic.mobrewindvanilla.common.entity.LlamaPack.register();
    }

    public void init() {
        Efr.init();
        Mooblooms.load(mooblooms);
        industries.angelic.behavioral.entity.body.WingFlight.<EntityLiving>register((e, pose, out) -> {
            double reach = e instanceof EntityParrot ? .56 : .41;
            out.add(-reach, .19, -.21, reach, e.height, .21);
        }, EntityParrot.class, EntityAllay.class, EntityVex.class);
        mob(
            1,
            "glow_squid",
            EntityGlowSquid.class,
            EntityGlowSquid::new,
            EntityGlowSquid.BEHAVIOR,
            0x0f454c,
            0x67ffef,
            EnumCreatureType.waterCreature,
            6);
        mob(
            2,
            "frog",
            EntityFrog.class,
            EntityFrog::new,
            EntityFrog.BEHAVIOR,
            0xc87636,
            0xf8d299,
            EnumCreatureType.creature,
            10,
            SWAMP);
        mob(3, "tadpole", EntityTadpole.class, EntityTadpole::new, EntityTadpole.BEHAVIOR, 0x482a22, 0xa38e76, null, 0);
        mob(
            4,
            "moobloom",
            EntityMoobloom.class,
            EntityMoobloom::new,
            EntityMoobloom.BEHAVIOR,
            0xe9b941,
            0xfff8d5,
            EnumCreatureType.creature,
            3);
        mob(
            5,
            "crab",
            EntityCrab.class,
            EntityCrab::new,
            EntityCrab.BEHAVIOR,
            0xd65b3b,
            0x403d8a,
            EnumCreatureType.creature,
            7,
            SWAMP,
            BEACH);
        mob(
            6,
            "goat",
            EntityGoat.class,
            EntityGoat::new,
            EntityGoat.BEHAVIOR,
            0xf3ebcf,
            0x5e4338,
            EnumCreatureType.creature,
            8,
            MOUNTAIN,
            HILLS);
        mob(
            7,
            "llama",
            EntityLlama.class,
            EntityLlama::new,
            EntityLlama.BEHAVIOR,
            0x9c6239,
            0xefd6a4,
            EnumCreatureType.creature,
            6,
            MOUNTAIN,
            SAVANNA);
        mob(
            8,
            "trader_llama",
            EntityTraderLlama.class,
            EntityTraderLlama::new,
            EntityTraderLlama.BEHAVIOR,
            0x3050aa,
            0xe3ab48,
            null,
            0);
        mob(
            9,
            "parrot",
            EntityParrot.class,
            EntityParrot::new,
            EntityParrot.BEHAVIOR,
            0xd8442d,
            0x57add8,
            EnumCreatureType.creature,
            9,
            JUNGLE);
        mob(
            10,
            "axolotl",
            EntityAxolotl.class,
            EntityAxolotl::new,
            EntityAxolotl.BEHAVIOR,
            0xf6adb6,
            0xd93f78,
            EnumCreatureType.waterCreature,
            5,
            LUSH,
            SWAMP,
            RIVER);
        mob(
            11,
            "allay",
            EntityAllay.class,
            EntityAllay::new,
            EntityAllay.BEHAVIOR,
            0x8bbea2,
            0xfef088,
            EnumCreatureType.creature,
            1,
            FOREST,
            MAGICAL);
        mob(
            12,
            "copper_golem",
            EntityCopperGolem.class,
            EntityCopperGolem::new,
            EntityCopperGolem.BEHAVIOR,
            0xc06836,
            0x46b69e,
            null,
            0);
        mob(
            13,
            "drowned",
            EntityDrowned.class,
            EntityDrowned::new,
            EntityDrowned.BEHAVIOR,
            0x32685c,
            0x79af96,
            EnumCreatureType.waterCreature,
            4,
            OCEAN,
            RIVER);
        mob(
            14,
            "frostbite",
            EntityFrostbite.class,
            EntityFrostbite::new,
            EntityFrostbite.BEHAVIOR,
            0x84b6d9,
            0xe9feff,
            EnumCreatureType.monster,
            20,
            SNOWY,
            COLD);
        mob(
            15,
            "parched",
            EntityParched.class,
            EntityParched::new,
            EntityParched.BEHAVIOR,
            0xb09259,
            0x654634,
            EnumCreatureType.monster,
            21,
            SANDY);
        mob(
            16,
            "vex",
            EntityVex.class,
            EntityVex::new,
            EntityVex.BEHAVIOR,
            0x653874,
            0xdbb1e5,
            EnumCreatureType.monster,
            2,
            SPOOKY,
            MAGICAL);
        mob(
            17,
            "wandering_trader",
            EntityWanderingTrader.class,
            EntityWanderingTrader::new,
            EntityWanderingTrader.BEHAVIOR,
            0x456296,
            0xe4b36e,
            null,
            0);
        if (config.getBoolean(
            "wanderingTrader",
            Config.Categories.SPAWNING,
            true,
            "Allow wandering trader visits in the Overworld.")) {
            cpw.mods.fml.common.FMLCommonHandler.instance()
                .bus()
                .register(new industries.angelic.mobrewindvanilla.common.entity.TraderVisits.Spawner());
        }
        if (config.hasChanged()) config.save();
    }

    private <E extends EntityLiving> void mob(int id, String key, Class<? extends E> type,
        Function<World, ? extends E> factory, Behavior<E> brain, int a, int b, EnumCreatureType group, int weight,
        BiomeDictionary.Type... biomes) {
        EntityRegistry.registerModEntity(type, key, id, MobRewindVanilla.instance, 80, 1, true);
        Replacements.own(MODID + "." + key, type, brain);
        ItemMobSpawnEgg egg = new ItemMobSpawnEgg(MODID, key, a, b, factory, () -> true);
        egg.setUnlocalizedName(MODID + ".spawn_egg_" + key);
        GameRegistry.registerItem(egg, "spawn_egg_" + key);
        egg.registerDispenserBehavior();
        if (type == EntityCopperGolem.class) {
            for (String metal : new String[] { "ingotCopper", "ingotIron" }) {
                GameRegistry.addRecipe(
                    new net.minecraftforge.oredict.ShapedOreRecipe(
                        new net.minecraft.item.ItemStack(egg),
                        " P ",
                        "CRC",
                        " C ",
                        'P',
                        net.minecraft.init.Blocks.pumpkin,
                        'C',
                        metal,
                        'R',
                        net.minecraft.init.Items.redstone));
            }
        }
        if (group == null) return;
        SpawnRules.load(type, group);
        int rate = config.getInt(
            key,
            Config.Categories.SPAWNING,
            weight,
            0,
            1000,
            "Natural spawn weight. Zero disables natural spawning.");
        if (type == EntityFrostbite.class) config.wildFrostbite = rate > 0;
        if (type == EntityVex.class && !config.getBoolean(
            "wildVexes",
            Config.Categories.SPAWNING,
            false,
            "Allow wild vexes when the vex spawn weight is positive, including worlds with an old spawn config."))
            return;
        if (rate == 0) return;
        Set<BiomeGenBase> eligible = new LinkedHashSet<>();
        if (biomes.length == 0) Collections.addAll(eligible, BiomeGenBase.getBiomeGenArray());
        for (BiomeDictionary.Type t : biomes) Collections.addAll(eligible, BiomeDictionary.getBiomesForType(t));
        // Origen's Lush Caves lack the Forge LUSH type.
        if (type == EntityAxolotl.class) {
            for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
                if (biome != null && "Lush Caves".equalsIgnoreCase(biome.biomeName)) eligible.add(biome);
            }
        }
        eligible.remove(null);
        eligible.remove(BiomeGenBase.hell);
        eligible.remove(BiomeGenBase.sky);
        if (type == EntityMoobloom.class) eligible.removeIf(biome -> !Mooblooms.habitat(biome));
        SpawnRules.addSpawn(
            type,
            rate,
            type == EntityMoobloom.class ? 2 : 1,
            type == EntityMoobloom.class ? 4 : group == EnumCreatureType.monster ? 2 : 3,
            group,
            eligible.toArray(new BiomeGenBase[0]));
    }
}
