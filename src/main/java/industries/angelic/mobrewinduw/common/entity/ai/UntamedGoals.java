/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity.ai;

import java.util.EnumSet;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.goal.AvoidEntityGoal;
import industries.angelic.behavioral.compat.modern.goal.FollowParentGoal;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.act.BlockEdits;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewinduw.common.entity.EntityUntamed;
import industries.angelic.mobrewinduw.config.UWConfig;

/** Untamed Wilds' shared goals, on Behavioral's modern goals. */
public final class UntamedGoals {

    private UntamedGoals() {}

    /** Not a creeper, not undead unless the config says so, not of its own species. */
    static boolean fairGame(EntityUntamed mob, EntityLivingBase other) {
        if (other == mob || other instanceof EntityCreeper) return false;
        if (!UWConfig.attackUndead && other.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD) return false;
        return !(other.getClass() == mob.getClass() && ((EntityUntamed) other).getVariant() == mob.getVariant());
    }

    /**
     * {@code GotoSleepGoal}: when its species rests, it lies down where it stands if that is under cover, else it
     * walks to cover nearby. Where there is none it sleeps where it is; the original walked back to its home spot.
     */
    public static class Sleep<E extends EntityUntamed> extends ModernGoal<E> {

        private final double speed;
        private int x, y, z;

        public Sleep(String path, NavProfile nav, double speed) {
            super(path, nav);
            this.speed = speed;
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            if (random().nextInt(200) != 0 || mob.forceSleep < 0 || mob.getAttackTarget() != null) return false;
            boolean wet = mob.isInWater() && !mob.sleepsInWater();
            if (mob.isSleeping()) {
                if (mob.forceSleep <= 0 && (mob.isActive() || wet)) mob.setSleeping(false);
                return false;
            }
            if (mob.isActive() || !mob.canMove() || wet) return false;
            int bx = MathHelper.floor_double(mob.posX), by = MathHelper.floor_double(mob.boundingBox.minY),
                bz = MathHelper.floor_double(mob.posZ);
            if (mob.isInWater() || !mob.worldObj.canBlockSeeTheSky(bx, by, bz)) {
                mob.setSleeping(true);
                return false;
            }
            for (int i = 0; i < 10; i++) {
                int cx = bx + random().nextInt(12) - 6, cy = by + random().nextInt(4) - 2,
                    cz = bz + random().nextInt(12) - 6;
                if (!mob.worldObj.canBlockSeeTheSky(cx, cy, cz) && mob.worldObj.isAirBlock(cx, cy, cz)
                    && mob.worldObj.getBlock(cx, cy - 1, cz)
                        .getMaterial()
                        .isSolid()) {
                    x = cx;
                    y = cy;
                    z = cz;
                    return true;
                }
            }
            mob.setSleeping(true);
            return false;
        }

        @Override
        public void start() {
            navigation().moveTo(x + 0.5D, y, z + 0.5D, speed);
        }

        @Override
        public boolean canContinueToUse() {
            return !navigation().isDone() && mob.getAttackTarget() == null;
        }

        @Override
        public void stop() {
            navigation().stop();
            if (mob.getAttackTarget() == null && !mob.isActive()
                && mob.getDistanceSq(x + 0.5D, y, z + 0.5D) < 4
                && mob.forceSleep >= 0) mob.setSleeping(true);
        }
    }

    /**
     * {@code SmartWanderGoal}: a walk to a random spot, five times rarer while its species rests. One of a pack walks
     * to a spot near its leader, the pack's oldest adult nearby.
     */
    public static class Wander<E extends EntityUntamed> extends RandomStrollGoal<E> {

        private final int baseInterval;
        private final RandomPos.Where where;

        public Wander(String path, NavProfile nav, double speed, int interval, RandomPos.Where where) {
            super(path, nav, speed, interval);
            this.baseInterval = interval;
            this.where = where;
        }

        @Override
        public boolean canUse() {
            if (!mob.canMove()) return false;
            interval = mob.isActive() ? baseInterval : baseInterval * restingSlowdown();
            return super.canUse();
        }

        @Override
        protected Vec3 getPosition() {
            RandomPos.Where where = where();
            EntityUntamed leader = mob.getSpecies().group > 1 ? leader(mob) : null;
            if (leader != null) {
                Vec3 spot = RandomPos.find(leader, navProfile(), 7, 3, where);
                return spot != null ? spot : RandomPos.find(leader, navProfile(), 5, 2, where);
            }
            Vec3 spot = RandomPos.find(mob, navProfile(), 15, 7, where);
            return spot != null ? spot : RandomPos.find(mob, navProfile(), 10, 4, where);
        }

        /** How many times rarer its walks are while its species rests. */
        protected int restingSlowdown() {
            return 5;
        }

        /** Which spots it walks to. */
        protected RandomPos.Where where() {
            return where;
        }

        /** The oldest adult of its species within 16 blocks other than itself, or null when that is itself. */
        private static EntityUntamed leader(EntityUntamed mob) {
            List<?> near = mob.worldObj.getEntitiesWithinAABB(mob.getClass(), mob.boundingBox.expand(16, 4, 16));
            EntityUntamed leader = mob.isChild() ? null : mob;
            for (Object o : near) {
                EntityUntamed other = (EntityUntamed) o;
                if (other.isChild() || other.getVariant() != mob.getVariant()) continue;
                if (leader == null || other.getEntityId() < leader.getEntityId()) leader = other;
            }
            return leader == mob ? null : leader;
        }
    }

    /**
     * {@code SmartAvoidGoal}: every two seconds, or every tick once badly hurt, it runs from anything stronger than
     * itself within 16 blocks; not while it is fighting back against what just hurt it.
     */
    public static class AvoidStronger<E extends EntityUntamed> extends AvoidEntityGoal<E, EntityLivingBase> {

        private final Stronger stronger;
        private int nextCheck = -1;

        public static <E extends EntityUntamed> AvoidStronger<E> of(String path, NavProfile nav) {
            return of(path, nav, 1.2D, 1.6D);
        }

        public static <E extends EntityUntamed> AvoidStronger<E> of(String path, NavProfile nav, double walkSpeed,
            double sprintSpeed) {
            return of(path, nav, 16, walkSpeed, sprintSpeed);
        }

        public static <E extends EntityUntamed> AvoidStronger<E> of(String path, NavProfile nav, float range,
            double walkSpeed, double sprintSpeed) {
            return new AvoidStronger<>(path, nav, new Stronger(), range, walkSpeed, sprintSpeed);
        }

        private AvoidStronger(String path, NavProfile nav, Stronger stronger, float range, double walkSpeed,
            double sprintSpeed) {
            super(path, nav, EntityLivingBase.class, range, walkSpeed, sprintSpeed, stronger);
            this.stronger = stronger;
        }

        @Override
        public boolean canUse() {
            boolean hurt = mob.getHealth() <= mob.getMaxHealth() * 0.4F;
            if (nextCheck < 0) nextCheck = mob.ticksExisted + random().nextInt(40);
            if (!hurt && mob.ticksExisted < nextCheck) return false;
            nextCheck = mob.ticksExisted + 40;
            // Vanilla forgets who hurt it 100 ticks after the hit.
            if (mob.getAITarget() != null || mob.isSleeping()) return false;
            stronger.self = mob;
            return super.canUse();
        }

        @Override
        public void start() {
            mob.setSitting(false);
            super.start();
        }

        private static final class Stronger implements Predicate<EntityLivingBase> {

            EntityUntamed self;

            @Override
            public boolean test(EntityLivingBase other) {
                return AvoidEntityGoal.notCreative(other) && other != self
                    && EntityUntamed.ecoLevel(other) > EntityUntamed.ecoLevel(self);
            }
        }
    }

    /**
     * {@code SmartMeleeAttackGoal}: modern's melee attack with a little extra reach; not for the young, nor while it
     * is kept asleep. Its target is dropped when it gives up. A jumper leaps gaps toward prey it can see, and an attack
     * animation may carry it forward.
     */
    public static class Melee<E extends EntityUntamed> extends MeleeAttackGoal<E> {

        private final double reach;
        private boolean jumper;
        private Animation lunge;
        private int lungeTick;
        private double lungeForward, lungeUp;
        private boolean lunged;
        private int nextGapCheck;
        private float retreatAt;
        private boolean retreating;

        public Melee(String path, NavProfile nav, double speed, boolean longMemory, double reach) {
            super(path, nav, speed, longMemory);
            this.reach = reach;
        }

        /** At or below this share of its health it breaks off and backs away 12 blocks, as Untamed Wilds' big cats. */
        public Melee<E> retreatsAt(float healthShare) {
            retreatAt = healthShare;
            return this;
        }

        private boolean beaten() {
            return retreatAt > 0 && mob.getHealth() <= mob.getMaxHealth() * retreatAt;
        }

        /** It leaps gaps toward prey it can see, as Untamed Wilds' big cats. */
        public Melee<E> jumper() {
            jumper = true;
            return this;
        }

        /** {@code tick} ticks into {@code animation}, on the ground, it springs toward its target. */
        public Melee<E> lunge(Animation animation, int tick, double forward, double up) {
            lunge = animation;
            lungeTick = tick;
            lungeForward = forward;
            lungeUp = up;
            return this;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return jumper || lunge != null || super.requiresUpdateEveryTick();
        }

        @Override
        public void tick() {
            super.tick();
            EntityLivingBase target = mob.getAttackTarget();
            if (target == null) return;
            if (lunge != null) {
                // A far mob thinks less often, so the lunge comes at the first thought on the ground past its tick.
                if (mob.getAnimation() != lunge) lunged = false;
                else if (!lunged && mob.onGround
                    && mob.getAnimationTick() >= lungeTick
                    && mob.getAnimationTick() < lungeTick + 5) {
                        lunged = true;
                        double dx = target.posX - mob.posX, dz = target.posZ - mob.posZ;
                        double length = Math.max(MathHelper.sqrt_double(dx * dx + dz * dz), 0.01D);
                        moveControl().launch(dx / length * lungeForward, lungeUp, dz / length * lungeForward);
                        return;
                    }
            }
            if (jumper && mob.onGround
                && mob.ticksExisted >= nextGapCheck
                && mob.getEntitySenses()
                    .canSee(target)) {
                nextGapCheck = mob.ticksExisted + 2;
                double[] jump = GapJump.across(mob, target);
                if (jump == null) return;
                // One try per edge: back off a second before looking again.
                nextGapCheck = mob.ticksExisted + 20;
                navigation().stop();
                moveControl().launch(jump[0], jump[1], jump[2]);
            }
        }

        @Override
        public boolean canUse() {
            if (mob.isChild() || mob.forceSleep > 0) return false;
            if (beaten() && mob.getAttackTarget() != null) {
                forget();
                return false;
            }
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (beaten()) {
                EntityLivingBase target = mob.getAttackTarget();
                if (target != null) {
                    Vec3 away = RandomPos
                        .away(mob, navProfile(), 12, 7, RandomPos.Where.LAND, target.posX, target.posZ);
                    if (away != null && navigation().moveTo(away.xCoord, away.yCoord, away.zCoord, speedModifier))
                        retreating = true;
                }
                forget();
                return false;
            }
            return super.canContinueToUse();
        }

        private void forget() {
            mob.setAttackTarget(null);
            mob.setRevengeTarget(null);
        }

        @Override
        public void start() {
            mob.wake(300);
            super.start();
        }

        @Override
        public void stop() {
            // Its retreat is a path of its own, which stopping the chase would cut short.
            if (retreating) retreating = false;
            else super.stop();
            mob.setAttackTarget(null);
        }

        @Override
        protected double getAttackReachSqr(EntityLivingBase target) {
            return super.getAttackReachSqr(target) + reach;
        }
    }

    /**
     * {@code HuntMobTarget}: a hungry adult in good health goes after the nearest prey it can see, then waits five
     * minutes before the next hunt. Prey is what {@code prey} allows; never creepers, its own species or, unless the
     * config says so, the undead.
     */
    public static class Hunt<E extends EntityUntamed> extends TargetGoals.NearestAttackable<E, EntityLivingBase> {

        private final int hungerThreshold;
        private final BiPredicate<E, EntityLivingBase> prey;
        private boolean territorial;

        public Hunt(String path, NavProfile nav, int hungerThreshold, BiPredicate<E, EntityLivingBase> prey) {
            super(path, nav, EntityLivingBase.class, 10, true, other -> true);
            this.hungerThreshold = hungerThreshold;
            this.prey = prey;
        }

        /** It defends ground rather than hunting: the hunting option doesn't turn it off. */
        public Hunt<E> territorial() {
            territorial = true;
            return this;
        }

        /** Asleep it still notices prey, and the target wakes it. */
        @Override
        public boolean canUse() {
            if (!territorial && !UWConfig.hunting || mob.isChild()
                || mob.getHealth() < mob.getMaxHealth() / 3
                || mob.huntingCooldown != 0
                || mob.getHunger() > hungerThreshold) return false;
            return super.canUse();
        }

        @Override
        protected boolean canAttack(EntityLivingBase target) {
            return fairGame(mob, target) && prey.test(mob, target) && super.canAttack(target);
        }

        @Override
        public void start() {
            mob.huntingCooldown = 6000;
            super.start();
        }
    }

    /**
     * {@code ProtectChildrenTarget}: with a young one of its species within 8 blocks, it goes for the nearest threat
     * within half its follow range, and turns back when the young one is 12 blocks off. It looks twice a second; the
     * original looked every tick.
     */
    public static class ProtectYoung<E extends EntityUntamed> extends TargetGoals.Target<E> {

        private final BiPredicate<E, EntityLivingBase> threat;
        private EntityUntamed young;
        private EntityLivingBase found;

        public ProtectYoung(String path, NavProfile nav, BiPredicate<E, EntityLivingBase> threat) {
            super(path, nav, true);
            this.threat = threat;
        }

        @Override
        protected double getFollowDistance() {
            return super.getFollowDistance() * 0.5D;
        }

        @Override
        public boolean canUse() {
            if (mob.isChild() || random().nextInt(10) != 0) return false;
            young = null;
            for (Object o : mob.worldObj.getEntitiesWithinAABB(mob.getClass(), mob.boundingBox.expand(8, 4, 8))) {
                EntityUntamed other = (EntityUntamed) o;
                if (other.isChild() && other.getVariant() == mob.getVariant()) {
                    young = other;
                    break;
                }
            }
            if (young == null) return false;
            double range = getFollowDistance();
            found = null;
            double best = Double.MAX_VALUE;
            for (Object o : mob.worldObj
                .getEntitiesWithinAABB(EntityLivingBase.class, mob.boundingBox.expand(range, 4, range))) {
                EntityLivingBase other = (EntityLivingBase) o;
                double distance = mob.getDistanceSqToEntity(other);
                if (distance < best && fairGame(mob, other) && threat.test(mob, other)) {
                    best = distance;
                    found = other;
                }
            }
            return found != null && canAttack(found);
        }

        @Override
        public void start() {
            mob.setAttackTarget(found);
            super.start();
        }

        @Override
        public boolean canContinueToUse() {
            if (young == null || young.isDead || young.getDistanceToEntity(mob) > 12) return false;
            return super.canContinueToUse();
        }

        @Override
        public void stop() {
            super.stop();
            young = null;
            found = null;
        }
    }

    /**
     * {@code AngrySleeperTarget}: a sleeping adult wakes up and attacks what comes within 6 blocks, unless that is
     * far weaker than itself or a player sneaking past. It looks twice a second; the original looked every tick.
     */
    public static class AngrySleeper<E extends EntityUntamed> extends TargetGoals.Target<E> {

        private EntityLivingBase found;

        public AngrySleeper(String path, NavProfile nav) {
            super(path, nav, true);
        }

        @Override
        public boolean canUse() {
            if (!UWConfig.angrySleepers || mob.isChild() || !mob.isSleeping() || mob.forceSleep != 0) return false;
            if (random().nextInt(10) != 0) return false;
            int own = EntityUntamed.ecoLevel(mob);
            found = null;
            for (Object o : mob.worldObj
                .getEntitiesWithinAABB(EntityLivingBase.class, mob.boundingBox.expand(6, 4, 6))) {
                EntityLivingBase other = (EntityLivingBase) o;
                if (!fairGame(mob, other) || own > EntityUntamed.ecoLevel(other) * 2) continue;
                if (other instanceof EntityPlayer && other.isSneaking()) continue;
                if (canAttack(other)) {
                    found = other;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void start() {
            mob.wake(300);
            mob.setAttackTarget(found);
            super.start();
        }
    }

    /**
     * {@code FindItemsGoal}: a hungry adult walks to food lying within 12 blocks and eats it; a meat eater only
     * meat. It looks about every five seconds.
     */
    public static class FindFood<E extends EntityUntamed> extends ModernGoal<E> {

        private final boolean meatOnly;
        private EntityItem food;
        private int ticks;

        public FindFood(String path, NavProfile nav, boolean meatOnly) {
            super(path, nav);
            this.meatOnly = meatOnly;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (mob.getHunger() > 80 || mob.isChild() || !mob.canMove() || random().nextInt(100) != 0) return false;
            food = null;
            double best = Double.MAX_VALUE;
            for (Object o : mob.worldObj.getEntitiesWithinAABB(EntityItem.class, mob.boundingBox.expand(12, 4, 12))) {
                EntityItem item = (EntityItem) o;
                ItemStack stack = item.getEntityItem();
                if (!(stack.getItem() instanceof ItemFood) || meatOnly && !isMeat(stack)) continue;
                double distance = mob.getDistanceSqToEntity(item);
                if (distance < best) {
                    best = distance;
                    food = item;
                }
            }
            return food != null;
        }

        static boolean isMeat(ItemStack stack) {
            Item item = stack.getItem();
            return item instanceof ItemFood && ((ItemFood) item).isWolfsFavoriteMeat() || item == Items.fish
                || item == Items.cooked_fished;
        }

        @Override
        public void start() {
            ticks = 0;
            navigation().moveTo(food.posX, food.posY, food.posZ, 1);
        }

        @Override
        public boolean canContinueToUse() {
            return food != null && food.isEntityAlive() && mob.canMove() && ticks < 200;
        }

        @Override
        public void tick() {
            if (food == null || !food.isEntityAlive()) return;
            ticks++;
            double dx = mob.posX - food.posX, dz = mob.posZ - food.posZ;
            if (dx * dx + dz * dz < 2.25D) {
                ItemStack stack = food.getEntityItem();
                mob.addHunger(Math.max(((ItemFood) stack.getItem()).func_150905_g(stack) * 10, 10));
                if (--stack.stackSize <= 0) food.setDead();
                else food.setEntityItemStack(stack);
                mob.playSound("random.eat", 1, 1);
                if (mob.eatAnimation() != null) AnimationHandler.INSTANCE.sendAnimationMessage(mob, mob.eatAnimation());
                food = null;
                return;
            }
            if (ticks % 10 == 0) navigation().moveTo(food.posX, food.posY, food.posZ, 1);
        }

        @Override
        public void stop() {
            food = null;
            navigation().stop();
        }
    }

    /**
     * {@code GrazeGoal}: a hungry adult eats the tall grass or grass in front of it, turning grass to dirt when mob
     * griefing allows it. Very hungry, it walks to grass it saw nearby.
     */
    public static class Graze<E extends EntityUntamed> extends ModernGoal<E> {

        private final int chance;
        private int x, y, z, timer;

        public Graze(String path, NavProfile nav, int chance) {
            super(path, nav);
            this.chance = chance;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            if (!mob.canMove() || mob.isChild()
                || mob.getHunger() > 100
                || mob.getAttackTarget() != null
                || random().nextInt(chance) != 0) return false;
            float yaw = (mob.rotationYaw + 90) * (float) Math.PI / 180F;
            x = MathHelper.floor_double(mob.posX + MathHelper.cos(yaw) * 1.2D);
            y = MathHelper.floor_double(mob.boundingBox.minY);
            z = MathHelper.floor_double(mob.posZ + MathHelper.sin(yaw) * 1.2D);
            if (grazeable(x, y, z)) return true;
            if (mob.getHunger() < 40) {
                for (int i = 0; i < 10; i++) {
                    int cx = x + random().nextInt(12) - 6, cy = y + random().nextInt(4) - 2,
                        cz = z + random().nextInt(12) - 6;
                    if (grazeable(cx, cy, cz)) {
                        navigation().moveTo(cx + 0.5D, cy, cz + 0.5D, 1);
                        break;
                    }
                }
            }
            return false;
        }

        private boolean grazeable(int bx, int by, int bz) {
            return isTallGrass(mob.worldObj.getBlock(bx, by, bz))
                || mob.worldObj.getBlock(bx, by - 1, bz) == Blocks.grass;
        }

        private static boolean isTallGrass(Block block) {
            return block == Blocks.tallgrass;
        }

        @Override
        public void start() {
            timer = 40;
            navigation().stop();
            if (mob.eatAnimation() != null) AnimationHandler.INSTANCE.sendAnimationMessage(mob, mob.eatAnimation());
        }

        @Override
        public boolean canContinueToUse() {
            return timer > 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            timer = Math.max(0, timer - 1);
            if (timer != 4) return;
            if (isTallGrass(mob.worldObj.getBlock(x, y, z))) {
                if (UWConfig.grazerGriefing) BlockEdits.breakBlock(mob, x, y, z, false);
            } else if (mob.worldObj.getBlock(x, y - 1, z) == Blocks.grass) {
                mob.worldObj.playAuxSFX(2001, x, y - 1, z, Block.getIdFromBlock(Blocks.grass));
                if (UWConfig.grazerGriefing && BlockEdits.mayBreak(mob, x, y - 1, z))
                    mob.worldObj.setBlock(x, y - 1, z, Blocks.dirt, 0, 2);
            } else return;
            mob.addHunger(16);
            mob.eatGrassBonus();
        }

        @Override
        public void stop() {
            timer = 0;
        }
    }

    /**
     * {@code SmartHurtByTargetGoal}: targets what hurt it; a young one also calls its kind within follow range,
     * unless {@code callsKin} is off, as for the camel, which uses vanilla's goal.
     */
    public static class HurtBy<E extends EntityUntamed> extends TargetGoals.HurtBy<E> {

        private final boolean callsKin;

        public HurtBy(String path, NavProfile nav, boolean alertOthers) {
            this(path, nav, alertOthers, true);
        }

        public HurtBy(String path, NavProfile nav, boolean alertOthers, boolean callsKin) {
            super(path, nav, alertOthers);
            this.callsKin = callsKin;
        }

        @Override
        public void start() {
            mob.wake(300);
            if (callsKin && mob.isChild()) alertOthers();
            super.start();
        }
    }

    /** {@code FollowParentGoal}: a young one, awake and up, follows the nearest adult of its own species. */
    public static class FollowParent<E extends EntityUntamed> extends FollowParentGoal<E> {

        public FollowParent(String path, NavProfile nav, double speed) {
            super(path, nav, speed);
        }

        @Override
        public boolean canUse() {
            return mob.canMove() && super.canUse();
        }

        @Override
        protected EntityAnimal nearestAdult() {
            EntityAnimal found = null;
            double best = Double.MAX_VALUE;
            for (Object o : mob.worldObj.getEntitiesWithinAABB(mob.getClass(), mob.boundingBox.expand(8, 4, 8))) {
                EntityUntamed other = (EntityUntamed) o;
                if (other.getGrowingAge() < 0 || other.getVariant() != mob.getVariant()) continue;
                double distance = mob.getDistanceSqToEntity(other);
                if (distance <= best) {
                    best = distance;
                    found = other;
                }
            }
            return found;
        }
    }

}
