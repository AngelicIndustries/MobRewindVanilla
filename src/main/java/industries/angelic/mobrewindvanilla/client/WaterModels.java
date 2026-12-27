package industries.angelic.mobrewindvanilla.client;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import industries.angelic.mobrewindvanilla.common.entity.EntityAxolotl;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrog;

final class WaterModels {

    static final class Squid extends Rig {

        Squid() {
            box(root, 0, -6, -22, -6, 12, 14, 12);
            box(root, 1, -4, -24, -4, 8, 2, 8);
            box(root, 2, -6, -10, -6, 12, 2, 12);
            for (int side : new int[] { -1, 1 }) {
                box(root, 4, side * 6 - 1, -21, -3, 2, 6, 6);
                box(root, 3, side * 6 - 1, -16, -2, 2, 2, 4);
                box(root, 3, side * 3 - 1, -20, -6.15f, 2, 2, 1);
                box(root, 7, side * 3 - 1.5f, -15, -6.3f, 3, 3, 1);
                box(root, 6, side * 3 - 1, -14, -6.6f, 2, 2, 1);
            }
            for (int i = 0; i < 8; i++) {
                float r = (float) (i * Math.PI / 4);
                legs[i] = joint(root, 4 * MathHelper.sin(r), -8, 4 * MathHelper.cos(r));
                legs[i].rotateAngleY = r;
                box(legs[i], 0, -1, 0, -1, 2, 11, 2);
                box(legs[i], 2, -1, 11, -1, 2, 3, 2);
                box(legs[i], 3, -1, 14, -1, 2, 2, 2);
            }
        }

        void animate(Entity e, float gait, float amount, float t) {
            for (ModelRenderer l : legs) l.rotateAngleX = .1f + t;
        }
    }

    static final class Frog extends Rig {

        final ModelRenderer throat;
        final FrogTongue tongue;

        Frog() {
            box(root, 0, -4, -6, -2, 8, 4, 7);
            box(root, 2, -3, -3, -3, 6, 2, 7);
            head = joint(root, 0, -5, -2);
            box(head, 0, -4, -2, -3, 8, 3, 5);
            box(head, 4, -4, .6f, -3.2f, 8, 1, 3);
            throat = box(head, 2, -3, 1.5f, -3, 6, 2, 3);
            tongue = new FrogTongue(this, joint(root, 0, -3.3f, 1));
            tongue.setTextureOffset(64, 64)
                .addBox(-1, 0, -6, 2, 1, 6);
            for (int side : new int[] { -1, 1 }) {
                box(head, 0, side * 2.4f - 1.5f, -3.8f, -2, 3, 2, 3);
                box(head, 3, side * 2.4f - 1, -3.5f, -2.3f, 2, 2, 1);
                box(head, 6, side * 2.4f - 1, -3, -2.45f, 2, 1, 1);
            }
            for (int i = 0; i < 4; i++) {
                int side = i % 2 == 0 ? 1 : -1;
                legs[i] = joint(root, side * (i < 2 ? 3 : 4), -3, i < 2 ? -2 : 3);
                if (i >= 2) box(legs[i], 0, -1.5f, -1, -1, 3, 3, 4);
                box(legs[i], 4, -.5f, 0, -.5f, 1, 3, 1);
                box(legs[i], 0, -1.5f, 2, -2, 3, 1, 3);
            }
        }

        void animate(Entity e, float gait, float amount, float t) {
            tongue.pose((EntityFrog) e, head, t);
            throat.rotationPointY = .28f * MathHelper.sin(t * .18f);
            root.rotateAngleX = e.onGround || e.isInWater() ? 0 : -.23f;
            if (!e.onGround) legs[2].rotateAngleX = legs[3].rotateAngleX = 1.13f;
        }
    }

    static final class Larva extends Rig {

        Larva(boolean adult) {
            if (adult) {
                head = joint(root, 0, -4, -3);
                box(head, 0, -4, -2, -4, 8, 4, 5);
                eyes(head, 2.6f, -1, -4.25f);
                for (int s : new int[] { -1, 1 }) for (int j = 0; j < 3; j++) {
                    ModelRenderer plume = joint(head, s * 3.5f, -1, -2 + j);
                    box(plume, 2, -.5f, -3, -.5f, 1, 4, 1);
                    plume.rotateAngleZ = s * (.55f + .53f * j);
                }
                box(root, 0, -2.5f, -5, -2, 5, 3, 8);
                box(root, 3, -.5f, -6, -1, 1, 1, 8);
                feet(2.5f, 3, -1, 4, 1);
                tail = joint(root, 0, -4, 5);
                box(tail, 0, -1, 0, 0, 2, 2, 7);
                box(tail, 2, -.5f, -1, 1, 1, 4, 8);
            } else {
                box(root, 0, -2, -4, -3, 4, 3, 5);
                eyes(root, 1.35f, -3.5f, -3.18f);
                tail = joint(root, 0, -2, 2);
                box(tail, 1, -.5f, -2, 0, 1, 3, 5);
                box(tail, 2, -.5f, -1, 5, 1, 2, 2);
            }
        }

        void animate(Entity e, float gait, float amount, float t) {
            tail.rotateAngleY = .6f * MathHelper.sin(t * .5f);
            root.rotateAngleZ = e instanceof EntityAxolotl ax && ax.playingDead() ? 1.48f : 0;
        }
    }

    static final class Crab extends Rig {

        final ModelRenderer claw;

        Crab() {
            box(root, 0, -5, -6, -3, 10, 4, 6);
            box(root, 2, -4, -3, -3.1f, 8, 2, 5);
            for (int i = 0; i < 6; i++) {
                int s = i % 2 == 0 ? 1 : -1;
                legs[i] = joint(root, s * 4, -2, i / 2 * 2 - 2);
                box(legs[i], 1, s > 0 ? 0 : -4, -1, -.5f, 4, 1, 1);
                box(legs[i], 4, s > 0 ? 3 : -4, 0, -.5f, 1, 3, 1);
            }
            for (int side : new int[] { -1, 1 }) box(root, 3, side * 3 - 1, -7.5f, -2, 2, 2, 2);
            eyes(root, 3, -7.5f, -2.5f);
            claw = joint(root, -4, -4, -2);
            box(claw, 4, -4, -3, -3, 5, 5, 3);
            box(claw, 3, -4, -5, -3, 2, 2, 3);
            box(claw, 3, -1, -5, -3, 2, 2, 3);
            box(root, 3, 4, -6, -6, 3, 3, 3);
        }

        void animate(Entity e, float gait, float amount, float t) {
            int pose = ((industries.angelic.mobrewindvanilla.common.entity.EntityCrab) e).pose();
            claw.rotateAngleZ = pose == 1 ? 1.05f + .52f * MathHelper.sin(t * .55f)
                : pose == 3 ? -.45f + .23f * MathHelper.sin(t * .85f) : .32f + .09f * MathHelper.sin(t * .15f);
            root.rotateAngleZ = pose == 2 ? .26f * MathHelper.sin(t * .48f) : 0;
            // The toes extend one pixel below the shell's origin. Clear the outer foot when dancing.
            root.rotationPointY = pose == 2
                ? Math.min(22 + MathHelper.sin(t * .96f), 23 - 8 * Math.abs(MathHelper.sin(root.rotateAngleZ)))
                : 23;
            // Alternate tripods. The supporting feet sweep level while the other three lift.
            float swing = amount * .2f * MathHelper.cos(gait);
            float lift = amount * .42f * MathHelper.sin(gait);
            for (int i = 0; i < 6; i++) {
                int side = i % 2 == 0 ? 1 : -1;
                int row = i / 2 == 1 ? -1 : 1;
                legs[i].rotateAngleX = 0;
                // Fan the front and rear legs out so they clear the middle foot at full stride.
                legs[i].rotateAngleY = side * (1 - i / 2) * .3f + row * swing;
                legs[i].rotateAngleZ = -side * Math.max(0, side * row * lift);
            }
        }
    }
}
