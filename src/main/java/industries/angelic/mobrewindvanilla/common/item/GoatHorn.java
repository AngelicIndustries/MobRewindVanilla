package industries.angelic.mobrewindvanilla.common.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import industries.angelic.mobrewindvanilla.common.Calls;

public final class GoatHorn extends Item {

    public GoatHorn() {
        setMaxStackSize(1);
        setHasSubtypes(true);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World w, EntityPlayer p) {
        if (w.isRemote) return stack;
        if (!stack.hasTagCompound()) stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
        long now = w.getTotalWorldTime(), next = stack.getTagCompound()
            .getLong("NextUse");
        if (next > now && next - now <= 140) return stack;
        stack.getTagCompound()
            .setLong("NextUse", now + 140);
        w.playSoundAtEntity(p, Calls.item("goat_horn.sound." + (stack.getItemDamage() & 7)), 16f, 1f);
        return stack;
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    @Override
    public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister r) {
        itemIcon = industries.angelic.mobrewindvanilla.client.ModernAssets.sprite(r, "goat_horn", false);
    }
}
