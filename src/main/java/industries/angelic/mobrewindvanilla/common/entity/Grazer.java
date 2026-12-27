package industries.angelic.mobrewindvanilla.common.entity;

import java.util.function.Predicate;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.BreedGoal;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.FollowParentGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TemptGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindvanilla.Content;

abstract class Grazer extends EntityAnimal {

    Grazer(World w, float width, float height) {
        super(w);
        setSize(width, height);
    }

    public boolean isAIEnabled() {
        return true;
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(health());
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.235);
    }

    protected int health() {
        return 10;
    }

    static <T extends Grazer> ModernGoals.Builder<T> grazing(Predicate<ItemStack> food) {
        NavProfile nav = Mind.LAND;
        return ModernGoals.<T>goalSelector()
            .add(0, "float", p -> new FloatGoal<>(p, nav))
            .add(2, "panic", p -> new PanicGoal<>(p, nav, 1.3))
            .add(3, "breed", p -> new BreedGoal<>(p, nav, 1))
            .add(4, "food", p -> new TemptGoal<>(p, nav, 1.15, food, false))
            .add(5, "parent", p -> new FollowParentGoal<>(p, nav, 1.1))
            .add(7, "graze", p -> new RandomStrollGoal<>(p, nav, .9))
            .add(8, "look", p -> new LookGoals.LookAtPlayer<>(p, nav, EntityPlayer.class, 6))
            .add(9, "idle", p -> new LookGoals.RandomLookAround<>(p, nav));
    }

    static <T extends Grazer> Behavior<T> walking(ModernGoals.Builder<T> goals) {
        return Behavior.builder(Nodes.parallel("graze", goals.build(), ModernGoals.controls()))
            .walk(WalkProfile.NATURAL)
            .build();
    }

    static boolean wheat(ItemStack food) {
        return food != null && food.getItem() == Items.wheat;
    }

    public boolean interact(EntityPlayer p) {
        if (!isChild() && p.getHeldItem() != null
            && p.getHeldItem()
                .getItem() == Items.bucket
            && canMilk()) {
            if (!worldObj.isRemote && !p.capabilities.isCreativeMode) {
                Content.consume(p);
                ItemStack milk = new ItemStack(Items.milk_bucket);
                if (!p.inventory.addItemStackToInventory(milk)) p.dropPlayerItemWithRandomChoice(milk, false);
            }
            return true;
        }
        return super.interact(p);
    }

    boolean canMilk() {
        return false;
    }
}
