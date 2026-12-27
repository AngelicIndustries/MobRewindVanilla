package industries.angelic.mobrewindvanilla.common.entity;

import static industries.angelic.behavioral.compat.modern.brain.Memories.LOOK_TARGET;
import static industries.angelic.behavioral.compat.modern.brain.Memories.WALK_TARGET;

import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.brain.ModernBrain;
import industries.angelic.behavioral.compat.modern.brain.ModernTask;
import industries.angelic.behavioral.compat.modern.brain.Targets;
import industries.angelic.behavioral.compat.modern.brain.Tasks;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.nav.Either;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.nav.Ground;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.Senses;
import industries.angelic.behavioral.entity.Walker;
import industries.angelic.behavioral.entity.nav.NavProfile;

/** Body-specific decisions set destinations. Behavioral's sinks own path following and looking. */
abstract class Mind<E extends EntityCreature> extends ModernTask<E> {

    static final NavProfile SHORE = NavProfile.of(Either.of(Ground.walker(), Free.swimmer()));
    static final NavProfile WATER = NavProfile.of(Free.swimmer());
    static final NavProfile AIR = NavProfile.of(Free.flyer());
    static final NavProfile LAND = NavProfile.MODERN_WALKER;
    private int nextWander;

    Mind() {
        super(conditions());
    }

    static <T extends EntityCreature> Behavior.Builder<T> brain(NavProfile nav, Supplier<? extends Mind<T>> factory) {
        return Behavior.<T>builder(
            Nodes.action(
                "brain",
                p -> ModernBrain.<T>builder()
                    .core(1, new Tasks.LookAtTargetSink<>(), new Tasks.MoveToTargetSink<>(nav))
                    .activity("live", 0, factory.get())
                    .startingWith("live")
                    .build(p)))
            .walk(WalkProfile.NATURAL);
    }

    protected boolean canStillUse(Agent<E> a, long now) {
        return true;
    }

    protected boolean timedOut(long now) {
        return false;
    }

    protected abstract void tick(Agent<E> a, long now);

    static <T extends Entity> T nearest(EntityLiving e, Class<T> kind, double radius, Predicate<T> filter) {
        T best = null;
        double distance = radius * radius;
        for (Object o : e.worldObj
            .getEntitiesWithinAABB(kind, e.boundingBox.expand(radius, Math.min(4, radius), radius))) {
            T t = kind.cast(o);
            double d = e.getDistanceSqToEntity(t);
            if (t != e && d < distance && t.isEntityAlive() && filter.test(t)) {
                best = t;
                distance = d;
            }
        }
        return best;
    }

    static boolean valid(Entity host, Entity e) {
        return e != null && host.worldObj == e.worldObj && e.isEntityAlive() && Senses.present(e);
    }

    static void go(Agent<?> a, Targets.Position pos, float speed) {
        a.memory()
            .set(WALK_TARGET, new Targets.Walk(pos, speed, 0));
        a.memory()
            .setFor(LOOK_TARGET, pos, 30);
    }

    static void follow(Agent<?> a, Entity target, float speed) {
        Targets.Walk walk = a.memory()
            .get(WALK_TARGET);
        if (walk == null || walk.position()
            .entity() != target) go(a, Targets.Position.of(target), speed);
    }

    static boolean tempt(Agent<? extends EntityCreature> a, Item food) {
        return tempt(a, food, 1.15f);
    }

    static boolean tempt(Agent<? extends EntityCreature> a, Item food, float speed) {
        EntityCreature e = a.host();
        EntityPlayer player = e.worldObj.getClosestPlayerToEntity(e, 9);
        if (player == null || player.getHeldItem() == null
            || player.getHeldItem()
                .getItem() != food)
            return false;
        if (e.getDistanceSqToEntity(player) > 4) follow(a, player, speed);
        else a.memory()
            .remove(WALK_TARGET);
        return true;
    }

    /** Shared long jump for frogs and goats. Let the walker handle level, continuous ground. */
    final class LongJump {

        private final int radius, height, min, spread;
        private int ready, launch;
        private Vec3 spot;
        private double startX, startY, startZ;
        private boolean flying;

        LongJump(int radius, int height, int min, int spread) {
            this.radius = radius;
            this.height = height;
            this.min = min;
            this.spread = spread;
        }

        void reset(EntityCreature e) {
            ready = e.ticksExisted + min
                + e.getRNG()
                    .nextInt(spread + 1);
            spot = null;
            flying = false;
        }

        boolean busy() {
            return spot != null;
        }

        boolean tick(Agent<E> a, String sound) {
            E e = a.host();
            int t = e.ticksExisted;
            if (ready == 0) reset(e);
            if (flying) {
                if (!e.onGround && !e.isInWater() && t < launch + 50) return true;
                reset(e);
                return false;
            }
            if (t < ready) return false;
            if (!e.onGround || e.isInWater() || e.getLeashed() || e.isRiding() || e.hurtTime > 0) {
                if (spot != null) reset(e);
                return false;
            }
            if (spot == null) {
                if (a.memory()
                    .has(WALK_TARGET)) return false;
                for (int i = 0; i < 4 && spot == null; i++) {
                    Vec3 v = RandomPos.find(e, LAND, radius, height, RandomPos.Where.LAND);
                    if (v != null && needsLeap(e, v)) spot = v;
                }
                if (spot == null) {
                    reset(e);
                    return false;
                }
                startX = e.posX;
                startY = e.posY;
                startZ = e.posZ;
                launch = t + 40;
                a.memory()
                    .setFor(LOOK_TARGET, Targets.Position.at(spot.xCoord, spot.yCoord, spot.zCoord), 41);
            }
            if (e.getDistanceSq(startX, startY, startZ) > .09 || a.memory()
                .has(WALK_TARGET)) {
                reset(e);
                return false;
            }
            if (t < launch) {
                float yaw = (float) Math.toDegrees(Math.atan2(e.posX - spot.xCoord, spot.zCoord - e.posZ));
                request(a, Walker.MOVE, Move.face(yaw));
                return true;
            }
            Move impulse = arc(e, spot);
            if (impulse == null) {
                reset(e);
                return false;
            }
            flying = true;
            e.playSound(sound, 1, 1);
            if (e instanceof EntityFrog frog) frog.startLeap();
            request(a, Walker.MOVE, impulse);
            return true;
        }

        private boolean needsLeap(EntityCreature e, Vec3 v) {
            double dx = v.xCoord - e.posX, dz = v.zCoord - e.posZ;
            if (dx * dx + dz * dz < 2.25 || Math.abs(v.yCoord - e.posY) > height + .1) return false;
            if (Math.abs(v.yCoord - e.posY) > 1.1) return true;
            int y = MathHelper.floor_double(e.posY);
            for (int i = 1; i < 5; i++) {
                int x = MathHelper.floor_double(e.posX + dx * i / 5);
                int z = MathHelper.floor_double(e.posZ + dz * i / 5);
                if (!e.worldObj.blockExists(x, y, z)) return false;
                if (!World.doesBlockHaveSolidTopSurface(e.worldObj, x, y - 1, z)
                    && !World.doesBlockHaveSolidTopSurface(e.worldObj, x, y, z)) return true;
            }
            return false;
        }

        // 1.7 applies ground friction on takeoff and separate horizontal and vertical drag thereafter.
        private Move arc(EntityCreature e, Vec3 v) {
            double dx = v.xCoord - e.posX, dz = v.zCoord - e.posZ, dy = v.yCoord - e.posY;
            int x = MathHelper.floor_double(v.xCoord), y = MathHelper.floor_double(v.yCoord),
                z = MathHelper.floor_double(v.zCoord);
            if (!e.worldObj.blockExists(x, y, z) || !World.doesBlockHaveSolidTopSurface(e.worldObj, x, y - 1, z))
                return null;
            double rise = Math.sqrt(dx * dx + dz * dz) * Math.tan(
                Math.toRadians(
                    65 + e.getRNG()
                        .nextInt(4) * 5));
            if (rise <= dy) return null;
            double vy = rise * Math.sqrt(.04 / (rise - dy));
            double up = vy, h = 0, horizontal = 0, speed = 1;
            int ticks = 0;
            if (vy > 1.5) return null;
            do {
                h += up;
                up = (up - .08) * .98;
                horizontal += speed;
                speed *= ticks++ == 0 ? .546 : .91;
            } while ((up > 0 || h > dy) && ticks < 45);
            if (ticks >= 45 || horizontal < 2) return null;
            double vx = dx / horizontal, vz = dz / horizontal;
            h = 0;
            up = vy;
            speed = 1;
            double along = 0;
            for (int i = 0; i < ticks; i++) {
                along += speed;
                h += up;
                if (!e.worldObj
                    .getCollidingBoundingBoxes(
                        e,
                        e.boundingBox.getOffsetBoundingBox(vx * along, i == ticks - 1 ? dy : h, vz * along))
                    .isEmpty()) return null;
                up = (up - .08) * .98;
                speed *= i == 0 ? .546 : .91;
            }
            return Move.launch(vx, vy, vz, (float) Math.toDegrees(Math.atan2(-dx, dz)));
        }
    }

    void wander(Agent<E> a, NavProfile nav, RandomPos.Where where, float speed) {
        E e = a.host();
        if (e.ticksExisted < nextWander || a.memory()
            .has(WALK_TARGET)) return;
        Vec3 v = RandomPos.find(e, nav, 6, 3, where);
        nextWander = e.ticksExisted + (v == null ? 100 : 32)
            + a.random()
                .nextInt(45);
        if (v != null) go(a, Targets.Position.at(v.xCoord, v.yCoord, v.zCoord), speed);
    }
}
