package industries.angelic.mobrewindvanilla;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindvanilla.common.block.Froglight;
import industries.angelic.mobrewindvanilla.common.block.Frogspawn;
import industries.angelic.mobrewindvanilla.common.block.GlowSign;
import industries.angelic.mobrewindvanilla.common.entity.EntityAxolotl;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrog;
import industries.angelic.mobrewindvanilla.common.entity.EntityGlowFrame;
import industries.angelic.mobrewindvanilla.common.entity.EntityParched;
import industries.angelic.mobrewindvanilla.common.entity.EntityTadpole;
import industries.angelic.mobrewindvanilla.common.entity.EntityVolley;
import industries.angelic.mobrewindvanilla.common.entity.FrogDiet;
import industries.angelic.mobrewindvanilla.common.item.CreatureBucket;

public final class Content {

    public static final String PREFIX = MobRewindVanilla.MODID + ":";
    public static final Map<Integer, Integer> climates = new HashMap<>();
    public static int seaLevel, squidCeiling;
    public static Item ink, frame;
    public static CreatureBucket tadpole, axolotl;
    public static Item horn, iceBall;
    public static Block spawn, standing, wall, buttercup, crabEggs;
    public static industries.angelic.mobrewindvanilla.common.block.CopperButton copperButton;
    private static final Block[] lights = new Block[3];

    public static void register(Configuration c) {
        industries.angelic.mobrewindvanilla.common.block.CopperStatue.register();
        seaLevel = c.getInt(
            "overworldSeaLevel",
            Config.Categories.HABITAT,
            0,
            0,
            Integer.MAX_VALUE,
            "First block above ocean water. Zero uses the world's horizon.");
        squidCeiling = c.getInt(
            "glowSquidMaxY",
            Config.Categories.HABITAT,
            30,
            0,
            Integer.MAX_VALUE,
            "Highest dark water spawn block at sea level 63. Moves with sea level (30 means 33 blocks below).");
        String[] types = { "temperate", "warm", "cold" };
        for (int i = 0; i < types.length; i++) for (int id : c
            .get(Config.Categories.HABITAT, types[i] + "FrogBiomes", new int[0], "Biome ID overrides at maturity.")
            .getIntList()) climates.put(id, i);
        ink = item("glow_ink_sac", new Item() {

            @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
            @Override
            public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister r) {
                itemIcon = industries.angelic.mobrewindvanilla.client.ModernAssets.sprite(r, "glow_ink_sac", false);
            }
        });
        frame = item("glow_item_frame", new EntityGlowFrame.Placer());
        tadpole = item("tadpole_bucket", new CreatureBucket(EntityTadpole::new));
        axolotl = item("axolotl_bucket", new CreatureBucket(EntityAxolotl::new));
        horn = item("goat_horn", new industries.angelic.mobrewindvanilla.common.item.GoatHorn());
        iceBall = item("ice_ball", new Item() {

            @Override
            public ItemStack onItemRightClick(ItemStack stack, net.minecraft.world.World w, EntityPlayer player) {
                if (!w.isRemote && w.spawnEntityInWorld(new EntityVolley(player, EntityVolley.ICE))) {
                    if (!player.capabilities.isCreativeMode) stack.stackSize--;
                    w.playSoundAtEntity(
                        player,
                        industries.angelic.mobrewindvanilla.common.Calls.mob("ice_ball.throw"),
                        .5f,
                        1.1f);
                }
                return stack;
            }
        }.setMaxStackSize(16));
        EntityRegistry.registerModEntity(EntityVolley.class, "volley", 61, MobRewindVanilla.instance, 64, 1, true);
        buttercup = GameRegistry.registerBlock(new net.minecraft.block.BlockBush() {

            @Override
            @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
            public void registerBlockIcons(net.minecraft.client.renderer.texture.IIconRegister icons) {
                blockIcon = industries.angelic.mobrewindvanilla.client.ModernAssets.sprite(icons, "buttercup", true);
            }
        }.setBlockName("mobrewindvanilla.buttercup")
            .setStepSound(Block.soundTypeGrass), "buttercup");
        crabEggs = GameRegistry
            .registerBlock(new industries.angelic.mobrewindvanilla.common.block.CrabEggs(), null, "crab_eggs");
        copperButton = new industries.angelic.mobrewindvanilla.common.block.CopperButton();
        GameRegistry.registerBlock(copperButton, "copper_button");
        GameRegistry
            .addRecipe(new net.minecraftforge.oredict.ShapelessOreRecipe(new ItemStack(copperButton), "ingotCopper"));
        spawn = GameRegistry.registerBlock(new Frogspawn(), null, "frogspawn");
        standing = GameRegistry.registerBlock(new GlowSign(true), null, "glow_sign");
        wall = GameRegistry.registerBlock(new GlowSign(false), null, "glow_wall_sign");
        GameRegistry.registerTileEntity(GlowSign.Text.class, PREFIX + "glow_sign");
        String[] names = { "ochre_froglight", "pearlescent_froglight", "verdant_froglight" };
        for (int i = 0; i < 3; i++) lights[i] = GameRegistry.registerBlock(new Froglight(names[i]), names[i]);
        Block biomic = GameRegistry.findBlock("biomic", "ochre_froglight");
        if (biomic != null) {
            lights[0].setCreativeTab(null);
            lights[0] = biomic;
        }
        EntityRegistry
            .registerModEntity(EntityGlowFrame.class, "glow_frame", 60, MobRewindVanilla.instance, 64, 10, false);
        GameRegistry.addShapelessRecipe(new ItemStack(frame), Items.item_frame, ink);
        MinecraftForge.EVENT_BUS.register(new Content());
        MinecraftForge.EVENT_BUS.register(new industries.angelic.mobrewindvanilla.common.entity.Submersion());
    }

    private static <T extends Item> T item(String id, T item) {
        item.setTextureName(PREFIX + id)
            .setUnlocalizedName("mobrewindvanilla." + id)
            .setCreativeTab(CreativeTabs.tabMisc);
        GameRegistry.registerItem(item, id);
        return item;
    }

    public static void consume(EntityPlayer p) {
        if (!p.capabilities.isCreativeMode) p.inventory.decrStackSize(p.inventory.currentItem, 1);
    }

    @SubscribeEvent
    public void parched(net.minecraftforge.event.entity.living.LivingHurtEvent e) {
        if (!e.entityLiving.worldObj.isRemote && e.source.getEntity() instanceof EntityParched
            && !Efr.tipped(e.source.getSourceOfDamage())
            && e.source.getSourceOfDamage() instanceof net.minecraft.entity.projectile.EntityArrow)
            e.entityLiving.addPotionEffect(
                new net.minecraft.potion.PotionEffect(net.minecraft.potion.Potion.weakness.id, 600, 0));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void note(net.minecraftforge.event.world.NoteBlockEvent.Play event) {
        if (!event.world.isRemote) industries.angelic.mobrewindvanilla.common.entity.EntityAllay
            .hear(event.world, event.x, event.y, event.z, false);
    }

    @SubscribeEvent
    public void loot(LivingDropsEvent e) {
        if (!(e.source.getEntity() instanceof EntityFrog frog) || !frog.eating(e.entityLiving)
            || !(e.entityLiving instanceof EntitySlime slime)
            || !FrogDiet.vanilla(slime)
            || slime.getSlimeSize() != 1) return;
        e.drops.clear();
        if (!slime.worldObj.getGameRules()
            .getGameRuleBooleanValue("doMobLoot")) return;
        ItemStack stack = slime instanceof EntityMagmaCube ? new ItemStack(lights[frog.variant()])
            : new ItemStack(Items.slime_ball);
        e.drops.add(new EntityItem(slime.worldObj, slime.posX, slime.posY, slime.posZ, stack));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void use(PlayerInteractEvent e) {
        if (e.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || e.useItem == Event.Result.DENY
            || e.useBlock == Event.Result.DENY) return;
        if (!e.world.isRemote && e.world.getBlock(e.x, e.y, e.z) == net.minecraft.init.Blocks.jukebox) {
            industries.angelic.mobrewindvanilla.common.entity.EntityAllay.hear(e.world, e.x, e.y, e.z, true);
            industries.angelic.mobrewindvanilla.common.entity.EntityParrot.hear(e.world, e.x, e.y, e.z);
        }
        if (!Efr.buildGolem(e)) GlowSign.apply(e);
    }
}
