package industries.angelic.mobrewindvanilla.client;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import industries.angelic.mobrewindvanilla.common.entity.EntityTraderLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityWanderingTrader;

/** Join the llama's neck to the trader's folded arms, independent of where either mob looks. */
final class TraderLead {

    private static final int SEGMENTS = 24;
    private static final double HALF_WIDTH = .025;

    private TraderLead() {}

    private static double facing(EntityLivingBase mob, float partial) {
        float turn = MathHelper.wrapAngleTo180_float(mob.renderYawOffset - mob.prevRenderYawOffset);
        return Math.toRadians(mob.prevRenderYawOffset + partial * turn);
    }

    private static double delta(double from, double to, float partial) {
        return from + (to - from) * partial;
    }

    static void render(EntityTraderLlama llama, EntityWanderingTrader trader, double x, double y, double z,
        float partial) {
        double neck = facing(llama, partial);
        double arms = facing(trader, partial);
        double ox = -Math.sin(neck) * llama.width * .5;
        // The modern llama's eye height is 95% of its height. The lead sits three quarters up to its eyes.
        double oy = llama.height * .95 * .75;
        double oz = Math.cos(neck) * llama.width * .5;
        double dx = delta(trader.lastTickPosX - llama.lastTickPosX, trader.posX - llama.posX, partial)
            - Math.sin(arms) * .2
            - ox;
        double dy = delta(trader.lastTickPosY - llama.lastTickPosY, trader.posY - llama.posY, partial) + trader.height
            - 1
            - oy;
        double dz = delta(trader.lastTickPosZ - llama.lastTickPosZ, trader.posZ - llama.posZ, partial)
            + Math.cos(arms) * .2
            - oz;

        double length = Math.sqrt(dx * dx + dz * dz);
        double wx = length > 1e-6 ? dz * HALF_WIDTH / length : HALF_WIDTH;
        double wz = length > 1e-6 ? -dx * HALF_WIDTH / length : 0;
        Tessellator t = Tessellator.instance;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            // Cross two strips perpendicular to the line so the rope stays visible from above and from the side.
            for (int side = -1; side <= 1; side += 2) {
                t.startDrawing(GL11.GL_TRIANGLE_STRIP);
                for (int i = 0; i <= SEGMENTS; i++) {
                    double u = (double) i / SEGMENTS;
                    double px = x + ox + dx * u;
                    double py = y + oy + dy * (dy > 0 ? u * u : u * (2 - u));
                    double pz = z + oz + dz * u;
                    float shade = (i & 1) == 0 ? 1 : .7f;
                    t.setColorOpaque_F(.5f * shade, .4f * shade, .3f * shade);
                    t.addVertex(px - wx, py + side * HALF_WIDTH, pz - wz);
                    t.addVertex(px + wx, py - side * HALF_WIDTH, pz + wz);
                }
                t.draw();
            }
        } finally {
            GL11.glPopAttrib();
        }
    }
}
