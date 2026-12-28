package industries.angelic.mobrewindvanilla.common.entity;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.BreedGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TemptGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.DolphinMotor;
import industries.angelic.behavioral.entity.SwitchMotor;
import industries.angelic.behavioral.entity.act.BlockEdits;
import industries.angelic.mobrewindvanilla.Content;
import industries.angelic.mobrewindvanilla.SpawnRules;
import industries.angelic.mobrewindvanilla.common.block.CrabEggs;

public final class EntityCrab extends Grazer implements CrabClimbing.Host {

    private final CrabClimbing climber;

    public static final Behavior<EntityCrab> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "shore",
                ModernGoals.<EntityCrab>goalSelector()
                    .add(
                        0,
                        "panic",
                        p -> new industries.angelic.behavioral.compat.modern.goal.PanicGoal<>(p, Mind.SHORE, 2))
                    .add(1, "nest", Nest::new)
                    .add(2, "breed", Pair::new)
                    .add(2, "kelp", p -> new TemptGoal<>(p, Mind.SHORE, 1.25, EntityCrab::food, false))
                    .add(3, "display", Display::new)
                    .add(
                        4,
                        "swim",
                        p -> new RandomSwimmingGoal<EntityCrab>(p, Mind.SHORE, 1, 55).onlyWhile(EntityCrab::isInWater))
                    .add(5, "patrol", p -> new RandomStrollGoal<>(p, Mind.SHORE, 1, 75))
                    .add(6, "watch", p -> new LookGoals.LookAtPlayer<>(p, Mind.SHORE, EntityPlayer.class, 6))
                    .build(),
                ModernGoals.controls()))
        .motor(SwitchMotor.steering(EntityCrab::isInWater, DolphinMotor.of(DolphinMotor.Profile.sinking(.7f, .7f))))
        .ownHelpers()
        .walk(WalkProfile.NATURAL)
        .build();

    private boolean egg;
    private int[] home;
    private int climbing, jukeboxCheck;
    private int[] jukebox;
    private static final java.util.Set<Item> kelp = java.util.Collections
        .newSetFromMap(new java.util.IdentityHashMap<>());
    private static boolean hasKelp;

    public static void findKelp() {
        kelp.clear();
        for (Object value : Item.itemRegistry) {
            Item item = (Item) value;
            String key = Item.itemRegistry.getNameForObject(item);
            if (key.endsWith(":kelp") || key.startsWith("plantmegapack:waterKelpGiant")
                || key.equals("plantmegapack:oceanTangle")) kelp.add(item);
        }
        hasKelp = !kelp.isEmpty() || !OreDictionary.getOres("cropKelp")
            .isEmpty()
            || !OreDictionary.getOres("kelp")
                .isEmpty();
    }

    private static boolean food(ItemStack s) {
        if (s == null) return false;
        if (!hasKelp) return s.getItem() == Items.fish;
        if (kelp.contains(s.getItem())) return true;
        for (int id : OreDictionary.getOreIDs(s)) {
            String name = OreDictionary.getOreName(id);
            if (name.equals("cropKelp") || name.equals("kelp")) return true;
        }
        return false;
    }

    public EntityCrab(World w) {
        super(w, .72f, .42f);
        stepHeight = 1;
        dataWatcher.updateObject(21, (byte) rand.nextInt(3));
        setScaleForAge(false);
        jukeboxCheck = 1 + rand.nextInt(24);
        climber = CrabClimbing.Host.attach(this);
    }

    @Override
    protected int health() {
        return 15;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.movementSpeed).setBaseValue(.225);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, (byte) 0);
        dataWatcher.addObject(21, (byte) 2);
    }

    public float shellScale() {
        return .9f + .05f * dataWatcher.getWatchableObjectByte(21);
    }

    @Override
    public void setScaleForAge(boolean baby) {
        setScale(shellScale() * (baby ? .5f : 1));
    }

    public int pose() {
        return dataWatcher.getWatchableObjectByte(20);
    }

    private void pose(int value) {
        if (pose() != value) dataWatcher.updateObject(20, (byte) value);
    }

    public boolean hasEgg() {
        return egg;
    }

    @Override
    public boolean isOnLadder() {
        return climber == null && (climbing > 8 || super.isOnLadder());
    }

    private boolean onWall() {
        return climber == null ? isOnLadder() : climber.onWall();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (climber == null) climbing = isCollidedHorizontally ? climbing + 1 : 0;
        else climber.tick();
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (home == null) home = new int[] { MathHelper.floor_double(posX), MathHelper.floor_double(posY),
            MathHelper.floor_double(posZ) };
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setBoolean("HasEgg", egg);
        data.setByte("ShellSize", dataWatcher.getWatchableObjectByte(21));
        if (home != null) data.setIntArray("CrabHome", home);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        egg = data.getBoolean("HasEgg");
        if (data.hasKey("ShellSize")) {
            dataWatcher.updateObject(21, (byte) MathHelper.clamp_int(data.getByte("ShellSize"), 0, 2));
            setScaleForAge(isChild());
        }
        int[] stored = data.getIntArray("CrabHome");
        home = stored.length == 3 ? stored : null;
    }

    public boolean canBreatheUnderwater() {
        return true;
    }

    public void moveEntityWithHeading(float s, float f) {
        boolean surface = climber != null && climber.surfaceTravel();
        if (surface && climber.travel(s, f)) return;
        if (isInWater()) DolphinMotor.travel(this, true);
        else super.moveEntityWithHeading(s, f);
        if (surface) climber.afterTravel();
    }

    public boolean isBreedingItem(ItemStack s) {
        return !egg && food(s);
    }

    public EntityCrab createChild(EntityAgeable other) {
        return new EntityCrab(worldObj);
    }

    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        return CrabEggs.ground(worldObj.getBlock(x, y - 1, z)) && worldObj.getFullBlockLightValue(x, y, z) > 8
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    private static final class Pair extends BreedGoal<EntityCrab> {

        Pair(String path) {
            super(path, Mind.SHORE, 1);
        }

        @Override
        protected void breed() {
            if (!mob.isInLove() || !partner.isInLove()) return;
            mob.egg = true;
            mob.resetInLove();
            partner.resetInLove();
            mob.setGrowingAge(6000);
            partner.setGrowingAge(6000);
            mob.worldObj.setEntityState(mob, (byte) 18);
            if (mob.worldObj.getGameRules()
                .getGameRuleBooleanValue("doMobLoot"))
                mob.worldObj.spawnEntityInWorld(
                    new net.minecraft.entity.item.EntityXPOrb(
                        mob.worldObj,
                        mob.posX,
                        mob.posY,
                        mob.posZ,
                        random().nextInt(7) + 1));
        }
    }

    private static final class Nest extends ModernGoal<EntityCrab> {

        int[] target;
        int next, until, dig;
        boolean returning;

        Nest(String path) {
            super(path, Mind.SHORE);
            setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean allowed() {
            return mob.egg && !mob.getLeashed()
                && !mob.isRiding()
                && mob.worldObj.getGameRules()
                    .getGameRuleBooleanValue("mobGriefing");
        }

        @Override
        public boolean canUse() {
            if (mob.home == null || mob.ticksExisted < next || !allowed()) return false;
            next = mob.ticksExisted + 120 + random().nextInt(80);
            int[] home = mob.home;
            double distance = mob.getDistanceSq(home[0] + .5, home[1], home[2] + .5);
            returning = distance > 6 && distance < 1024 && mob.worldObj.blockExists(home[0], home[1], home[2]);
            if (returning) target = home;
            else {
                target = BlockEdits.nearest(mob, 16, 5, p -> CrabEggs.site(mob.worldObj, p[0], p[1] + 1, p[2]));
                if (target != null) target[1]++;
            }
            return target != null;
        }

        @Override
        public void start() {
            until = mob.ticksExisted + 360;
            dig = 0;
            if (!close()) approach();
        }

        private void approach() {
            if (!navigation().moveTo(target[0] + .5, target[1], target[2] + .5, 1.1)) until = 0;
        }

        private boolean close() {
            return mob.getDistanceSq(target[0] + .5, target[1], target[2] + .5) < (returning ? 5 : dig == 0 ? 2.25 : 4);
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && allowed()
                && mob.ticksExisted < until
                && mob.worldObj.blockExists(target[0], target[1], target[2])
                && (returning || CrabEggs.site(mob.worldObj, target[0], target[1], target[2]));
        }

        @Override
        public void tick() {
            if (!canContinueToUse()) return;
            if (!close()) {
                if (dig != 0) {
                    // Another animal can push a stationary parent away from its nest.
                    dig = 0;
                    mob.pose(0);
                    approach();
                } else if (navigation().isDone()) until = 0;
                return;
            }
            navigation().stop();
            if (returning) {
                until = 0;
                next = mob.ticksExisted + 1;
                return;
            }
            int x = target[0], y = target[1], z = target[2];
            lookControl().setLookAt(x + .5, y, z + .5);
            if (dig == 0) {
                mob.pose(3);
                dig = mob.ticksExisted + 100;
            }
            if (mob.ticksExisted >= dig && CrabEggs.site(mob.worldObj, x, y, z)) {
                if (mob.worldObj.setBlock(x, y, z, Content.crabEggs, random().nextInt(4), 3)) {
                    mob.egg = false;
                    mob.playSound(industries.angelic.mobrewindvanilla.common.Calls.mob("turtle.lay_egg"), .6f, .95f);
                }
                until = 0;
            }
        }

        @Override
        public void stop() {
            mob.pose(0);
            navigation().stop();
            target = null;
        }
    }

    private static final class Display extends ModernGoal<EntityCrab> {

        EntityPlayer player;
        int wave, until;

        Display(String path) {
            super(path, Mind.SHORE);
            setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        // Only inspect tile entities in the at most four loaded chunks around this crab.
        private int[] findRecord() {
            int cx = MathHelper.floor_double(mob.posX), cz = MathHelper.floor_double(mob.posZ);
            World w = mob.worldObj;
            for (int sx = (cx - 7) >> 4; sx <= (cx + 7) >> 4; sx++)
                for (int sz = (cz - 7) >> 4; sz <= (cz + 7) >> 4; sz++) {
                    if (!w.blockExists(sx << 4, 0, sz << 4)) continue;
                    for (Object tile : w.getChunkFromChunkCoords(sx, sz).chunkTileEntityMap.values()) {
                        if (!(tile instanceof net.minecraft.block.BlockJukebox.TileEntityJukebox box)
                            || box.isInvalid()) continue;
                        int x = box.xCoord, y = box.yCoord, z = box.zCoord;
                        if (mob.getDistanceSq(x + .5, y + .5, z + .5) < 64 && w.getBlockMetadata(x, y, z) > 0)
                            return new int[] { x, y, z };
                    }
                }
            return null;
        }

        private boolean music() {
            int[] pos = mob.jukebox;
            return pos != null && mob.getDistanceSq(pos[0] + .5, pos[1] + .5, pos[2] + .5) < 64
                && mob.worldObj.blockExists(pos[0], pos[1], pos[2])
                && mob.worldObj.getBlock(pos[0], pos[1], pos[2]) == Blocks.jukebox
                && mob.worldObj.getBlockMetadata(pos[0], pos[1], pos[2]) > 0;
        }

        @Override
        public boolean canUse() {
            int t = mob.ticksExisted;
            if (mob.egg || mob.isInLove() || mob.onWall()) return false;
            if (t >= mob.jukeboxCheck) {
                mob.jukeboxCheck = t + 100 + random().nextInt(80);
                mob.jukebox = findRecord();
            }
            if (music()) return true;
            if (wave == 0) wave = t + 400 + random().nextInt(401);
            if (t < wave) return false;
            wave = t + 40;
            player = mob.worldObj.getClosestPlayerToEntity(mob, 10);
            return player != null && !food(player.getHeldItem()) && mob.canEntityBeSeen(player);
        }

        @Override
        public void start() {
            navigation().stop();
            mob.pose(music() ? 2 : 1);
            until = mob.ticksExisted + 40;
        }

        @Override
        public boolean canContinueToUse() {
            return !mob.egg && !mob.isInLove()
                && !mob.onWall()
                && (mob.pose() == 2 ? music()
                    : mob.ticksExisted < until && Mind.valid(mob, player) && !food(player.getHeldItem()));
        }

        @Override
        public void tick() {
            if (mob.pose() == 1 && player != null) lookControl().setLookAt(player, 40, 40);
        }

        @Override
        public void stop() {
            wave = mob.ticksExisted + 400 + random().nextInt(401);
            mob.pose(0);
            player = null;
        }
    }

    @Override
    public CrabClimbing climbing() {
        return climber;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block ground) {
        playSound("friendsandfoes:entity.crab.step", .15f, 1);
    }

    @Override
    protected String getHurtSound() {
        return "friendsandfoes:entity.crab.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "friendsandfoes:entity.crab.death";
    }
}
