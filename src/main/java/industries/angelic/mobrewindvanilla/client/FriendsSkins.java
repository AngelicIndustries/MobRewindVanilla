package industries.angelic.mobrewindvanilla.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import industries.angelic.mobrewindvanilla.Content;

/** Resources mounted by Dep Ensurer. Never load classes from a modern Forge mod. */
final class FriendsSkins {

    private static final ResourceLocation COW = entity("moobloom/moobloom_buttercup");
    private static final String[] STAGES = { "", "exposed_", "weathered_", "oxidized_" };

    private static ResourceLocation entity(String path) {
        return new ResourceLocation("friendsandfoes", "textures/entity/" + path + ".png");
    }

    private static BufferedImage read(IResourceManager manager, ResourceLocation location) throws IOException {
        try (InputStream stream = manager.getResource(location)
            .getInputStream()) {
            BufferedImage result = ImageIO.read(stream);
            if (result == null) throw new IOException(location.toString());
            return result;
        }
    }

    static ResourceLocation moobloom(int color, ResourceLocation fallback) {
        ResourceLocation base = ModernAssets.has(COW) ? COW : fallback;
        if (color < 0) return base;
        ResourceLocation mapped = new ResourceLocation(
            Content.PREFIX + "friends/moobloom_" + Integer.toHexString(color));
        net.minecraft.client.renderer.texture.TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();
        if (textures.getTexture(mapped) == null && !textures.loadTexture(mapped, new AbstractTexture() {

            @Override
            public void loadTexture(IResourceManager manager) throws IOException {
                BufferedImage source = read(manager, ModernAssets.has(COW) ? COW : fallback);
                BufferedImage coat = new BufferedImage(
                    source.getWidth(),
                    source.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < source.getHeight(); y++) for (int x = 0; x < source.getWidth(); x++) {
                    int pixel = source.getRGB(x, y);
                    int r = pixel >> 16 & 255, g = pixel >> 8 & 255, b = pixel & 255;
                    // Only tint gold. Preserve the cream patches, eyes, muzzle and hooves.
                    if (r >= 110 && g <= r && g * 100 >= r * 60 && b * 100 <= r * 51 && g - b > 44) {
                        pixel = (pixel & 0xff000000) | ((color >> 16) * r / 255 << 16)
                            | ((color >> 8 & 255) * r / 255 << 8)
                            | ((color & 255) * r / 255);
                    }
                    coat.setRGB(x, y, pixel);
                }
                TextureUtil.uploadTextureImage(getGlTextureId(), coat);
            }
        })) return base;
        return mapped;
    }

    static ResourceLocation adapted(String key, int variant, ResourceLocation base) {
        ResourceLocation sheet;
        if (key.equals("crab")) sheet = entity("crab/crab");
        else if (key.equals("copper_golem")) sheet = entity("copper_golem/" + STAGES[variant] + "copper_golem");
        else return base;
        if (!ModernAssets.has(sheet)) return base;
        ResourceLocation mapped = new ResourceLocation(Content.PREFIX + "friends/" + key + variant);
        net.minecraft.client.renderer.texture.TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();
        if (textures.getTexture(mapped) == null && !textures.loadTexture(mapped, new MaterialMap(sheet, base)))
            return base;
        return mapped;
    }

    // These two rigs use material patches, not the cuboid UVs of the modern renderer.
    // Preserve eyes and outlines. Map shell and metal shading to the pack's opaque colors.
    private static final class MaterialMap extends AbstractTexture {

        final ResourceLocation source, base;

        MaterialMap(ResourceLocation source, ResourceLocation base) {
            this.source = source;
            this.base = base;
        }

        private int light(int rgb) {
            return (54 * (rgb >> 16 & 255) + 183 * (rgb >> 8 & 255) + 19 * (rgb & 255)) >> 8;
        }

        @Override
        public void loadTexture(IResourceManager manager) throws IOException {
            BufferedImage image = read(manager, base);
            if (ModernAssets.has(source)) {
                BufferedImage colors = read(manager, source);
                long[] palette = new long[colors.getWidth() * colors.getHeight()];
                int count = 0;
                for (int y = 0; y < colors.getHeight(); y++) for (int x = 0; x < colors.getWidth(); x++) {
                    int color = colors.getRGB(x, y);
                    if ((color >>> 24) == 255) palette[count++] = ((long) light(color) << 32) | (color & 0xffffffffL);
                }
                Arrays.sort(palette, 0, count);
                if (count > 0)
                    for (int y = 0; y < image.getHeight() * 3 / 4; y++) for (int x = 0; x < image.getWidth(); x++) {
                        int rgb = image.getRGB(x, y);
                        int index = Math.min(count - 1, light(rgb) * count / 256);
                        image.setRGB(x, y, (int) palette[index]);
                    }
            }
            TextureUtil.uploadTextureImage(getGlTextureId(), image);
        }
    }

    private FriendsSkins() {}
}
