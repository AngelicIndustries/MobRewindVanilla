package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public final class TraderVisits extends WorldSavedData {

    private static final String KEY = "mobrewindvanilla_trader";
    private int delay = 24000, chance = 25;

    public TraderVisits(String name) {
        super(name);
    }

    public void writeToNBT(NBTTagCompound n) {
        n.setInteger("Delay", delay);
        n.setInteger("Chance", chance);
    }

    public void readFromNBT(NBTTagCompound n) {
        delay = n.getInteger("Delay");
        chance = MathHelper.clamp_int(n.getInteger("Chance"), 25, 75);
    }

    public static final class Spawner {

        @SubscribeEvent
        public void tick(TickEvent.WorldTickEvent event) {
            World w = event.world;
            if (event.phase != TickEvent.Phase.END || w.isRemote
                || w.provider.dimensionId != 0
                || !w.getGameRules()
                    .getGameRuleBooleanValue("doMobSpawning")
                || w.getGameRules()
                    .hasRule("doTraderSpawning")
                    && !w.getGameRules()
                        .getGameRuleBooleanValue("doTraderSpawning"))
                return;
            TraderVisits data = (TraderVisits) w.perWorldStorage.loadData(TraderVisits.class, KEY);
            if (data == null) {
                data = new TraderVisits(KEY);
                w.perWorldStorage.setData(KEY, data);
            }
            data.advance(w);
        }
    }

    private void advance(World w) {
        markDirty();
        if (--delay > 0) return;
        delay = 24000;
        int roll = chance;
        chance = Math.min(chance + 25, 75);
        if (w.rand.nextInt(100) > roll) return;
        if (w.playerEntities.isEmpty()) {
            chance = 25;
            return;
        }
        EntityPlayer p = (EntityPlayer) w.playerEntities.get(w.rand.nextInt(w.playerEntities.size()));
        if (!p.isEntityAlive() || w.rand.nextInt(10) != 0) return;
        int px = MathHelper.floor_double(p.posX), pz = MathHelper.floor_double(p.posZ);
        EntityWanderingTrader trader = new EntityWanderingTrader(w);
        for (int i = 0; i < 10; i++) {
            int x = px + w.rand.nextInt(96) - 48, z = pz + w.rand.nextInt(96) - 48;
            if (!w.getChunkProvider()
                .chunkExists(x >> 4, z >> 4)) continue;
            int y = w.getTopSolidOrLiquidBlock(x, z);
            if (!place(trader, x, y, z)) continue;
            trader.visit(px, MathHelper.floor_double(p.posY), pz);
            if (w.spawnEntityInWorld(trader)) chance = 25;
            return;
        }
    }

    static void escort(EntityWanderingTrader trader) {
        World w = trader.worldObj;
        EntityTraderLlama llama = new EntityTraderLlama(w);
        for (int i = 0; i < 10; i++) {
            int x = MathHelper.floor_double(trader.posX) + w.rand.nextInt(9) - 4;
            int z = MathHelper.floor_double(trader.posZ) + w.rand.nextInt(9) - 4;
            int base = MathHelper.floor_double(trader.boundingBox.minY);
            if (!w.blockExists(x, base, z)) continue;
            for (int y = base + 2; y >= base - 2; y--) {
                if (!place(llama, x, y, z)) continue;
                llama.onSpawnWithEgg(null);
                if (w.spawnEntityInWorld(llama)) llama.setLeashedToEntity(trader, true);
                return;
            }
        }
    }

    private static boolean place(EntityLiving mob, int x, int y, int z) {
        World w = mob.worldObj;
        if (y < 1 || y + 2 >= w.getActualHeight() || !World.doesBlockHaveSolidTopSurface(w, x, y - 1, z)) return false;
        mob.setLocationAndAngles(x + .5, y, z + .5, w.rand.nextFloat() * 360, 0);
        return w.checkNoEntityCollision(mob.boundingBox) && w.getCollidingBoundingBoxes(mob, mob.boundingBox)
            .isEmpty() && !w.isAnyLiquid(mob.boundingBox);
    }
}
