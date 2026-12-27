package industries.angelic.mobrewindvanilla.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import industries.angelic.mobrewindvanilla.common.block.GlowSign;

final class SignRenderer extends TileEntitySpecialRenderer {

    private final java.util.Map<String, ResourceLocation> textures = new java.util.HashMap<>();
    private final ModelSign sign = new ModelSign();

    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial) {
        GlowSign.Text text = (GlowSign.Text) tile;
        int face = text.getBlockMetadata();
        if (!(text.getBlockType() instanceof GlowSign type)) return;
        boolean post = type.post;
        float angle = post ? 22.5f * face : face == 2 ? 180 : face == 4 ? 90 : face == 5 ? -90 : 0;
        GL11.glPushMatrix();
        GL11.glTranslated(x + .5, y + .5, z + .5);
        GL11.glRotatef(-angle, 0, 1, 0);
        if (!post) GL11.glTranslated(0, -.3125, -.4375);
        GL11.glPushMatrix();
        GL11.glScalef(2f / 3, -2f / 3, -2f / 3);
        bindTexture(textures.computeIfAbsent(type.texture, ResourceLocation::new));
        sign.signStick.showModel = post;
        sign.renderSign();
        GL11.glPopMatrix();
        GL11.glTranslated(0, 1.0 / 3, .049);
        GL11.glScalef(1f / 90, -1f / 90, 1f / 90);
        FontRenderer font = func_147498_b();
        float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
        GL11.glDisable(GL11.GL_LIGHTING);
        for (int i = 0; i < 4; i++) {
            String line = text.signText[i];
            int left = -font.getStringWidth(line) / 2;
            font.drawString(line, left + 1, 10 * i - 19, 0x102e30);
            font.drawString(line, left, 10 * i - 20, 0x97ffff);
        }
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glColor4f(1, 1, 1, 1);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
        GL11.glPopMatrix();
    }
}
