package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import industries.angelic.mobrewindvanilla.Content;
import io.netty.buffer.ByteBuf;

public final class EntityGlowFrame extends EntityItemFrame implements IEntityAdditionalSpawnData {

    public EntityGlowFrame(World w) {
        super(w);
    }

    public EntityGlowFrame(World w, int x, int y, int z, int facing) {
        super(w, x, y, z, facing);
    }

    public void writeSpawnData(ByteBuf buf) {
        buf.writeInt(field_146063_b)
            .writeInt(field_146064_c)
            .writeInt(field_146062_d)
            .writeInt(hangingDirection);
    }

    public void readSpawnData(ByteBuf buf) {
        field_146063_b = buf.readInt();
        field_146064_c = buf.readInt();
        field_146062_d = buf.readInt();
        setDirection(buf.readInt());
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public int getBrightnessForRender(float p) {
        return 0xf000f0;
    }

    public void onBroken(Entity who) {
        func_146065_b(who, false);
        if (!(who instanceof EntityPlayer player && player.capabilities.isCreativeMode))
            entityDropItem(new ItemStack(Content.frame), 0);
    }

    public static final class Placer extends Item {

        @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
        @Override
        public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister r) {
            itemIcon = industries.angelic.mobrewindvanilla.client.ModernAssets.sprite(r, "glow_item_frame", false);
        }

        public boolean onItemUse(ItemStack stack, EntityPlayer p, World w, int x, int y, int z, int side, float a,
            float b, float c) {
            if (side < 2 || side > 5 || !w.canMineBlock(p, x, y, z) || !p.canPlayerEdit(x, y, z, side, stack))
                return false;
            EntityGlowFrame frame = new EntityGlowFrame(w, x, y, z, Direction.facingToDirection[side]);
            if (!frame.onValidSurface()) return false;
            if (!w.isRemote && w.spawnEntityInWorld(frame)) Content.consume(p);
            return true;
        }
    }
}
