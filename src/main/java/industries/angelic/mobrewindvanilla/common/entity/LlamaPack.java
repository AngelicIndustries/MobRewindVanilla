package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.network.PacketBuffer;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.factory.AbstractUIFactory;
import com.cleanroommc.modularui.factory.EntityGuiData;
import com.cleanroommc.modularui.factory.GuiManager;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.item.InvWrapper;
import com.cleanroommc.modularui.utils.item.ItemStackHandler;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.SlotGroupWidget;
import com.cleanroommc.modularui.widgets.slot.ItemSlot;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;

public final class LlamaPack extends AbstractUIFactory<LlamaPack.Data> {

    static final LlamaPack INSTANCE = new LlamaPack();

    private LlamaPack() {
        super("mobrewindvanilla:llama_pack");
    }

    public static void register() {
        GuiManager.registerFactory(INSTANCE);
    }

    // The open packet carries the layout. Equipping a chest and immediately opening
    // the pack can otherwise race the client's next entity metadata update.
    static final class Data extends EntityGuiData {

        final int columns;

        Data(EntityPlayer p, EntityLlama llama, int columns) {
            super(p, llama);
            this.columns = columns;
        }
    }

    void open(EntityPlayer p, EntityLlama llama) {
        GuiManager.open(this, new Data(p, llama, llama.packed() ? llama.strength() : 0), verifyServerSide(p));
    }

    public EntityLlama getGuiHolder(Data d) {
        return (EntityLlama) d.getGuiHolder();
    }

    public void writeGuiData(Data d, PacketBuffer b) {
        b.writeInt(
            d.getGuiHolder()
                .getEntityId());
        b.writeByte(d.columns);
    }

    public Data readGuiData(EntityPlayer p, PacketBuffer b) {
        return new Data(p, (EntityLlama) p.worldObj.getEntityByID(b.readInt()), b.readUnsignedByte());
    }

    public boolean canInteractWith(EntityPlayer p, Data d) {
        EntityLlama l = getGuiHolder(d);
        return l != null && l.worldObj == p.worldObj
            && l.isEntityAlive()
            && p.getDistanceSqToEntity(l) < 64
            && l.tamed()
            && !l.isChild()
            && d.columns == (l.packed() ? l.strength() : 0)
            && super.canInteractWith(p, d);
    }

    static ModularPanel build(EntityGuiData data, PanelSyncManager sync, IInventory bags, ItemStackHandler decor,
        int columns) {
        sync.registerSlotGroup("rug", 1, 10);
        if (columns > 0) sync.registerSlotGroup("pack", columns, 20);
        sync.bindPlayerInventory(data.getPlayer());
        ModularPanel panel = new ModularPanel("llama_pack").size(176, 178);
        panel.child(
            IKey.str(
                data.getGuiHolder()
                    .getCommandSenderName())
                .asWidget()
                .pos(8, 7)
                .size(160, 10));
        panel.child(
            IKey.lang("container.mobrewindvanilla.carpet")
                .asWidget()
                .pos(8, 23)
                .size(59, 10));
        panel.child(
            new ItemSlot().slot(
                new ModularSlot(decor, 0).filter(s -> decor.isItemValid(0, s))
                    .slotGroup("rug"))
                .pos(8, 37));
        if (columns > 0) {
            InvWrapper pack = new InvWrapper(bags);
            int left = 122 - 9 * columns;
            for (int i = 0; i < 3 * columns; i++) {
                panel.child(
                    new ItemSlot().slot(new ModularSlot(pack, i).slotGroup("pack"))
                        .pos(left + 18 * (i % columns), 21 + 18 * (i / columns)));
            }
        }
        panel.child(
            IKey.lang("container.inventory")
                .asWidget()
                .pos(8, 82)
                .size(162, 10));
        panel.child(SlotGroupWidget.playerInventory(7, true));
        return panel;
    }
}
