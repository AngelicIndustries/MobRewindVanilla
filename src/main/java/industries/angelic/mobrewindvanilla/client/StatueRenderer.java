package industries.angelic.mobrewindvanilla.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ClientRegistry;
import industries.angelic.mobrewindvanilla.common.block.CopperStatue;

final class StatueRenderer extends TileEntitySpecialRenderer implements IItemRenderer {

    private final ModernModel model = new ModernModel("copper_golem");
    private final ResourceLocation[] skins = new ResourceLocation[4];

    static void register() {
        StatueRenderer renderer = new StatueRenderer();
        ClientRegistry.bindTileEntitySpecialRenderer(CopperStatue.Statue.class, renderer);
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(CopperStatue.BLOCK), renderer);
    }

    private StatueRenderer() {
        String[] suffix = { "", "_exposed", "_weathered", "_oxidized" };
        for (int i = 0; i < 4; i++) skins[i] = ModernAssets.entity("copper_golem/copper_golem" + suffix[i]);
    }

    private void render(double x, double y, double z, int metal, int pose, float yaw) {
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(180 - yaw, 0, 1, 0);
        GL11.glScalef(-1, -1, 1);
        ResourceLocation skin = skins[metal & 3];
        if (!ModernAssets.has(skin)) skin = new ResourceLocation(
            "mobrewindvanilla",
            "textures/entity/copper_golem" + ((metal & 3) == 0 ? "" : "_" + (metal & 3)) + ".png");
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(skin);
        model.statue(pose);
        GL11.glPopMatrix();
    }

    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial) {
        CopperStatue.Statue statue = (CopperStatue.Statue) tile;
        render(x + .5, y, z + .5, tile.getBlockMetadata(), statue.pose, 90 * statue.facing);
    }

    public boolean handleRenderType(ItemStack s, ItemRenderType type) {
        return type != ItemRenderType.FIRST_PERSON_MAP;
    }

    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return true;
    }

    public void renderItem(ItemRenderType type, ItemStack s, Object... data) {
        int pose = s.hasTagCompound() ? s.getTagCompound()
            .getInteger("Pose") & 3 : 0;
        GL11.glPushMatrix();
        if (type == ItemRenderType.ENTITY || type == ItemRenderType.INVENTORY) GL11.glTranslatef(-.5f, -.5f, -.5f);
        GL11.glScalef(.75f, .65f, .75f);
        render(.67, 0, .67, s.getItemDamage(), pose, 0);
        GL11.glPopMatrix();
    }
}
