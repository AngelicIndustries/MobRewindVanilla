package industries.angelic.mobrewindvanilla.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.MobRewindVanilla;
import industries.angelic.mobrewindvanilla.common.Calls;
import makamys.mclib.core.MCLib;
import makamys.mclib.ext.assetdirector.ADConfig;
import makamys.mclib.ext.assetdirector.AssetDirectorAPI;

public final class ModernAssets {

    private static final Map<ResourceLocation, Boolean> AVAILABLE = new HashMap<>();
    private final Map<ResourceLocation, ResourceLocation> fallback = new HashMap<>();

    // Asset Director treats type=event references as file paths. Request the actual event,
    // then apply the modern reference's gain and pitch before the 1.7 sound engine plays it.
    private static final class Reference {

        final ResourceLocation event;
        final float pitch, volume;

        Reference(String name, float pitch, float volume) {
            event = new ResourceLocation(Calls.mob(name));
            this.pitch = pitch;
            this.volume = volume;
        }
    }

    private final Map<ResourceLocation, Reference> references = new HashMap<>();

    private void imitate(String event, float pitch, float volume) {
        String mob = event.substring(0, event.indexOf('.'));
        references.put(new ResourceLocation(Calls.mob("parrot.imitate." + mob)), new Reference(event, pitch, volume));
    }

    private ModernAssets() {
        references.put(new ResourceLocation(Calls.mob("tadpole.flop")), new Reference("tropical_fish.flop", 1, 1));
        imitate("blaze.ambient", 1.8f, 0.4f);
        imitate("bogged.ambient", 1.7f, 1f);
        imitate("breeze.idle_ground", 1.7f, 0.7f);
        imitate("camel_husk.ambient", 2.0f, 0.7f);
        imitate("creeper.primed", 1.8f, 0.6f);
        imitate("drowned.ambient", 1.8f, 0.6f);
        imitate("elder_guardian.ambient_land", 1.8f, 0.7f);
        imitate("ender_dragon.ambient", 1.8f, 0.2f);
        imitate("endermite.ambient", 1.8f, 0.7f);
        imitate("evoker.cast_spell", 1.8f, 0.6f);
        imitate("ghast.ambient", 1.8f, 0.7f);
        imitate("guardian.ambient", 1.8f, 0.4f);
        imitate("hoglin.ambient", 1.9f, 0.6f);
        imitate("husk.ambient", 1.8f, 0.6f);
        imitate("illusioner.ambient", 1.8f, 0.7f);
        imitate("magma_cube.squish", 1.8f, 0.6f);
        imitate("parched.ambient", 1.8f, 0.7f);
        imitate("phantom.ambient", 1.7f, 0.6f);
        imitate("piglin.ambient", 1.8f, 0.6f);
        imitate("piglin_brute.ambient", 1.8f, 0.6f);
        imitate("pillager.ambient", 1.8f, 0.4f);
        imitate("ravager.ambient", 1.8f, 0.2f);
        imitate("shulker.ambient", 1.7f, 0.4f);
        imitate("silverfish.ambient", 1.8f, 0.7f);
        imitate("skeleton.ambient", 1.7f, 1f);
        imitate("slime.squish", 1.8f, 0.6f);
        imitate("spider.ambient", 1.8f, 0.6f);
        imitate("stray.ambient", 1.6f, 0.6f);
        imitate("vex.ambient", 1.6f, 0.8f);
        imitate("vindicator.ambient", 1.7f, 0.6f);
        imitate("warden.tendril_clicks", 2.0f, 0.8f);
        imitate("witch.ambient", 1.8f, 0.5f);
        imitate("wither.ambient", 1.8f, 0.2f);
        imitate("wither_skeleton.ambient", 1.8f, 0.7f);
        imitate("zoglin.ambient", 1.9f, 0.6f);
        imitate("zombie.ambient", 1.8f, 0.6f);
        imitate("zombie_horse.ambient", 1.8f, 0.7f);
        imitate("zombie_nautilus.ambient", 1.8f, 0.7f);
        imitate("zombie_villager.ambient", 1.8f, 0.6f);
    }

    public static void request() {
        MCLib.init();
        ADConfig config = new ADConfig();
        config.addJar(Calls.VERSION);
        ModernAssets assets = new ModernAssets();
        assets.events(config, "entity.frog", "ambient death hurt eat tongue lay_spawn long_jump step");
        assets.events(config, "entity.tadpole", "death hurt grow_up flop");
        assets.events(config, "entity.axolotl", "idle_water idle_air hurt death attack swim splash");
        assets.events(config, "entity.glow_squid", "ambient death hurt squirt");
        assets.events(
            config,
            "entity.goat",
            "ambient death hurt prepare_ram ram_impact long_jump horn_break milk eat step");
        assets.events(config, "entity.goat.screaming", "ambient death hurt prepare_ram ram_impact long_jump milk eat");
        assets.events(config, "entity.parrot", "ambient death hurt eat fly step");
        assets.events(config, "entity.parrot.imitate", String.join(" ", Calls.MIMICS));
        assets.events(config, "entity.frostbite", "ambient death hurt step throw converted_to_zombie");
        assets.events(config, "entity.ice_ball", "throw break");
        assets.events(config, "entity.turtle", "lay_egg egg_hatch egg_break egg_crack");
        assets.events(config, "entity.skeleton", "shoot");
        assets.events(config, "entity.zombie", "converted_to_drowned");
        assets.events(config, "entity.cow", "ambient hurt death step milk");
        assets.events(config, "block.amethyst_block", "chime");
        assets.events(config, "block.frogspawn", "break fall hit step place hatch");
        assets.events(config, "block.copper_golem_statue", "break fall hit step place");
        assets.events(config, "entity", "copper_golem_become_statue");
        assets.events(config, "item.axe", "scrape wax_off");
        assets.events(config, "item.honeycomb", "wax_on");
        assets.events(
            config,
            "entity.wandering_trader",
            "ambient death disappeared drink_milk drink_potion hurt no reappeared trade yes");
        assets.events(config, "entity.llama", "ambient death hurt spit eat chest swag angry step");
        assets.events(config, "entity.vex", "ambient death hurt charge");
        assets.events(config, "entity.drowned", "ambient ambient_water death death_water hurt hurt_water swim step");
        assets.events(config, "entity.parched", "ambient death hurt step");
        assets.events(
            config,
            "entity.allay",
            "ambient_with_item ambient_without_item death hurt item_given item_taken item_thrown");
        assets.events(
            config,
            "entity.copper_golem",
            "death hurt item_drop item_no_drop no_item_get no_item_no_get spin spawn step shear");
        assets.events(config, "entity.copper_golem_weathered", "death hurt spin step");
        assets.events(config, "entity.copper_golem_oxidized", "death hurt spin step");
        assets.events(config, "entity.bee", "pollinate");
        assets.events(config, "item.bucket", "fill_tadpole empty_tadpole fill_axolotl empty_axolotl");
        assets.events(config, "item.goat_horn", "sound.0 sound.1 sound.2 sound.3 sound.4 sound.5 sound.6 sound.7");
        AssetDirectorAPI.register(config);
        MinecraftForge.EVENT_BUS.register(assets);
    }

    private void events(ADConfig config, String base, String events) {
        boolean hostile = base.equals("entity.drowned") || base.equals("entity.parched")
            || base.equals("entity.vex")
            || base.equals("entity.frostbite");
        for (String name : events.split(" ")) {
            String event = base + "." + name;
            Reference reference = references.get(new ResourceLocation(Calls.SOUNDS, event));
            if (reference != null) event = reference.event.getResourcePath();
            config.addSoundEvent(
                Calls.SOUND_VERSION,
                event,
                base.startsWith("block.") ? "block" : hostile ? "hostile" : "neutral");
            String sound = null;
            if (name.startsWith("ambient")) {
                if (base.endsWith("frog")) sound = Content.PREFIX + "croak";
                if (base.endsWith("llama")) sound = Content.PREFIX + "hum";
                if (base.endsWith("parrot")) sound = Content.PREFIX + "chirp";
            }
            if (name.startsWith("hurt") || name.startsWith("death"))
                sound = "game." + (hostile ? "hostile" : "neutral") + (name.startsWith("hurt") ? ".hurt" : ".die");
            if (sound != null) fallback.put(new ResourceLocation(Calls.SOUNDS, event), new ResourceLocation(sound));
        }
    }

    @SubscribeEvent
    public void unavailable(PlaySoundEvent17 event) {
        ISound original = event.sound;
        if (event.category != null || original == null || event.result != original) return;
        Reference ref = references.get(original.getPositionedSoundLocation());
        if (ref != null) {
            event.result = new PositionedSoundRecord(
                ref.event,
                original.getVolume() * ref.volume,
                original.getPitch() * ref.pitch,
                original.getXPosF(),
                original.getYPosF(),
                original.getZPosF());
            return;
        }
        ResourceLocation alt = fallback.get(original.getPositionedSoundLocation());
        if (alt != null) event.result = new PositionedSoundRecord(
            alt,
            original.getVolume(),
            original.getPitch(),
            original.getXPosF(),
            original.getYPosF(),
            original.getZPosF());
    }

    static void listen() {
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(manager -> {
                AVAILABLE.clear();
                MobRewindVanilla.LOG.info(
                    "Asset Director {} entity textures available: {}",
                    Calls.VERSION,
                    has(entity("frog/frog_temperate")));
            });
    }

    static ResourceLocation entity(String path) {
        return new ResourceLocation(Calls.DOMAIN, "textures/entity/" + path + ".png");
    }

    static boolean has(ResourceLocation location) {
        return AVAILABLE.computeIfAbsent(location, key -> {
            try (InputStream in = Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(key)
                .getInputStream()) {
                return in.read() != -1;
            } catch (IOException e) {
                return false;
            }
        });
    }

    /** Translate modern item/block paths into 1.7 atlas entries with a local offline fallback. */
    public static IIcon sprite(net.minecraft.client.renderer.texture.IIconRegister icons, String name, boolean block) {
        String key = Content.PREFIX + name;
        if (!(icons instanceof TextureMap atlas)) return icons.registerIcon(key);
        TextureAtlasSprite sprite = new TextureAtlasSprite(key) {

            @Override
            public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
                return true;
            }

            @Override
            public boolean load(IResourceManager manager, ResourceLocation location) {
                String folder = block ? "block" : "item";
                ResourceLocation modern = new ResourceLocation(
                    name.startsWith("crab_") || name.equals("buttercup") ? "friendsandfoes" : Calls.DOMAIN,
                    "textures/" + folder + "/" + name + ".png");
                ResourceLocation local = new ResourceLocation(
                    MobRewindVanilla.MODID,
                    "textures/" + folder + "s/" + name + ".png");
                for (ResourceLocation source : new ResourceLocation[] { modern, local }) {
                    try (InputStream stream = manager.getResource(source)
                        .getInputStream()) {
                        BufferedImage[] levels = new BufferedImage[5];
                        levels[0] = ImageIO.read(stream);
                        if (levels[0] == null || levels[0].getWidth() != levels[0].getHeight()) continue;
                        loadSprite(levels, null, false);
                        return false;
                    } catch (IOException ignored) {}
                }
                return true;
            }
        };
        return atlas.setTextureEntry(key, sprite) ? sprite : icons.registerIcon(key);
    }
}
