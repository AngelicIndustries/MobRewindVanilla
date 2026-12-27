package industries.angelic.mobrewindvanilla;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindvanilla.common.block.GlowSign;

/** Only enable integrations for content actually registered by Et Futurum Requiem. */
public final class Efr {

    public static Potion levitation;
    public static Item beetroot, honeycomb, amethyst, copper;
    public static Block copperBlock, copperOre;
    private static Class<?> bee;
    private static Method nectar, stung, angry, fill;

    private static Constructor<? extends EntityArrow> arrow;
    private static Method tip;
    private static Item tippedArrow;

    public static boolean tipped(net.minecraft.entity.Entity entity) {
        return arrow != null && arrow.getDeclaringClass()
            .isInstance(entity);
    }

    public static EntityArrow weaknessArrow(World world) {
        if (arrow == null) return null;
        try {
            EntityArrow shot = arrow.newInstance(world);
            ItemStack stack = new ItemStack(tippedArrow);
            NBTTagCompound tag = new NBTTagCompound();
            tag.setTag(
                "Potion",
                new PotionEffect(Potion.weakness.id, 600, 0).writeCustomPotionEffectToNBT(new NBTTagCompound()));
            stack.setTagCompound(tag);
            tip.invoke(shot, stack);
            return shot;
        } catch (ReflectiveOperationException incompatible) {
            MobRewindVanilla.LOG.warn("EFR tipped arrow unavailable, using regular arrows", incompatible);
            arrow = null;
            return null;
        }
    }

    private Efr() {}

    public static void init() {
        if (!Loader.isModLoaded("etfuturum")) return;
        for (Potion potion : Potion.potionTypes) {
            if (potion != null && potion.getClass()
                .getName()
                .equals("ganymedes01.etfuturum.potion.PotionLevitation")) {
                levitation = potion;
                break;
            }
        }
        tippedArrow = GameRegistry.findItem("etfuturum", "tipped_arrow");
        if (tippedArrow != null) try {
            Class<? extends EntityArrow> type = Class.forName("ganymedes01.etfuturum.entities.EntityTippedArrow")
                .asSubclass(EntityArrow.class);
            tip = type.getMethod("setArrow", ItemStack.class);
            arrow = type.getConstructor(World.class);
            MobRewindVanilla.LOG.info("Parched use EFR arrows of Weakness");
        } catch (ReflectiveOperationException | ClassCastException incompatible) {
            MobRewindVanilla.LOG.warn("EFR tipped arrows unavailable", incompatible);
        }
        beetroot = GameRegistry.findItem("etfuturum", "beetroot_seeds");
        honeycomb = GameRegistry.findItem("etfuturum", "honeycomb");
        amethyst = GameRegistry.findItem("etfuturum", "amethyst_shard");
        copper = GameRegistry.findItem("etfuturum", "copper_ingot");
        copperBlock = GameRegistry.findBlock("etfuturum", "copper_block");
        copperOre = GameRegistry.findBlock("etfuturum", "copper_ore");
        try {
            Class<?> type = Class.forName("ganymedes01.etfuturum.entities.EntityBee");
            nectar = type.getMethod("hasNectar");
            stung = type.getMethod("hasStung");
            angry = type.getMethod("isAngry");
            fill = type.getDeclaredMethod("setHasNectar", boolean.class);
            fill.setAccessible(true);
            bee = type;
        } catch (ReflectiveOperationException incompatible) {
            MobRewindVanilla.LOG.warn("EFR bee interactions unavailable", incompatible);
        }
        java.util.List<Block> signs = new java.util.ArrayList<>();
        for (Object entry : Block.blockRegistry) {
            if (entry != null && entry.getClass()
                .getName()
                .equals("ganymedes01.etfuturum.blocks.BlockWoodSign")) signs.add((Block) entry);
        }
        for (Block block : signs) {
            try {
                boolean standing = block.getClass()
                    .getField("standing")
                    .getBoolean(block);
                String texture = (String) block.getClass()
                    .getField("signTexture")
                    .get(block);
                String key = Block.blockRegistry.getNameForObject(block)
                    .replace(':', '_');
                GameRegistry.registerBlock(new GlowSign(standing, block, texture + ".png"), null, "glow_" + key);
            } catch (ReflectiveOperationException incompatible) {
                MobRewindVanilla.LOG.warn("EFR wood signs unavailable", incompatible);
                break;
            }
        }
        MobRewindVanilla.LOG.info(
            "EFR integration: {} wood sign blocks, bees {}, copper {}, honeycomb {}, amethyst {}, beetroot seeds {}",
            signs.size(),
            bee != null,
            copper != null,
            honeycomb != null,
            amethyst != null,
            beetroot != null);
    }

    /** Place a pumpkin on an uncut EFR copper block. The chest at its feet supplies sorting input. */
    public static boolean buildGolem(net.minecraftforge.event.entity.player.PlayerInteractEvent e) {
        if (copperBlock == null || e.face != 1 || e.world.getBlock(e.x, e.y, e.z) != copperBlock) return false;
        net.minecraft.entity.player.EntityPlayer player = e.entityPlayer;
        net.minecraft.item.ItemStack stack = player.getHeldItem();
        if (stack == null || stack.getItem() != Item.getItemFromBlock(net.minecraft.init.Blocks.pumpkin)) return false;
        int meta = e.world.getBlockMetadata(e.x, e.y, e.z);
        if ((meta & 4) != 0 || !e.world.isAirBlock(e.x, e.y + 1, e.z)
            || !e.world.isAirBlock(e.x, e.y + 2, e.z)
            || !e.world.canMineBlock(player, e.x, e.y, e.z)
            || !e.world.canMineBlock(player, e.x, e.y + 1, e.z)
            || !player.canPlayerEdit(e.x, e.y, e.z, e.face, stack)
            || !player.canPlayerEdit(e.x, e.y + 1, e.z, e.face, stack)) return false;
        if (e.world.isRemote) return true;
        e.setCanceled(true);
        if (net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
            new net.minecraftforge.event.world.BlockEvent.BreakEvent(
                e.x,
                e.y,
                e.z,
                e.world,
                copperBlock,
                meta,
                player)))
            return true;
        industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem golem = new industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem(
            e.world);
        golem.setLocationAndAngles(e.x + .5, e.y + 1, e.z + .5, player.rotationYaw, 0);
        golem.finish(meta);
        if (!e.world.checkNoEntityCollision(golem.boundingBox) || e.world.getBlock(e.x, e.y, e.z) != copperBlock
            || !industries.angelic.mobrewindvanilla.common.entity.SortingChests.create(golem, e.x, e.y, e.z))
            return true;
        if (e.world.spawnEntityInWorld(golem)) {
            Content.consume(player);
            golem.playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("copper_golem.spawn"), 1, 1);
        } else e.world.setBlock(e.x, e.y, e.z, copperBlock, meta, 3);
        return true;
    }

    public static boolean bees() {
        return bee != null;
    }

    public static boolean visiting(EntityLiving e) {
        if (bee == null || !bee.isInstance(e) || !e.isEntityAlive()) return false;
        try {
            return !(Boolean) nectar.invoke(e) && !(Boolean) stung.invoke(e) && !(Boolean) angry.invoke(e);
        } catch (ReflectiveOperationException ex) {
            disable(ex);
            return false;
        }
    }

    public static void pollinate(EntityLiving e) {
        if (!visiting(e)) return;
        try {
            fill.invoke(e, true);
        } catch (ReflectiveOperationException ex) {
            disable(ex);
        }
    }

    private static void disable(Exception ex) {
        bee = null;
        MobRewindVanilla.LOG.warn("Disabling incompatible EFR bee hook", ex);
    }
}
