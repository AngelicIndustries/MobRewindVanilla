package industries.angelic.mobrewindvanilla.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import industries.angelic.mobrewindvanilla.common.entity.EntityFrog;

/** The mouth hinges up while the tongue stretches from a fixed point on the lower jaw. */
final class FrogTongue extends ModelRenderer {

    private final ModelRenderer hinge;
    private float extension;

    FrogTongue(ModelBase model, ModelRenderer hinge) {
        super(model);
        this.hinge = hinge;
        hinge.addChild(this);
    }

    void pose(EntityFrog frog, ModelRenderer head, float age) {
        float phase = frog.tongueTime(age) * 6 / EntityFrog.TONGUE_TICKS;
        hinge.showModel = phase > 0 && phase < 6;
        if (!hinge.showModel) return;

        float closing = Math.min(1, 6 - phase);
        float open = Math.min(phase, closing);
        head.rotateAngleX = -1.0472f * open;
        head.rotateAngleY = 0;
        extension = MathHelper.clamp_float(Math.min(phase - 1, (5 - phase) / 3), 0, 1);
        hinge.rotateAngleX = -.31416f * MathHelper.clamp_float((phase - 1) / 4, 0, closing);
    }

    @Override
    public void render(float scale) {
        GL11.glPushMatrix();
        GL11.glScalef(1 - .5f * extension, 1, 1 + 4 * extension);
        super.render(scale);
        GL11.glPopMatrix();
    }
}
