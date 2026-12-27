package industries.angelic.mobrewindvanilla.client;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import industries.angelic.mobrewindvanilla.common.entity.EntityAllay;
import industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem;
import industries.angelic.mobrewindvanilla.common.entity.EntityGoat;
import industries.angelic.mobrewindvanilla.common.entity.EntityLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityMoobloom;
import industries.angelic.mobrewindvanilla.common.entity.EntityParrot;

final class FieldModels {

    static final class Herd extends Rig {

        ModelRenderer flowers, packs, leftHorn, rightHorn;

        Herd(boolean llama, boolean goat, boolean trader) {
            int height = llama ? 18 : goat ? 13 : 15;
            int length = llama ? 16 : goat ? 14 : 18;
            int width = goat ? 10 : 12;
            box(root, 0, -width * .5f, -height - 6, -length * .5f, width, 10, length);
            box(root, 2, -width * .5f + 1, -height + 3, -length * .5f + 1, width - 2, 2, length - 2);
            feet(width * .5f - 2, height - 3, -length * .5f + 2, length * .5f - 2, goat ? 3 : 4);
            tail = joint(root, 0, -height - 3, length * .5f);
            box(tail, 1, -1, 0, 0, 2, goat ? 3 : 6, 2);
            if (llama) {
                box(root, 0, -3, -29, -9, 6, 12, 6);
                head = joint(root, 0, -28, -6);
                box(head, 0, -3, -4, -4, 6, 6, 6);
                box(head, 2, -2, -1, -7, 4, 3, 4);
                box(head, 5, -1, -1, -7.25f, 2, 1, 1);
                eyes(head, 2, -2.9f, -4.12f);
                for (int s : new int[] { 1, -1 }) box(head, 1, s * 2 - 1, -7, 0, 2, 4, 1);
                packs = joint(root, 0, -19, 2);
                for (int s : new int[] { 1, -1 }) {
                    box(packs, 1, s * 8 - 2, -3, -4, 4, 7, 8);
                    box(packs, 4, s * 8 - 2, -1, -4.25f, 4, 1, 8);
                }
                if (trader) {
                    box(root, 3, -6.2f, -24.4f, -4, 13, 8, 10);
                    box(root, 4, -6.2f, -16.4f, -4, 13, 1, 10);
                    box(root, 3, -3.5f, -26, -9.5f, 7, 2, 7);
                    box(root, 4, -1, -26, -10, 2, 3, 1);
                }
            } else {
                head = joint(root, 0, -height - 2, -length * .5f);
                box(head, 0, -4, -5, -6, 8, 8, 7);
                box(head, goat ? 1 : 2, -3, 0, -7, 6, 3, 3);
                eyes(head, 2.8f, -3, -6.1f);
                for (int s : new int[] { 1, -1 }) {
                    box(head, 5, s * 1.6f - .5f, .7f, -7.15f, 1, 1, 1);
                    box(head, 1, s * 4.5f - 1, -3, -2, 2, 2, 2);
                    ModelRenderer horn = joint(head, s * 2.85f, -5, -1);
                    if (s > 0) leftHorn = horn;
                    else rightHorn = horn;
                    horn.rotateAngleX = goat ? -.5f : 0;
                    box(horn, goat ? 4 : 2, -1, goat ? -6 : -2, -1, 2, goat ? 6 : 2, 2);
                    if (goat) box(horn, 3, -.5f, -8, 0, 1, 3, 2);
                }
                if (goat) box(head, 2, -1.5f, 3, -6, 3, 4, 2);
                else {
                    flowers = joint(root, 0, -21, 0);
                    for (int i = 0; i < 3; i++) {
                        ModelRenderer stem = joint(flowers, i == 1 ? 3 : -2.5f, 0, i * 5 - 5);
                        box(stem, 4, -.5f, -5, 0, 1, 5, 1);
                        box(stem, 4, 0, -2, 0, 2, 1, 1);
                        box(stem, 7, -2.5f, -5.5f, 0, 5, 3, 1);
                        box(stem, 7, -1.5f, -6.5f, -.1f, 3, 5, 1);
                        box(stem, 3, -1, -5, -.3f, 2, 2, 1);
                    }
                    for (int s : new int[] { -1, 1 }) {
                        box(root, 2, s * 6 - .5f, -19, -5, 1, 4, 6);
                        box(root, 2, s * 6 - .5f, -14, 3, 1, 3, 4);
                    }
                }
            }
        }

        void animate(Entity e, float gait, float amount, float t) {
            if (flowers != null) {
                flowers.showModel = ((EntityMoobloom) e).blooming() && !isChild;
                flowers.rotateAngleZ = .06f * MathHelper.sin(t * .13f);
            }
            if (e instanceof EntityGoat goat) {
                float ram = goat.rammingPitch();
                if (ram > 0) head.rotateAngleX = ram;
                leftHorn.showModel = goat.horn(true);
                rightHorn.showModel = goat.horn(false);
            }
            if (packs != null) packs.showModel = ((EntityLlama) e).packed();
        }
    }

    static final class Wings extends Rig {

        final ModelRenderer[] wings = new ModelRenderer[2];
        final boolean bird;
        ModelRenderer pouch;

        Wings(boolean bird, boolean hostile) {
            this.bird = bird;
            if (!bird && !hostile) pouch = box(root, 4, -2, -5, -5, 4, 3, 3);
            head = joint(root, 0, -8, -1);
            if (bird) {
                box(root, 0, -2.5f, -8, -2, 5, 6, 5);
                box(head, 0, -2.5f, -4, -3, 5, 5, 5);
                box(head, 1, -.5f, -6, -1, 1, 2, 3);
                box(head, 2, -1, -1, -5, 2, 2, 2);
                box(head, 4, -1, 1, -4, 2, 1, 1);
                eyes(head, 1.55f, -2, -3.2f);
                feet(1.3f, 3, 0, 0, 1);
                legs[2].showModel = legs[3].showModel = false;
                tail = joint(root, 0, -4, 2);
                box(tail, 3, -1.5f, 0, 0, 3, 1, 7);
            } else {
                box(root, 0, -3, -9, -3, 6, 6, 6);
                box(root, 1, -2, -4, -2, 4, 2, 4);
                box(root, 2, -1, -6, -3.5f, 2, 2, 1);
                head.showModel = false;
                for (int s : new int[] { 1, -1 }) {
                    box(root, hostile ? 4 : 7, s * 1.6f - 1, -8, -3.3f, 2, 1, 1);
                    box(root, 1, s * 1.5f - .5f, -11, -1, 1, 2, 1);
                    box(root, hostile ? 3 : 4, s * 1.5f - 1, -12, -1.5f, 2, 2, 2);
                    box(root, hostile ? 2 : 3, s * 2 - .5f, -3, 0, 1, 3, 1);
                }
            }
            for (int i = 0; i < 2; i++) {
                int s = i == 0 ? 1 : -1;
                ModelRenderer wing = wings[i] = joint(root, s * 2.5f, -7.5f, 0);
                box(wing, bird ? 1 : 3, s > 0 ? 0 : -6, 0, -1, 6, 1, 4);
                box(wing, bird ? 3 : 2, s > 0 ? 1 : -8, .1f, 2, 7, 1, 2);
                box(wing, bird ? 2 : 0, s > 0 ? 2 : -6, .2f, 4, 4, 1, 1);
            }
        }

        void animate(Entity e, float gait, float amount, float t) {
            if (pouch != null) pouch.showModel = ((EntityAllay) e).carrying();
            float beat;
            if (bird) {
                EntityParrot parrot = (EntityParrot) e;
                float flap = parrot.isSitting() || e.isRiding() ? 0 : parrot.flapAngle(t);
                beat = 1.35f - flap;
                root.rotationPointY = 24 + .3f * flap;
                if (parrot.airborne()) legs[0].rotateAngleX = legs[1].rotateAngleX = .6981317f;
                tail.rotateAngleX = parrot.airborne() ? -.11f : -.46f;
            } else {
                beat = MathHelper.sin(t * .85f) * .73f;
                root.rotationPointY = 23 + .54f * MathHelper.sin(t * .23f);
            }
            wings[0].rotateAngleZ = beat;
            wings[1].rotateAngleZ = -beat;
        }
    }

    static final class Walker extends Rig {

        final ModelRenderer left, right;
        final boolean copper;
        ModelRenderer parcel;

        Walker(boolean copper, boolean frost, boolean archer) {
            this.copper = copper;
            if (copper) {
                parcel = joint(root, 0, -11, -6);
                box(parcel, 4, -4, -3, -4, 8, 6, 6);
                box(parcel, 1, -1, -3.1f, -4.1f, 2, 6, 6);
            }
            int hip = copper ? 6 : 12, shoulder = copper ? 13 : 23;
            int arm = copper ? 7 : 12;
            box(root, 0, -4, -shoulder, -2, 8, shoulder - hip, 5);
            box(root, copper ? 4 : 3, -4.5f, -hip - 2, -2.6f, 9, 2, 6);
            head = joint(root, 0, -shoulder, 0);
            box(head, 0, -4, -7, -4, 8, 7, 8);
            box(head, copper ? 1 : 3, -4.5f, -7.5f, -4.5f, 9, 2, 9);
            box(head, copper ? 3 : 1, -3.5f, -5, -4.15f, 7, 3, 1);
            for (int s : new int[] { 1, -1 }) {
                box(head, copper ? 5 : 2, s * 2 - 1, -4.5f, -4.4f, 2, 1, 1);
                box(head, copper ? 2 : 4, s * 4.2f - 1, -5, -2, 2, 3, 3);
                if (frost) box(head, 2, s * 3 - 1, -10, -1, 2, 4, 2);
            }
            if (copper) {
                box(head, 4, -.5f, -10, 0, 1, 3, 1);
                box(head, 2, -1, -11, -.5f, 2, 2, 2);
                box(root, 2, -2, -12, -2.4f, 4, 3, 1);
            } else {
                box(root, 3, -5, -24, -3, 10, 3, 7);
                box(root, 4, -3, -21, -2.2f, 2, 6, 1);
            }
            for (int i = 0; i < 2; i++) {
                legs[i] = joint(root, i == 0 ? 2 : -2, -hip, 0);
                box(legs[i], 1, -1.8f, 0, -1.5f, 3, hip, 4);
                box(legs[i], copper ? 0 : 3, -2, hip - 3, -2, 4, 3, 5);
            }
            left = joint(root, 6, -shoulder, 0);
            right = joint(root, -6, -shoulder, 0);
            for (ModelRenderer limb : new ModelRenderer[] { left, right }) {
                box(limb, 0, -1.5f, 0, -1.5f, 3, arm, 3);
                box(limb, copper ? 1 : 3, -2, 0, -2, 4, 3, 4);
                box(limb, copper ? 4 : 2, -2, arm - 3, -2, 4, 3, 4);
            }
            if (archer) {
                box(right, 5, -.5f, arm - 1, -6, 1, 1, 12);
                for (int s : new int[] { -1, 1 }) box(right, 5, -.5f, arm - 3, 6 * s, 1, 3, 1);
                box(right, 2, -.5f, arm - 4, -6, 1, 1, 13);
            } else if (!frost && !copper) {
                box(right, 1, -.5f, -2, 0, 1, 19, 1);
                box(right, 4, -1.5f, 15, -.5f, 3, 3, 2);
            }
        }

        void animate(Entity e, float gait, float amount, float t) {
            if (copper) {
                parcel.showModel = ((EntityCopperGolem) e).carrying();
                if (parcel.showModel) {
                    left.rotateAngleX = right.rotateAngleX = -1.21f;
                    return;
                }
                left.rotateAngleX = legs[1].rotateAngleX;
                right.rotateAngleX = legs[0].rotateAngleX;
            } else {
                left.rotateAngleX = -1.26f + amount * .21f;
                right.rotateAngleX = -1.45f + head.rotateAngleX;
            }
        }
    }
}
