package industries.angelic.mobrewindvanilla.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.google.gson.Gson;

import industries.angelic.mobrewindvanilla.common.entity.EntityAllay;
import industries.angelic.mobrewindvanilla.common.entity.EntityAxolotl;
import industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem;
import industries.angelic.mobrewindvanilla.common.entity.EntityDrowned;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrog;
import industries.angelic.mobrewindvanilla.common.entity.EntityGoat;
import industries.angelic.mobrewindvanilla.common.entity.EntityLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityParched;
import industries.angelic.mobrewindvanilla.common.entity.EntityParrot;
import industries.angelic.mobrewindvanilla.common.entity.EntityTadpole;
import industries.angelic.mobrewindvanilla.common.entity.EntityVex;

/** Pivots use ground level as zero. Each layout uses the UV sheet selected by the renderer. */
final class ModernModel extends ModelBase {

    private static final class Layout {

        int[] size;
        Map<String, Part> parts;
    }

    private static final class Part {

        float[] pivot;
        float[][] boxes;
    }

    private final Map<String, ModelRenderer> joints = new LinkedHashMap<>();
    private final ModelRenderer root;
    private FrogTongue frogTongue;
    private final ModelRenderer head, body, left, right, legL, legR, wingL, wingR, tail;
    private final ModelRenderer[] pads = new ModelRenderer[4];
    private final ModelRenderer[] feet = new ModelRenderer[4];

    private static Layout read(String name) {
        String file = "/assets/mobrewindvanilla/layouts/" + name + ".json";
        try (InputStream stream = ModernModel.class.getResourceAsStream(file)) {
            if (stream == null) throw new IOException(file);
            return new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), Layout.class);
        } catch (IOException e) {
            throw new IllegalStateException("Missing model layout " + name, e);
        }
    }

    ModernModel(String name) {
        Layout layout = read(name);
        textureWidth = layout.size[0];
        textureHeight = layout.size[1];
        root = new ModelRenderer(this);
        for (Map.Entry<String, Part> entry : layout.parts.entrySet()) {
            Part part = entry.getValue();
            ModelRenderer joint = new ModelRenderer(this);
            joint.setRotationPoint(part.pivot[0], part.pivot[1], part.pivot[2]);
            ModelRenderer geometry = joint;
            if (entry.getKey()
                .equals("tongue")) {
                frogTongue = new FrogTongue(this, joint);
                geometry = frogTongue;
            }
            for (float[] box : part.boxes) {
                if (name.equals("frog") && box[6] == 0 && box[3] > 2) {
                    // The layout stores each webbed pad with its limb. Give it an ankle pivot.
                    int slot = (entry.getKey()
                        .endsWith("_leg") ? 2 : 0)
                        + (entry.getKey()
                            .startsWith("left") ? 0 : 1);
                    ModelRenderer pad = new ModelRenderer(this);
                    pads[slot] = pad;
                    pad.setRotationPoint(0, box[3], 0);
                    pad.setTextureOffset((int) box[0], (int) box[1])
                        .addBox(box[2], 0, box[4], (int) box[5], 0, (int) box[7], box[8]);
                    joint.addChild(pad);
                    continue;
                }
                geometry.mirror = box.length > 9;
                geometry.setTextureOffset((int) box[0], (int) box[1])
                    .addBox(box[2], box[3], box[4], (int) box[5], (int) box[6], (int) box[7], box[8]);
            }
            joints.put(entry.getKey(), joint);
        }
        head = joints.get("head");
        body = joints.get("body");
        tail = joints.get("tail");
        left = joints.get("left_arm");
        right = joints.get("right_arm");
        legL = joints.get("left_leg");
        legR = joints.get("right_leg");
        wingL = joints.get("left_wing");
        wingR = joints.get("right_wing");
        for (int i = 0; i < 4; i++) feet[i] = joints.get("leg" + (i + 1));
        for (Map.Entry<String, ModelRenderer> entry : joints.entrySet()) {
            String key = entry.getKey();
            ModelRenderer child = entry.getValue();
            if (key.equals("eyes") || key.endsWith("_gills")
                || key.endsWith("_horn")
                || key.equals("nose")
                || key.equals("headwear")) {
                child.rotationPointX -= head.rotationPointX;
                child.rotationPointY -= head.rotationPointY;
                child.rotationPointZ -= head.rotationPointZ;
                head.addChild(child);
            } else root.addChild(child);
        }
        if (name.startsWith("llama")) {
            body.rotateAngleX = 1.5707963f;
            for (String side : new String[] { "chest_left", "chest_right" })
                if (joints.containsKey(side)) joints.get(side).rotateAngleY = 1.5707963f;
        }
        if (name.equals("goat")) joints.get("nose").rotateAngleX = .95993f;
    }

    private void frogStep(ModelRenderer limb, int index, float phase, float stride, float stroke, boolean swim,
        boolean leap) {
        float lift = Math.max(0, MathHelper.sin(phase)) * stride;
        boolean rear = index >= 2;
        float side = (index & 1) == 0 ? 1 : -1;
        float swing = MathHelper.cos(phase) * stride;
        limb.rotationPointY = -3 - lift * (rear ? .85f : .65f);
        limb.rotateAngleX = leap ? (rear ? 1.45f : -1.05f)
            : swim ? (rear ? .7f + stroke : -.25f - .55f * stroke) : swing * (rear ? .63f : .48f);
        limb.rotateAngleZ = -side * (swim ? .42f * stride : .21f * lift);
        limb.rotateAngleY = side * (swim ? .5f * stroke : .16f * swing);
        ModelRenderer pad = pads[index];
        pad.rotateAngleX = leap ? 0 : swim ? -.5f * limb.rotateAngleX : -limb.rotateAngleX - lift * .26f;
        pad.rotateAngleZ = -limb.rotateAngleZ;
    }

    private void frogPose(EntityFrog frog, float gait, float amount, float t) {
        boolean swim = frog.isInWater(), leap = frog.leaping();
        float drive = leap ? 0 : Math.min(1, amount * 2.5f);
        // Walk and swim cycles last 25 and 20 5/6 ticks, with 1.5x playback on land.
        float phase = gait * (swim ? .3015929f : .37699112f);
        float stroke = MathHelper.sin(phase) * drive * .78f;
        float other = phase + (float) Math.PI;
        frogStep(left, 0, phase, drive, stroke, swim, leap);
        frogStep(right, 1, other, drive, stroke, swim, leap);
        frogStep(legL, 2, other, drive, stroke, swim, leap);
        frogStep(legR, 3, phase, drive, stroke, swim, leap);
        float sway = swim ? 0 : MathHelper.sin(phase) * drive;
        root.rotateAngleY = .1f * sway;
        root.rotateAngleZ = .07f * sway;
        root.rotateAngleX = leap ? (frog.motionY > 0 ? -.42f : .23f) : swim ? .1f * stroke : 0;
        root.rotationPointY = swim ? 24 + .38f * MathHelper.sin(t * .105f) * (1 - drive) : 24 - .3f * Math.abs(sway);
        head.rotateAngleY = -.08f * sway;
        head.rotateAngleX = frog.croaking() ? -.17f * (1 + MathHelper.sin(t * .21f)) : 0;
        frogTongue.pose(frog, head, t);
        ModelRenderer throat = joints.get("croaking_body");
        throat.showModel = frog.croaking();
        throat.rotationPointY = -3 + .4f * MathHelper.sin(t * .42f);
    }

    private void animate(Entity e, float gait, float amount, float t, float yaw, float pitch) {
        float stride = MathHelper.cos(gait * .6662f) * Math.min(1, amount);
        root.setRotationPoint(0, 24, 0);
        root.rotateAngleX = root.rotateAngleY = root.rotateAngleZ = 0;
        if (head != null) {
            head.rotateAngleX = pitch * .0174533f;
            head.rotateAngleY = yaw * .0174533f;
        }
        if (feet[0] != null)
            for (int i = 0; i < 4; i++) feet[i].rotateAngleX = (i == 1 || i == 2 ? -1 : 1) * stride * 1.35f;
        if (legL != null) {
            legL.rotateAngleX = -stride * 1.35f;
            legR.rotateAngleX = stride * 1.35f;
        }
        if (left != null) {
            left.rotateAngleX = stride;
            right.rotateAngleX = -stride;
        }
        if (e instanceof EntityFrog frog) {
            frogPose(frog, gait, amount, t);
        } else if (e instanceof EntityTadpole) {
            tail.rotateAngleY = .47f * MathHelper.sin(t * (e.isInWater() ? .4f : .8f));
            root.rotationPointY = e.isInWater() ? 22 : 24;
        } else if (e instanceof EntityAxolotl ax) {
            float beat = MathHelper.sin(t * .31f);
            tail.rotateAngleY = ax.playingDead() ? .55f : .45f * beat;
            root.rotationPointY = e.isInWater() ? 24 : 26;
            root.rotateAngleZ = ax.playingDead() ? 1.42f : 0;
            if (ax.playingDead()) root.rotationPointX = -5;
            for (int i = 0; i < 4; i++) feet[i].rotateAngleZ = (i % 2 == 0 ? 1 : -1) * (e.isInWater() ? 1.25f : .85f);
            joints.get("top_gills").rotateAngleX = -.25f + .14f * beat;
            joints.get("left_gills").rotateAngleY = .23f + .15f * beat;
            joints.get("right_gills").rotateAngleY = -.23f - .15f * beat;
        } else if (e instanceof EntityGoat goat) {
            float ram = goat.rammingPitch();
            if (ram > 0) head.rotateAngleX = ram;
            joints.get("left_horn").showModel = goat.horn(true);
            joints.get("right_horn").showModel = goat.horn(false);
        } else if (e instanceof EntityLlama llama) {
            if (joints.containsKey("chest_left"))
                joints.get("chest_left").showModel = joints.get("chest_right").showModel = llama.packed() && !isChild;
        } else if (e instanceof EntityParrot parrot) {
            boolean flying = parrot.airborne();
            float flap = parrot.isSitting() || e.isRiding() ? 0 : parrot.flapAngle(t);
            wingL.rotateAngleZ = -.0873f - flap;
            wingR.rotateAngleZ = .0873f + flap;
            wingL.rotateAngleX = wingR.rotateAngleX = -.6981f;
            wingL.rotateAngleY = wingR.rotateAngleY = -(float) Math.PI;
            body.rotateAngleX = .4937f;
            tail.rotateAngleX = 1.015f + .3f * stride;
            root.rotationPointY = parrot.isSitting() ? 25 : 24 + .3f * flap;
            legL.rotateAngleX = -.0299f + (flying ? .6981317f : 1.4f * stride);
            legR.rotateAngleX = -.0299f + (flying ? .6981317f : -1.4f * stride);
            legL.showModel = legR.showModel = !parrot.isSitting();
            if (parrot.dancing()) {
                root.rotationPointX = MathHelper.sin(t * .5f);
                root.rotationPointY += MathHelper.cos(t * .5f);
                head.rotateAngleZ = .38f * MathHelper.sin(t * .5f);
            } else head.rotateAngleZ = 0;
        } else if (e instanceof EntityAllay || e instanceof EntityVex) {
            float beat = .82f + .59f * MathHelper.sin(t * .94f);
            wingL.rotateAngleY = beat;
            wingR.rotateAngleY = -beat;
            root.rotationPointY = 22 + .64f * MathHelper.sin(t * .26f);
            left.rotateAngleX = right.rotateAngleX = e instanceof EntityAllay helper && helper.carrying() ? -1.12f
                : -.28f;
            if (e instanceof EntityVex vex && vex.charging()) right.rotateAngleX = -2.2f;
            left.rotateAngleZ = -.28f;
            right.rotateAngleZ = .28f;
            if (e instanceof EntityAllay helper && helper.dancing())
                root.rotateAngleY = .68f * MathHelper.sin(t * .55f);
        } else if (e instanceof EntityCopperGolem copper) {
            if (copper.spinRemaining() > 0) head.rotateAngleY += 6.283185f * (1 - copper.spinRemaining() / 20f);
            if (copper.carrying()) left.rotateAngleX = right.rotateAngleX = -1.29f;
            else if (copper.pressAngle() != 0) right.rotateAngleX = copper.pressAngle();
            if (copper.patina() == 3) {
                head.rotateAngleY = 0;
                head.rotateAngleX = .34f;
            }
        } else if (e instanceof EntityDrowned
            || e instanceof industries.angelic.mobrewindvanilla.common.entity.EntityFrostbite) {
                left.rotateAngleX = -1.38f + stride * .16f;
                right.rotateAngleX = -1.48f + stride * .23f;
            } else if (e instanceof EntityParched) {
                left.rotateAngleX = right.rotateAngleX = -1.57f + head.rotateAngleX;
                left.rotateAngleY = head.rotateAngleY + .51f;
                right.rotateAngleY = head.rotateAngleY - .12f;
            }
    }

    @Override
    public void render(Entity e, float gait, float amount, float t, float yaw, float pitch, float scale) {
        animate(e, gait, amount, t, yaw, pitch);
        GL11.glPushMatrix();
        if (isChild) {
            GL11.glTranslatef(0, .75f, 0);
            GL11.glScalef(.5f, .5f, .5f);
        }
        root.render(scale);
        GL11.glPopMatrix();
    }

    void statue(int pose) {
        root.setRotationPoint(0, pose == 1 ? 4 : 0, 0);
        head.rotateAngleX = pose == 1 ? .32f : 0;
        left.rotateAngleX = pose == 2 ? -1.1f : pose == 1 ? -.8f : 0;
        right.rotateAngleX = pose == 2 ? 1.1f : left.rotateAngleX;
        left.rotateAngleZ = pose == 3 ? -2.25f : 0;
        right.rotateAngleZ = -left.rotateAngleZ;
        legL.rotateAngleX = pose == 2 ? 1.05f : pose == 1 ? -1.57f : 0;
        legR.rotateAngleX = pose == 2 ? -1.05f : legL.rotateAngleX;
        legL.rotateAngleZ = pose == 3 ? -.65f : 0;
        legR.rotateAngleZ = -legL.rotateAngleZ;
        root.render(.0625f);
    }

    void hand() {
        root.postRender(.0625f);
        right.postRender(.0625f);
    }
}
