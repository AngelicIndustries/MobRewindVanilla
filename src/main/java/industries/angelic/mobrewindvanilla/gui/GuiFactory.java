package industries.angelic.mobrewindvanilla.gui;

import java.util.Arrays;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;

import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.IConfigElement;
import industries.angelic.mobrewindvanilla.Config;
import industries.angelic.mobrewindvanilla.MobRewindVanilla;

public final class GuiFactory implements IModGuiFactory {

    @Override
    public void initialize(Minecraft mc) {}

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return Options.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement e) {
        return null;
    }

    public static final class Options extends GuiConfig {

        public Options(GuiScreen parent) {
            super(
                parent,
                Arrays.<IConfigElement>asList(
                    new ConfigElement<>(Config.instance.getCategory(Config.Categories.SPAWNING)),
                    new ConfigElement<>(Config.instance.getCategory(Config.Categories.HABITAT)),
                    new ConfigElement<>(Config.instance.getCategory(Config.Categories.FROGS))),
                MobRewindVanilla.MODID,
                false,
                true,
                "Mob Rewind: Vanilla");
        }

        @Override
        public void onGuiClosed() {
            super.onGuiClosed();
            if (Config.instance.hasChanged()) Config.instance.save();
        }
    }
}
