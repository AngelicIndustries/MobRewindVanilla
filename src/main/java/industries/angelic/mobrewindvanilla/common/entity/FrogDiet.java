package industries.angelic.mobrewindvanilla.common.entity;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;

import industries.angelic.mobrewindvanilla.Config;
import industries.angelic.mobrewindvanilla.MobRewindVanilla;

/** Exact registry entries only, resolved once after the other mods register their mobs. */
public final class FrogDiet {

    private static final Map<Class<?>, Food> foods = new HashMap<>();
    private static boolean protectCompanions, protectCarriers;
    private static int glowTicks, floatTicks, blinkTicks;
    private static String[] extra;

    private FrogDiet() {}

    public static void configure(Config config) {
        String group = Config.Categories.FROGS;
        protectCompanions = config
            .getBoolean("protectCompanions", group, true, "Spare named, tamed, owned and leashed prey.");
        protectCarriers = config.getBoolean(
            "protectCarriers",
            group,
            true,
            "Spare Allays holding samples or deliveries and Pixies carrying items.");
        glowTicks = config.getInt(
            "mealGlowTicks",
            group,
            200,
            0,
            72000,
            "Glow after eating a firefly, lantern or pixie. Zero disables it.");
        floatTicks = config
            .getInt("pixieLevitationTicks", group, 80, 0, 72000, "Float after eating a pixie. Zero disables it.");
        blinkTicks = config.getInt(
            "endermiteTeleportTicks",
            group,
            200,
            0,
            72000,
            "Random short teleports after eating an Endermite. Zero disables them.");
        extra = config.getStringList(
            "extraPrey",
            group,
            new String[0],
            "Additional living entity IDs, one per line, as used by /summon. Tiny vanilla slimes and magma cubes are always included.");
    }

    public static void init() {
        foods.clear();
        for (String entry : extra) {
            String id = entry.trim();
            if (id.isEmpty()) continue;
            Class<?> type = (Class<?>) EntityList.stringToClassMapping.get(id);
            if (type == null || !EntityLiving.class.isAssignableFrom(type)) {
                MobRewindVanilla.LOG.warn("Unknown frog prey or not a mob: {}", id);
                continue;
            }
            try {
                foods.put(type, new Food(id, type));
            } catch (NoSuchMethodException e) {
                MobRewindVanilla.LOG.warn("Skipping incompatible frog prey " + id, e);
            }
        }
        MobRewindVanilla.LOG.info(
            "Frogs have {} extra prey types, protectCompanions={}, protectCarriers={}",
            foods.size(),
            protectCompanions,
            protectCarriers);
    }

    public static boolean vanilla(EntityLiving prey) {
        return prey.getClass() == EntitySlime.class || prey.getClass() == EntityMagmaCube.class;
    }

    static boolean accepts(EntityLiving prey) {
        Food food = foods.get(prey.getClass());
        if (food == null && !vanilla(prey)) return false;
        if (prey.isChild() || prey instanceof EntityFrog || prey instanceof EntityTadpole) return false;
        if (prey instanceof EntitySlime slime && slime.getSlimeSize() != 1) return false;
        if (protectCompanions) {
            if (prey.hasCustomNameTag() || prey.getLeashed()) return false;
            if (prey instanceof EntityTameable pet && pet.isTamed()) return false;
            if (prey instanceof IEntityOwnable pet) {
                String id = pet.func_152113_b();
                if (id != null && !id.isEmpty() || pet.getOwner() != null) return false;
            }
            if (prey instanceof EntityAllay allay && allay.bound()) return false;
        }
        if (protectCarriers && prey instanceof EntityAllay allay && (allay.sample() != null || allay.carrying()))
            return false;
        return food == null || food.accepts(prey);
    }

    static void eaten(EntityFrog frog, EntityLiving prey) {
        Food food = foods.get(prey.getClass());
        if (food == null) return;
        if (food.pixie && floatTicks > 0) frog.floatAfterMeal(floatTicks);
        if (food.id.equals("etfuturum.endermite") && blinkTicks > 0) frog.blinkAfterMeal(blinkTicks);
        int rgb = food.color(prey);
        if (rgb != 0 && glowTicks > 0) frog.glowAfterMeal(glowTicks, rgb);
    }

    private static final class Food {

        final String id;
        final boolean pixie;
        private Method variant, pixieLight;
        private Method size, potted, summoner, tamed, owner, petName, adult;
        private boolean broken;

        Food(String id, Class<?> type) throws NoSuchMethodException {
            this.id = id;
            pixie = id.equals("BiomesOPlenty.Pixie") || id.equals("mobrewindiceandfire.pixie");
            if (id.equals("mobrewindiceandfire.pixie")) {
                try {
                    variant = type.getMethod("variant");
                    pixieLight = Class.forName("industries.angelic.mobrewindiceandfire.block.PixieHomes")
                        .getMethod("pixieLight", int.class);
                } catch (ReflectiveOperationException e) {
                    MobRewindVanilla.LOG.warn("Pixie palette unavailable, using pink", e);
                }
            }
            if (id.equals("BiomesOPlenty.Glob")) size = type.getMethod("getGlobSize");
            if (id.equals("mobrewind.flutter")) potted = type.getMethod("isPotted");
            if (id.equals("uraltezauber.vex_minion")) summoner = type.getMethod("getSpellOwnerEntity");
            if (id.equals("MoCreatures.SmallFish")) adult = type.getMethod("getIsAdult");
            if (protectCompanions && id.startsWith("MoCreatures.")) {
                petName = type.getMethod("getName");
                tamed = type.getMethod("getIsTamed");
                owner = type.getMethod("getOwnerName");
            }
        }

        // Supernova RGB nibbles. The Lantern and Ice and Fire Pixies use their own light palettes.
        int color(EntityLiving prey) {
            if (pixieLight != null) {
                try {
                    return (int) pixieLight.invoke(null, variant.invoke(prey));
                } catch (ReflectiveOperationException e) {
                    pixieLight = null;
                    MobRewindVanilla.LOG.warn("Cannot read pixie light, using pink", e);
                }
            }
            if (pixie) return 0xA69;
            if (id.equals("mobrewindmm.lantern")) return 0x5C2;
            if (id.equals("TwilightForest.Firefly")) return 0x8A0;
            if (id.equals("MoCreatures.Firefly")) return 0x6A1;
            return 0;
        }

        boolean accepts(EntityLiving prey) {
            if (broken || prey.riddenByEntity != null || protectCarriers && pixie && prey.getHeldItem() != null)
                return false;
            try {
                if (size != null && (int) size.invoke(prey) != 1) return false;
                if (potted != null && (boolean) potted.invoke(prey)) return false;
                if (summoner != null && (protectCompanions || !(summoner.invoke(prey) instanceof IMob))) return false;
                if (adult != null && !(boolean) adult.invoke(prey)) return false;
                if (tamed != null) {
                    String customName = (String) petName.invoke(prey);
                    if (customName != null && !customName.isEmpty()) return false;
                    String name = (String) owner.invoke(prey);
                    if ((boolean) tamed.invoke(prey) || name != null && !name.isEmpty()) return false;
                }
                return true;
            } catch (ReflectiveOperationException | ClassCastException e) {
                broken = true;
                MobRewindVanilla.LOG.warn("Disabling incompatible frog prey " + id, e);
                return false;
            }
        }
    }
}
