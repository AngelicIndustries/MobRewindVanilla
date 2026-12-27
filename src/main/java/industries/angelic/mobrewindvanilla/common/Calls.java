package industries.angelic.mobrewindvanilla.common;

/** Versioned resource IDs are safe to send from a dedicated server. */
public final class Calls {

    public static final String VERSION = "26.1.2";
    public static final String DOMAIN = "minecraft_" + VERSION;

    public static final String SOUND_VERSION = "26.4.1", SOUNDS = "minecraft_" + SOUND_VERSION;
    public static final String[] MIMICS = ("blaze bogged breeze camel_husk creaking creeper drowned elder_guardian ender_dragon endermite evoker frostbite ghast guardian hoglin husk illusioner magma_cube phantom parched piglin piglin_brute pillager ravager shulker silverfish skeleton slime spider stray vex vindicator warden witch wither wither_skeleton zoglin zombie zombie_horse zombie_nautilus zombie_villager")
        .split(" ");

    public static String mob(String event) {
        return SOUNDS + ":entity." + event;
    }

    public static String item(String event) {
        return SOUNDS + ":item." + event;
    }

    public static net.minecraft.block.Block.SoundType blockSounds(String key) {
        String path = SOUNDS + ":block." + key + ".";
        return new net.minecraft.block.Block.SoundType(key, 1, 1) {

            public String getBreakSound() {
                return path + "break";
            }

            public String getStepResourcePath() {
                return path + "step";
            }

            public String func_150496_b() {
                return path + "place";
            }
        };
    }

    private Calls() {}
}
