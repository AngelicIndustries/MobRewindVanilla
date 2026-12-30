package industries.angelic.mobrewindvanilla.client;

import net.coderbot.iris.gbuffer_overrides.matching.SpecialCondition;
import net.coderbot.iris.layer.GbufferPrograms;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.block.Block;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelSquid;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.entity.RenderSquid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.common.block.GlowSign;
import industries.angelic.mobrewindvanilla.common.entity.EntityAllay;
import industries.angelic.mobrewindvanilla.common.entity.EntityAxolotl;
import industries.angelic.mobrewindvanilla.common.entity.EntityCopperGolem;
import industries.angelic.mobrewindvanilla.common.entity.EntityCrab;
import industries.angelic.mobrewindvanilla.common.entity.EntityDrowned;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrog;
import industries.angelic.mobrewindvanilla.common.entity.EntityFrostbite;
import industries.angelic.mobrewindvanilla.common.entity.EntityGlowSquid;
import industries.angelic.mobrewindvanilla.common.entity.EntityGoat;
import industries.angelic.mobrewindvanilla.common.entity.EntityLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityMoobloom;
import industries.angelic.mobrewindvanilla.common.entity.EntityParched;
import industries.angelic.mobrewindvanilla.common.entity.EntityParrot;
import industries.angelic.mobrewindvanilla.common.entity.EntityTadpole;
import industries.angelic.mobrewindvanilla.common.entity.EntityTraderLlama;
import industries.angelic.mobrewindvanilla.common.entity.EntityVex;
import industries.angelic.mobrewindvanilla.common.entity.EntityVolley;
import industries.angelic.mobrewindvanilla.common.entity.EntityWanderingTrader;

public final class Renderers {

    private static final String[] CARPETS = "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black"
        .split(" ");
    private static final ResourceLocation[] DECOR = java.util.Arrays.stream(CARPETS)
        .map(color -> ModernAssets.entity("equipment/llama_body/" + color))
        .toArray(ResourceLocation[]::new);

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(Content.PREFIX + "textures/entity/" + name + ".png");
    }

    public static void register() {
        ModernAssets.listen();
        RenderingRegistry.registerEntityRenderingHandler(EntityGlowSquid.class, new GlowSquidRenderer());
        register(EntityFrog.class, new WaterModels.Frog(), "frog", 3, .31f);
        register(EntityTadpole.class, new WaterModels.Larva(false), "tadpole", 1, .15f);
        register(EntityAxolotl.class, new WaterModels.Larva(true), "axolotl", 5, .32f);
        register(EntityMoobloom.class, new FieldModels.Herd(false, false, false), "moobloom", 1, .7f);
        register(EntityGoat.class, new FieldModels.Herd(false, true, false), "goat", 1, .56f);
        register(EntityLlama.class, new FieldModels.Herd(true, false, false), "llama", 4, .6f);
        net.minecraft.client.model.ModelVillager trader = new net.minecraft.client.model.ModelVillager(0);
        net.minecraft.client.model.ModelRenderer hood = new net.minecraft.client.model.ModelRenderer(trader, 32, 0)
            .setTextureSize(64, 64);
        hood.addBox(-4, -10, -4, 8, 10, 8, .51f);
        trader.villagerHead.addChild(hood);
        RenderingRegistry.registerEntityRenderingHandler(EntityWanderingTrader.class, new RenderLiving(trader, .5f) {

            private final ResourceLocation skin = ModernAssets.entity("wandering_trader/wandering_trader");
            private final ResourceLocation fallback = new ResourceLocation(
                "minecraft",
                "textures/entity/villager/villager.png");

            protected ResourceLocation getEntityTexture(Entity e) {
                return ModernAssets.has(skin) ? skin : fallback;
            }

            protected void preRenderCallback(EntityLivingBase e, float partial) {
                hood.showModel = ModernAssets.has(skin);
                GL11.glScalef(.9375f, .9375f, .9375f);
            }
        });
        register(EntityTraderLlama.class, new FieldModels.Herd(true, false, true), "llama", 4, .6f);
        register(EntityCrab.class, new WaterModels.Crab(), "crab", 1, .43f);
        register(EntityParrot.class, new FieldModels.Wings(true, false), "parrot", 5, .23f);
        register(EntityAllay.class, new FieldModels.Wings(false, false), "allay", 1, .22f);
        register(EntityVex.class, new FieldModels.Wings(false, true), "vex", 1, .24f);
        StatueRenderer.register();
        register(EntityCopperGolem.class, new FieldModels.Walker(true, false, false), "copper_golem", 4, .45f);
        register(EntityFrostbite.class, new FieldModels.Walker(false, true, false), "frostbite", 1, .48f);
        register(EntityParched.class, new FieldModels.Walker(false, false, true), "parched", 1, .48f);
        register(EntityDrowned.class, new FieldModels.Walker(false, false, false), "drowned", 1, .48f);
        RenderingRegistry.registerEntityRenderingHandler(EntityVolley.class, new RenderSnowball(Items.snowball) {

            private final RenderSnowball ice = new RenderSnowball(Content.iceBall);

            @Override
            public void doRender(Entity e, double x, double y, double z, float yaw, float partial) {
                if (((EntityVolley) e).kind() == EntityVolley.ICE) {
                    ice.setRenderManager(renderManager);
                    ice.doRender(e, x, y, z, yaw, partial);
                } else super.doRender(e, x, y, z, yaw, partial);
            }
        });
        ClientRegistry.bindTileEntitySpecialRenderer(GlowSign.Text.class, new SignRenderer());
    }

    private static void register(Class<? extends EntityLiving> type, Rig model, String key, int variants,
        float shadow) {
        ResourceLocation[] skins = new ResourceLocation[variants];
        for (int i = 0; i < skins.length; i++) skins[i] = texture(i == 0 ? key : key + "_" + i);
        String[] paths = sheets(key);
        ResourceLocation[] resources = new ResourceLocation[paths.length];
        for (int i = 0; i < paths.length; i++) resources[i] = ModernAssets.entity(paths[i]);
        if (type == EntityFrostbite.class) resources[0] = texture(key);
        RenderingRegistry.registerEntityRenderingHandler(type, new RenderLiving(model, shadow) {

            final ModelBase modern = paths.length == 0 ? null
                : new ModernModel(key.equals("frostbite") ? "drowned" : key);
            final ResourceLocation overlay = type == EntityDrowned.class
                ? ModernAssets.entity("zombie/drowned_outer_layer")
                : type == EntityTraderLlama.class ? ModernAssets.entity("equipment/llama_body/trader_llama") : null;
            final ModelBase cow = type == EntityMoobloom.class ? new net.minecraft.client.model.ModelCow() : null;
            final ModelBase layer = overlay == null && type != EntityLlama.class ? null
                : new ModernModel(type == EntityDrowned.class ? "drowned_outer" : "llama_decor");
            ResourceLocation selected;

            @Override
            public void doRender(EntityLiving e, double x, double y, double z, float yaw, float partial) {
                if (e instanceof EntityParrot && e.ridingEntity instanceof net.minecraft.entity.player.EntityPlayer p) {
                    float angle = (p.prevRenderYawOffset + (p.renderYawOffset - p.prevRenderYawOffset) * partial)
                        * .0174533f;
                    x += .42 * net.minecraft.util.MathHelper.cos(angle);
                    z += .42 * net.minecraft.util.MathHelper.sin(angle);
                    y += p.boundingBox.minY + 1.4 - e.posY;
                }
                int i = variant(e);
                ResourceLocation candidate = modern == null ? null : resources[i];
                boolean useModern = candidate != null && ModernAssets.has(candidate);
                mainModel = useModern ? modern : model;
                selected = useModern ? candidate : FriendsSkins.adapted(key, i, skins[i % skins.length]);
                if (cow != null) {
                    mainModel = cow;
                    selected = FriendsSkins.moobloom(((EntityMoobloom) e).coatColor(), skins[0]);
                }
                renderPassModel = useModern ? layer : null;
                super.doRender(e, x, y, z, yaw, partial);
            }

            @Override
            protected ResourceLocation getEntityTexture(Entity e) {
                return selected == null ? skins[0] : selected;
            }

            @Override
            protected int shouldRenderPass(EntityLivingBase e, int pass, float partial) {
                if (pass != 0 || renderPassModel == null) return -1;
                ResourceLocation cover = e instanceof EntityLlama l && l.carpet() >= 0 ? DECOR[l.carpet()] : overlay;
                if (cover == null || !ModernAssets.has(cover)) return -1;
                bindTexture(cover);
                GL11.glColor4f(1, 1, 1, 1);
                return 1;
            }

            @Override
            protected void func_110827_b(EntityLiving e, double x, double y, double z, float yaw, float partial) {
                if (e instanceof EntityTraderLlama llama
                    && e.getLeashedToEntity() instanceof EntityWanderingTrader trader) {
                    TraderLead.render(llama, trader, x, y, z, partial);
                } else super.func_110827_b(e, x, y, z, yaw, partial);
            }

            @Override
            protected void renderEquippedItems(EntityLivingBase e, float partial) {
                super.renderEquippedItems(e, partial);
                if (mainModel == cow && e instanceof EntityMoobloom bloom && bloom.blooming()) {
                    ItemStack flower = bloom.flower();
                    Block block = Block.getBlockFromItem(flower.getItem());
                    int meta = flower.getItemDamage();
                    IIcon icon = block == net.minecraft.init.Blocks.double_plant ? flower.getItem()
                        .getIconFromDamage(meta) : block.getIcon(0, meta);
                    if (icon == null) return;
                    bindTexture(net.minecraft.client.renderer.texture.TextureMap.locationBlocksTexture);
                    // Use the world's lightmap without shading both sides of a flower like a downward-facing cube.
                    GL11.glDisable(GL11.GL_LIGHTING);
                    GL11.glColor4f(1, 1, 1, 1);
                    for (int i = 0; i < 3; i++) {
                        GL11.glPushMatrix();
                        if (i == 2) ((net.minecraft.client.model.ModelCow) cow).head.postRender(.0625f);
                        GL11.glTranslatef(
                            i == 0 ? -.15f : i == 1 ? .14f : 0,
                            i == 2 ? -.47f : -.095f,
                            i == 0 ? .42f : -.18f);
                        GL11.glScalef(.52f, -.52f, .52f);
                        Tessellator.instance.startDrawingQuads();
                        Tessellator.instance.setNormal(0, 1, 0);
                        field_147909_c.drawCrossedSquares(icon, -.5, -.5, -.5, 1);
                        Tessellator.instance.draw();
                        GL11.glPopMatrix();
                    }
                    GL11.glEnable(GL11.GL_LIGHTING);
                }
                if (!(mainModel instanceof ModernModel rig)) return;
                ItemStack stack = e instanceof EntityAllay a ? a.sample()
                    : e instanceof EntityCopperGolem g ? g.display() : e.getHeldItem();
                if (stack == null || !(e instanceof EntityAllay || e instanceof EntityCopperGolem
                    || e instanceof EntityDrowned
                    || e instanceof EntityParched
                    || e instanceof EntityVex)) return;
                GL11.glPushMatrix();
                if (e instanceof EntityCopperGolem || e instanceof EntityAllay) {
                    GL11.glTranslatef(
                        0,
                        e instanceof EntityAllay ? 1.19f : .94f,
                        e instanceof EntityAllay ? -.21f : -.48f);
                    GL11.glScalef(.44f, .44f, .44f);
                } else if (e instanceof EntityVex) {
                    rig.hand();
                    // Vex hand scale and handheld item scale, compensating for 1.7's 1.5x sprite scale.
                    float size = .55f * .85f / 1.5f;
                    GL11.glTranslatef(-.03125f, .1875f, .03125f);
                    GL11.glScalef(size, -size, size);
                    GL11.glRotatef(-100, 1, 0, 0);
                    GL11.glRotatef(45, 0, 1, 0);
                } else if (e instanceof EntityParched && stack.getItem() == Items.bow) {
                    rig.hand();
                    // The bow sprite needs the third-person bow transform in the raised arm's local space.
                    GL11.glTranslatef(-.0625f, .5625f, .375f);
                    GL11.glRotatef(-20, 0, 1, 0);
                    GL11.glScalef(.625f, -.625f, .625f);
                    GL11.glRotatef(-100, 1, 0, 0);
                    GL11.glRotatef(45, 0, 1, 0);
                } else {
                    rig.hand();
                    GL11.glTranslatef(0, .64f, 0);
                    GL11.glRotatef(-95, 1, 0, 0);
                    GL11.glRotatef(35, 0, 1, 0);
                    GL11.glScalef(.65f, .65f, .65f);
                }
                renderManager.itemRenderer.renderItem(e, stack, 0);
                GL11.glPopMatrix();
            }
        });
    }

    private static int variant(Entity e) {
        if (e instanceof EntityFrog f) return f.variant();
        if (e instanceof EntityLlama l) return l.coat();
        if (e instanceof EntityAxolotl ax) return ax.color();
        if (e instanceof EntityParrot bird) return bird.color();
        if (e instanceof EntityCopperGolem g) return g.patina();
        if (e instanceof EntityVex v && v.charging()) return 1;
        return 0;
    }

    private static String[] sheets(String key) {
        switch (key) {
            case "frog":
                return new String[] { "frog/frog_temperate", "frog/frog_warm", "frog/frog_cold" };
            case "tadpole":
                return new String[] { "tadpole/tadpole" };
            case "axolotl":
                return new String[] { "axolotl/axolotl_lucy", "axolotl/axolotl_wild", "axolotl/axolotl_gold",
                    "axolotl/axolotl_cyan", "axolotl/axolotl_blue" };
            case "parrot":
                return new String[] { "parrot/parrot_red_blue", "parrot/parrot_blue", "parrot/parrot_green",
                    "parrot/parrot_yellow_blue", "parrot/parrot_grey" };
            case "goat":
                return new String[] { "goat/goat" };
            case "llama":
                return new String[] { "llama/llama_creamy", "llama/llama_white", "llama/llama_brown",
                    "llama/llama_gray" };
            case "vex":
                return new String[] { "illager/vex", "illager/vex_charging" };
            case "allay":
                return new String[] { "allay/allay" };
            case "copper_golem":
                return new String[] { "copper_golem/copper_golem", "copper_golem/copper_golem_exposed",
                    "copper_golem/copper_golem_weathered", "copper_golem/copper_golem_oxidized" };
            case "frostbite":
                return new String[] { "zombie/frostbite" };
            case "drowned":
                return new String[] { "zombie/drowned" };
            case "parched":
                return new String[] { "skeleton/parched" };
            default:
                return new String[0];
        }
    }

    private static final class GlowSquidRenderer extends RenderSquid {

        private static final boolean ANGELICA = Loader.isModLoaded("angelica");
        private final ResourceLocation skin = texture("glow_squid");
        private final ResourceLocation glow = ModernAssets.entity("squid/glow_squid");
        private final ModelBase fallback = mainModel, modern = new ModelSquid();

        GlowSquidRenderer() {
            super(new WaterModels.Squid(), .5f);
        }

        @Override
        public void doRender(EntitySquid e, double x, double y, double z, float yaw, float t) {
            mainModel = ModernAssets.has(glow) ? modern : fallback;
            super.doRender(e, x, y, z, yaw, t);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntitySquid s) {
            return mainModel == modern ? glow : skin;
        }

        @Override
        protected void renderModel(EntityLivingBase mob, float stride, float amount, float age, float yaw, float pitch,
            float scale) {
            super.renderModel(mob, stride, amount, age, yaw, pitch, scale);
            if (!ANGELICA || mob.isInvisible() || !GL11.glIsEnabled(GL11.GL_TEXTURE_2D)) return;
            float intensity = ((EntityGlowSquid) mob).glowLevel() * .1F;
            if (intensity > 0) glow(mob, stride, amount, age, yaw, pitch, scale, intensity);
        }

        @Optional.Method(modid = "angelica")
        private void glow(EntityLivingBase mob, float stride, float amount, float age, float yaw, float pitch,
            float scale, float intensity) {
            IrisApi iris = IrisApi.getInstance();
            if (!iris.isShaderPackInUse() || iris.isRenderingShadowPass()) return;
            GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT);
            try {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
                GL11.glDepthMask(false);
                GL11.glColor4f(intensity, intensity, intensity, 1);
                GbufferPrograms.setupSpecialRenderCondition(SpecialCondition.ENTITY_EYES);
                try {
                    mainModel.render(mob, stride, amount, age, yaw, pitch, scale);
                } finally {
                    GbufferPrograms.teardownSpecialRenderCondition();
                }
            } finally {
                GL11.glPopAttrib();
            }
        }
    }
}
