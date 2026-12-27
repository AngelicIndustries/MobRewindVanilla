package industries.angelic.mobrewindvanilla.common.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindvanilla.Efr;

/** Draw without replacement within each of the three wandering trader pools. */
final class TraderOffers {

    private final List<MerchantRecipe> pool = new ArrayList<>();
    private final MerchantRecipeList offers = new MerchantRecipeList();

    static MerchantRecipeList roll(Random random) {
        return new TraderOffers().generate(random);
    }

    private MerchantRecipeList generate(Random random) {
        buy(new ItemStack(Items.potionitem, 1, 0), 1);
        buy(new ItemStack(Items.water_bucket), 2);
        buy(new ItemStack(Items.milk_bucket), 2);
        buy(new ItemStack(Items.fermented_spider_eye), 3);
        buy(new ItemStack(Items.baked_potato, 4), 1);
        buy(new ItemStack(Blocks.hay_block), 1);
        draw(random, 2);

        sell(1, new ItemStack(Blocks.packed_ice), 6);
        sell(1, new ItemStack(Items.gunpowder, 4), 2);
        sell(3, new ItemStack(Blocks.dirt, 3, 2), 6);
        sell(5, new ItemStack(Items.potionitem, 1, 8270), 1);
        for (int i = 0; i < 6; i++) sell(1, new ItemStack(i < 4 ? Blocks.log : Blocks.log2, 8, i % 4), 4);
        draw(random, 2);

        for (int i = 0; i < 16; i++) sell(1, new ItemStack(Items.dye, 3, i), 12);
        for (int i = 0; i < 6; i++) sell(5, new ItemStack(Blocks.sapling, 1, i), 8);
        for (int i = 0; i < 9; i++) sell(1, new ItemStack(Blocks.red_flower, 1, i), i == 1 ? 8 : 12);
        sell(1, new ItemStack(Blocks.yellow_flower), 12);
        sell(1, new ItemStack(Blocks.tallgrass, 1, 2), 12);
        sell(1, new ItemStack(Items.reeds), 8);
        sell(1, new ItemStack(Items.pumpkin_seeds), 12);
        sell(1, new ItemStack(Items.melon_seeds), 12);
        sell(1, new ItemStack(Items.wheat_seeds), 12);
        sell(1, new ItemStack(Blocks.pumpkin), 4);
        sell(1, new ItemStack(Blocks.red_mushroom, 3), 4);
        sell(1, new ItemStack(Blocks.brown_mushroom, 3), 4);
        sell(1, new ItemStack(Blocks.vine, 3), 4);
        sell(1, new ItemStack(Blocks.waterlily, 5), 2);
        sell(1, new ItemStack(Blocks.sand, 8), 8);
        sell(1, new ItemStack(Blocks.sand, 4, 1), 6);
        sell(3, new ItemStack(Blocks.cactus), 8);
        sell(4, new ItemStack(Items.slime_ball), 5);
        sell(2, new ItemStack(Blocks.glowstone), 5);
        if (Efr.beetroot != null) sell(1, new ItemStack(Efr.beetroot), 12);
        optional("etfuturum", "cornflower", 1, 12);
        optional("etfuturum", "lily_of_the_valley", 1, 7);
        optional("biomic", "kelp", 3, 12);
        draw(random, 5);
        return offers;
    }

    private void optional(String mod, String name, int cost, int stock) {
        Block block = GameRegistry.findBlock(mod, name);
        if (block != null && Item.getItemFromBlock(block) != null) sell(cost, new ItemStack(block), stock);
    }

    private void buy(ItemStack input, int emeralds) {
        offer(input, new ItemStack(Items.emerald, emeralds), 2);
    }

    private void sell(int emeralds, ItemStack output, int stock) {
        offer(new ItemStack(Items.emerald, emeralds), output, stock);
    }

    private void offer(ItemStack input, ItemStack output, int stock) {
        MerchantRecipe deal = new MerchantRecipe(input, output);
        deal.func_82783_a(stock - 7);
        pool.add(deal);
    }

    @SuppressWarnings("unchecked")
    private void draw(Random random, int count) {
        Collections.shuffle(pool, random);
        offers.addAll(pool.subList(0, count));
        pool.clear();
    }
}
