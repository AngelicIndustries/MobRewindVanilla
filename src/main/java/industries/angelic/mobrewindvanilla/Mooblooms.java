package industries.angelic.mobrewindvanilla;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

/** Server-side flower definitions. Save the stable id, sync the resolved item and coat. */
public final class Mooblooms {

    private static final Map<String, Variant> variants = new LinkedHashMap<>();
    private static final Map<String, List<Variant>> habitats = new LinkedHashMap<>();
    private static final List<Variant> all = new ArrayList<>();

    private static final class Pack {

        Definition[] variants;
        Map<String, String[]> habitats;
    }

    private static final class Definition {

        String id, flower, color;
        int meta;
    }

    public static final class Variant {

        public final String id;
        public final Block block;
        public final int meta, color;

        private Variant(String id, Block block, int meta, int color) {
            this.id = id;
            this.block = block;
            this.meta = meta;
            this.color = color;
        }

        public ItemStack flowers(int count) {
            return new ItemStack(block, count, meta);
        }

        public void plant(World world, int x, int y, int z, Random random) {
            if (y <= 0 || y >= world.getHeight()
                || world.getBlock(x, y - 1, z) != Blocks.grass
                || !world.isAirBlock(x, y, z)) return;
            Block plant = block;
            if (all.size() == 1) {
                int roll = random.nextInt(5);
                if (roll == 4) plant = Blocks.double_plant;
                else if (roll >= 2) plant = Blocks.yellow_flower;
            }
            if (plant == Blocks.double_plant && (y + 1 >= world.getHeight() || !world.isAirBlock(x, y + 1, z))) return;
            if (!plant.canPlaceBlockAt(world, x, y, z) || !plant.canBlockStay(world, x, y, z)) return;
            if (plant == Blocks.double_plant) Blocks.double_plant.func_149889_c(world, x, y, z, meta, 2);
            else world.setBlock(x, y, z, plant, meta, 3);
        }
    }

    static void load(File file) {
        variants.clear();
        habitats.clear();
        all.clear();
        variants.put("buttercup", new Variant("buttercup", Content.buttercup, 0, -1));
        Pack pack = null;
        if (file.isFile()) {
            try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                pack = new Gson().fromJson(reader, Pack.class);
            } catch (IOException | JsonParseException ex) {
                MobRewindVanilla.LOG.warn("Could not read " + file + ", using Buttercup", ex);
            }
        }
        if (pack != null && pack.variants != null) {
            for (Definition d : pack.variants) {
                if (!register(d)) MobRewindVanilla.LOG.warn(
                    "Skipping missing, invalid or duplicate Moobloom flower {}",
                    d == null ? null : d.flower + "@" + d.meta);
            }
        }
        all.addAll(variants.values());
        if (pack != null && pack.habitats != null) {
            for (Map.Entry<String, String[]> entry : pack.habitats.entrySet()) {
                if (entry.getValue() == null) continue;
                List<Variant> pool = new ArrayList<>();
                for (String id : entry.getValue()) {
                    Variant variant = variants.get(id);
                    if (variant != null) pool.add(variant);
                    else MobRewindVanilla.LOG.warn("Unknown Moobloom {} in {}", id, entry.getKey());
                }
                habitats.put(normalize(entry.getKey()), pool.isEmpty() ? all : pool);
            }
        }
        MobRewindVanilla.LOG.info("Loaded {} Moobloom variants and {} biome rules", all.size(), habitats.size());
    }

    private static boolean register(Definition d) {
        if (d == null || d.id == null
            || !d.id.matches("[a-z0-9_]+")
            || variants.containsKey(d.id)
            || d.flower == null
            || !Block.blockRegistry.containsKey(d.flower)
            || d.meta < 0
            || d.meta > 15
            || d.color == null
            || !d.color.matches("#[0-9a-fA-F]{6}")) return false;
        Block block = Block.getBlockFromName(d.flower);
        if (!(block instanceof BlockBush) || block.hasTileEntity(d.meta)
            || block == Blocks.double_plant && d.meta != 0 && d.meta != 1 && d.meta != 4 && d.meta != 5
            || block == Blocks.red_flower && d.meta > 8
            || block == Blocks.yellow_flower && d.meta != 0) return false;
        Item item = Item.getItemFromBlock(block);
        if (item == null || Block.getBlockFromItem(item) != block || matching(new ItemStack(item, 1, d.meta)) != null)
            return false;
        variants.put(d.id, new Variant(d.id, block, d.meta, Integer.parseInt(d.color.substring(1), 16)));
        return true;
    }

    public static Variant matching(ItemStack stack) {
        if (!(stack.getItem() instanceof net.minecraft.item.ItemBlock)) return null;
        Block block = Block.getBlockFromItem(stack.getItem());
        if (block == Blocks.air || block == null) return null;
        for (Variant v : variants.values()) if (block == v.block && stack.getItemDamage() == v.meta) return v;
        return null;
    }

    public static Variant get(String id) {
        return variants.getOrDefault(id, variants.get("buttercup"));
    }

    private static String normalize(String name) {
        return name.substring(name.lastIndexOf('/') + 1)
            .trim()
            .toLowerCase(Locale.ROOT)
            .replace('_', ' ');
    }

    static boolean habitat(BiomeGenBase biome) {
        if (biome.biomeName == null) return false;
        String name = normalize(biome.biomeName);
        if (!habitats.isEmpty()) return habitats.containsKey(name);
        return name.contains("flower forest") || name.contains("meadow");
    }

    public static Variant choose(BiomeGenBase biome, Random random) {
        List<Variant> pool = biome == null || biome.biomeName == null ? all
            : habitats.getOrDefault(normalize(biome.biomeName), all);
        return pool.get(random.nextInt(pool.size()));
    }

    private Mooblooms() {}
}
