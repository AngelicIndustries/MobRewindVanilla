package industries.angelic.mobrewindvanilla;

import industries.angelic.mobrewindvanilla.client.Renderers;

public final class ClientProxy extends CommonProxy {

    @Override
    public void init() {
        super.init();
        Renderers.register();
    }
}
