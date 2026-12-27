package industries.angelic.mobrewindvanilla.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

/** A rig's origin is the ground between its feet. Each material occupies one 64 by 32 patch. */
abstract class Rig extends ModelBase {

    final ModelRenderer root;
    final ModelRenderer[] legs = new ModelRenderer[8];
    ModelRenderer head, tail;

    Rig() {
        textureWidth = textureHeight = 128;
        root = new ModelRenderer(this);
        root.setRotationPoint(0, 24, 0);
    }

    ModelRenderer joint(ModelRenderer parent, float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(this);
        part.setRotationPoint(x, y, z);
        parent.addChild(part);
        return part;
    }

    ModelRenderer box(ModelRenderer parent, int material, float x, float y, float z, int w, int h, int d) {
        ModelRenderer part = new ModelRenderer(this, (material & 1) * 64, (material >> 1) * 32);
        part.addBox(x, y, z, w, h, d);
        parent.addChild(part);
        return part;
    }

    void eyes(ModelRenderer part, float offset, float y, float z) {
        for (int side : new int[] { -1, 1 }) {
            box(part, 7, offset * side - 1, y, z, 2, 2, 1);
            box(part, 6, offset * side - .5f, y + .45f, z - .22f, 1, 1, 1);
        }
    }

    void feet(float halfWidth, int length, float front, float rear, int size) {
        for (int i = 0; i < 4; i++) {
            legs[i] = joint(root, i % 2 == 0 ? -halfWidth : halfWidth, -length, i < 2 ? front : rear);
            box(legs[i], 0, -size * .5f, 0, -size * .5f, size, length - 1, size);
            box(legs[i], 1, -size * .5f, length - 1, -size * .5f, size, 1, size);
        }
    }

    void animate(Entity e, float gait, float amount, float t) {}

    public final void render(Entity e, float gait, float amount, float t, float yaw, float pitch, float scale) {
        if (head != null) {
            head.rotateAngleY = MathHelper.clamp_float(yaw, -55, 55) * .01745f;
            head.rotateAngleX = pitch * .01745f;
        }
        float stride = MathHelper.cos(gait * .67f) * Math.min(1, amount);
        for (int i = 0; i < legs.length; i++)
            if (legs[i] != null) legs[i].rotateAngleX = (i == 0 || i == 3 ? 1 : -1) * stride;
        if (tail != null) tail.rotateAngleY = .12f * MathHelper.sin(t * .12f);
        animate(e, gait, amount, t);
        GL11.glPushMatrix();
        float size = isChild ? .5f : 1;
        if (e instanceof industries.angelic.mobrewindvanilla.common.entity.EntityCrab crab) size *= crab.shellScale();
        if (size != 1) {
            GL11.glTranslatef(0, 1.5f * (1 - size), 0);
            GL11.glScalef(size, size, size);
        }
        root.render(scale);
        GL11.glPopMatrix();
    }
}
