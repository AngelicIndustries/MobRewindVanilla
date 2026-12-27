package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.pathfinding.PathNavigate;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import industries.angelic.nimblespiders.common.Config;
import industries.angelic.nimblespiders.common.entity.mob.ClimberAccess;
import industries.angelic.nimblespiders.common.entity.mob.SpiderClimber;
import industries.angelic.nimblespiders.common.entity.movement.AdvancedClimberPathNavigator;
import industries.angelic.nimblespiders.common.entity.movement.ClimberLookController;
import industries.angelic.nimblespiders.common.entity.movement.ClimberMoveController;
import industries.angelic.nimblespiders.common.network.ClimberNetwork;
import industries.angelic.nimblespiders.mixins.early.minecraft.AccessorEntityLiving;

/** Use Nimble's surface navigator on land and return the helpers to Behavioral for swimming. */
final class CrabClimbing {

    @Optional.Interface(
        modid = "nimble-spiders",
        iface = "industries.angelic.nimblespiders.common.entity.mob.ClimberAccess")
    interface Host extends ClimberAccess {

        CrabClimbing climbing();

        static CrabClimbing attach(EntityCrab crab) {
            if (!Loader.isModLoaded("nimble-spiders") || !Config.isEnabled(crab.getClass())) return null;
            return new CrabClimbing(crab);
        }

        @Override
        @Optional.Method(modid = "nimble-spiders")
        default SpiderClimber nimblespiders$getClimber() {
            return climbing() == null ? null : climbing().state;
        }
    }

    private final EntityCrab crab;
    private final SpiderClimber state;
    private final PathNavigate water;
    private final AdvancedClimberPathNavigator land;
    private final EntityMoveHelper swimMove, climbMove;
    private final EntityLookHelper swimLook, climbLook;
    private boolean attached;
    private int nextSync, nextScan;

    private CrabClimbing(EntityCrab crab) {
        this.crab = crab;
        state = new SpiderClimber(crab, 1, false, .225);
        water = crab.getNavigator();
        swimMove = crab.getMoveHelper();
        swimLook = crab.getLookHelper();
        land = new AdvancedClimberPathNavigator(crab, crab.worldObj);
        land.setCanSwim(true);
        climbMove = new ClimberMoveController(crab);
        climbLook = new ClimberLookController(crab);
        surface(true);
    }

    private void surface(boolean enabled) {
        if (enabled == attached) return;
        crab.getNavigator()
            .clearPathEntity();
        AccessorEntityLiving access = (AccessorEntityLiving) (Object) crab;
        access.setNavigator(enabled ? land : water);
        access.setMoveHelper(enabled ? climbMove : swimMove);
        access.setLookHelper(enabled ? climbLook : swimLook);
        crab.stepHeight = enabled ? .1f : 1;
        attached = enabled;
    }

    void tick() {
        if (!crab.worldObj.isRemote) {
            if (tilted() || crab.isCollidedHorizontally && !crab.isInWater()) surface(true);
            else if (crab.isInWater()) surface(false);
            else if (crab.ticksExisted >= nextScan) {
                // Keep the ordinary walker in open terrain. Check for block faces,
                // excluding the floor and other entities, before the next approach.
                nextScan = crab.ticksExisted + 10;
                double r = attached ? 4 : 3;
                surface(
                    !crab.worldObj.func_147461_a(
                        crab.boundingBox.expand(r, 0, r)
                            .offset(0, .1, 0))
                        .isEmpty());
            }
        }
        if (crab.worldObj.isRemote) state.updateClientAngles();
        else if (crab.ticksExisted >= nextSync) {
            nextSync = crab.ticksExisted + (tilted() || attached ? 3 : 6);
            if (crab.worldObj instanceof net.minecraft.world.WorldServer server && !server.getEntityTracker()
                .getTrackingPlayers(crab)
                .isEmpty()) ClimberNetwork.send(state);
        }
    }

    boolean onWall() {
        return attached && state.orientationNormal.y < .9;
    }

    private boolean tilted() {
        return state.orientationNormal.y < .99999 || state.prevOrientationNormal.y < .99999;
    }

    // Let the ordinary ground motor handle flat stretches. Surface smoothing is needed
    // at a wall, on an edge or while rotating back upright as the crab enters water.
    boolean surfaceTravel() {
        if (crab.worldObj.isRemote || tilted()) return true;
        if (!attached || crab.isInWater()) return false;
        return !crab.onGround || crab.isCollidedHorizontally
            || land.getClimbEntrySide() != net.minecraftforge.common.util.ForgeDirection.UNKNOWN;
    }

    boolean travel(float side, float forward) {
        return state.travel(side, forward);
    }

    void afterTravel() {
        state.afterVanillaTravel();
    }
}
