package industries.angelic.mobrewindvanilla;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public final class Config extends Configuration {

    public static final class Categories {

        public static final String FROGS = "frogs";
        public static final String HABITAT = "habitat";
        public static final String SPAWNING = "spawning";
    }

    public static Config instance;
    public boolean wildFrostbite = true;

    Config(File file) {
        super(file);
        instance = this;
    }
}
