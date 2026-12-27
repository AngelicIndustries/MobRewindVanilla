package industries.angelic.mobrewindvanilla.client;

import net.minecraft.entity.EntityLiving;

import com.gtnewhorizons.angelica.api.BlockLightProvider;
import com.gtnewhorizons.angelica.dynamiclights.config.EntityLightConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class MobLight {

    private static final boolean AVAILABLE = MobLight.class
        .getResource("/com/gtnewhorizons/angelica/dynamiclights/config/EntityLightConfig.class") != null;

    private MobLight() {}

    public static int level(EntityLiving mob, int glow) {
        if (!AVAILABLE || !mob.isEntityAlive() || !EntityLightConfig.isEntityTypeEnabled(mob.getClass())) return 0;
        return mob.isBurning() ? 15 : glow;
    }

    public static int cyan(int light) {
        if (light == 15) return BlockLightProvider.packRGB(15, 15, 15);
        return BlockLightProvider.packRGB(light / 5, light, light);
    }
}
