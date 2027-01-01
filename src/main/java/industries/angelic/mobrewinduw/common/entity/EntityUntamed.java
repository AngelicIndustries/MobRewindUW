/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;

import industries.angelic.mobrewinduw.SpawnRules;
import industries.angelic.mobrewinduw.config.UWConfig;

/**
 * What Untamed Wilds' {@code ComplexMob} and {@code ComplexMobTerrestrial} give every mob: a species with its own
 * size, stats and skins, a gender, sleep in the hours its species rests, hunger, and a rank (its "eco level") that
 * decides what it hunts and what it runs from.
 */
public abstract class EntityUntamed extends EntityAnimal implements IAnimatedEntity {

    private static final int VARIANT = 16, SKIN = 17, SIZE = 18, FLAGS = 19;
    private static final int FEMALE = 1, SLEEPING = 2, SITTING = 4, ANGRY = 8;
    /** What the sit and sleep poses take to blend in, in ticks. */
    public static final int POSE_TICKS = 40;
    /** One point short of what breeding asks. */
    private static final int START_HUNGER = 79, MAX_HUNGER = 200;
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

    /** Client and server: how far into the sit and sleep poses it is, 0 to {@link #POSE_TICKS}. */
    public int sitProgress, sleepProgress;
    private static final int SWIM_TICKS = 6;
    private int previousSwimTicks, swimTicks;
    /** Negative keeps it awake for that many ticks, positive asleep. */
    public int forceSleep;
    /** Ticks until it may hunt again. */
    public int huntingCooldown;
    private int hunger = START_HUNGER;
    private int nextHunger;
    private Animation animation = NO_ANIMATION;
    private int animationTick;
    private final float baseWidth, baseHeight;
    private float sizedFor;
    /** Adults of its species within 16 blocks, itself included, up to its species' group; for herd animals only. */
    private int herdSize = 1;
    private int nextHerdCount;
    /** Set while one of our spawn eggs spawns a mob, which may go anywhere; other spawns keep to the overworld. */
    public static boolean spawningFromEgg;

    protected EntityUntamed(World world, float width, float height) {
        super(world);
        baseWidth = width;
        baseHeight = height;
        setSize(width, height);
        nextHunger = 1000 + rand.nextInt(1000);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(VARIANT, (byte) 0);
        dataWatcher.addObject(SKIN, (byte) 0);
        dataWatcher.addObject(SIZE, 1F);
        dataWatcher.addObject(FLAGS, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
    }

    /** Its species, indexed by variant. */
    public abstract Species[] allSpecies();

    /** Its folder under Untamed Wilds' {@code textures/entity}. */
    protected abstract String textureFolder();

    /** A newborn of its kind. */
    protected abstract EntityUntamed newborn();

    /** Its kind's spawn egg, with a damage value per species. */
    protected abstract Item spawnEgg();

    /** It lives in herds or prides that make each member bolder, as Untamed Wilds' big cats and camels. */
    protected boolean herds() {
        return false;
    }

    /** How much hunger it loses every 1000 ticks. */
    protected abstract int hungerLoss();

    /** How hard its hits knock back, as modern's attack knockback. */
    protected abstract float attackKnockback();

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    // Species, skin, size and gender

    public int getVariant() {
        return dataWatcher.getWatchableObjectByte(VARIANT);
    }

    public void setVariant(int variant) {
        dataWatcher.updateObject(VARIANT, (byte) variant);
    }

    public Species getSpecies() {
        Species[] all = allSpecies();
        return all[MathHelper.clamp_int(getVariant(), 0, all.length - 1)];
    }

    /** Its species' name, as entity.mobrewinduw.KIND.SPECIES.name, unless it has a name tag or a single species. */
    @Override
    public String getCommandSenderName() {
        if (hasCustomNameTag()) return getCustomNameTag();
        String kind = EntityList.getEntityString(this);
        if (kind != null) {
            String key = "entity." + kind + "." + getSpecies().name + ".name";
            if (StatCollector.canTranslate(key)) return StatCollector.translateToLocal(key);
        }
        return super.getCommandSenderName();
    }

    public int getSkin() {
        return dataWatcher.getWatchableObjectByte(SKIN);
    }

    public void setSkin(int skin) {
        dataWatcher.updateObject(SKIN, (byte) skin);
    }

    /** Its size against the model's: the species' scale with a little spread. */
    public float getMobSize() {
        return dataWatcher.getWatchableObjectFloat(SIZE);
    }

    public void setMobSize(float size) {
        dataWatcher.updateObject(SIZE, size);
        // Apply the saved dimensions before the first update. Later, vanilla treats a
        // restored adult as a growing animal and moves it northwest on every reload.
        applySize(size);
    }

    private void applySize(float size) {
        if (size == sizedFor) return;
        sizedFor = size;
        setSize(baseWidth * size, baseHeight * size);
        setScaleForAge(isChild());
        // Entity.setSize holds the minimum corner fixed. Center the new box on the mob.
        setPosition(posX, posY, posZ);
    }

    public boolean isMale() {
        return !watchedFlag(FEMALE);
    }

    public void setMale(boolean male) {
        setWatchedFlag(FEMALE, !male);
    }

    public boolean isSleeping() {
        return watchedFlag(SLEEPING);
    }

    public void setSleeping(boolean sleeping) {
        setWatchedFlag(SLEEPING, sleeping);
    }

    public boolean isSitting() {
        return watchedFlag(SITTING);
    }

    public void setSitting(boolean sitting) {
        setWatchedFlag(SITTING, sitting);
    }

    public boolean isAngry() {
        return watchedFlag(ANGRY);
    }

    private boolean watchedFlag(int bit) {
        return (dataWatcher.getWatchableObjectByte(FLAGS) & bit) != 0;
    }

    private void setWatchedFlag(int bit, boolean on) {
        byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
        byte next = (byte) (on ? flags | bit : flags & ~bit);
        if (next != flags) dataWatcher.updateObject(FLAGS, next);
    }

    /** Sets its species and everything that comes with one: gender, size, skin and stats. */
    public void becomeSpecies(int variant) {
        setVariant(variant);
        setMale(rand.nextBoolean());
        Species species = getSpecies();
        setMobSize(species.scale + (float) rand.nextGaussian() * 0.1F);
        boolean rare = species.rareSkins > 0 && rand.nextFloat() < UWConfig.rareSkinChance;
        setSkin(rare ? 100 + rand.nextInt(species.rareSkins) : rand.nextInt(species.commonSkins));
        updateAttributes();
    }

    /** Its stats from its species. */
    protected void updateAttributes() {
        Species species = getSpecies();
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(species.attack);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(species.health);
        setHealth(getMaxHealth());
    }

    /** Whether its species has a pose or model flag, see the subclasses. */
    public boolean has(int flag) {
        return getSpecies().has(flag);
    }

    /** Male and female look different in this species. */
    protected boolean dimorphic() {
        return false;
    }

    /** The texture Untamed Wilds gives its species, skin and, where they differ, gender. */
    public ResourceLocation getTexture() {
        Species species = getSpecies();
        int skin = getSkin();
        boolean rare = skin >= 100 && species.rareSkins > 0;
        int index = rare ? Math.min(skin - 100, species.rareSkins - 1) : Math.min(skin, species.commonSkins - 1);
        StringBuilder path = new StringBuilder("textures/entity/").append(textureFolder())
            .append('/')
            .append(species.name);
        if (rare) path.append('_')
            .append(index + 1)
            .append('r');
        else if (species.commonSkins > 1) path.append('_')
            .append(index + 1);
        if (dimorphic()) path.append(isMale() ? "_male" : "_female");
        String key = path.toString();
        ResourceLocation texture = TEXTURES.get(key);
        if (texture == null) {
            texture = new ResourceLocation("untamedwilds", key + ".png");
            TEXTURES.put(key, texture);
        }
        return texture;
    }

    // Spawning

    /** What a group spawned together shares: one species. */
    private static final class Group implements IEntityLivingData {

        final int variant;
        int members;

        Group(int variant) {
            this.variant = variant;
        }
    }

    /** Whether natural spawns may happen in this world: the overworld unless the config says otherwise. */
    protected boolean spawnsHere() {
        int dimension = worldObj.provider.dimensionId;
        for (int allowed : UWConfig.spawnDimensions) if (allowed == dimension) return true;
        return false;
    }

    /**
     * Vanilla's animal rule, on the biome's own ground instead of only grass, so deserts and mesas refill as grassland
     * does: its top or filler block or grass below, light above 8, and room.
     */
    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        if (!spawnsHere()) return false;
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        net.minecraft.block.Block below = worldObj.getBlock(x, y - 1, z);
        BiomeGenBase biome = worldObj.getBiomeGenForCoords(x, z);
        boolean ground = below == net.minecraft.init.Blocks.grass || below == biome.topBlock
            || below == biome.fillerBlock;
        return ground && worldObj.getFullBlockLightValue(x, y, z) > 8 && hasRoom();
    }

    /** No other mob, block or liquid where it would stand. */
    protected boolean hasRoom() {
        return worldObj.checkNoEntityCollision(boundingBox) && worldObj.getCollidingBoundingBoxes(this, boundingBox)
            .isEmpty() && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        // World generation spawns without asking getCanSpawnHere, in any dimension whose generator spawns animals.
        if (!spawningFromEgg && !worldObj.isRemote && SpawnRules.builtin(getClass()) && !spawnsHere()) setDead();
        Group group = data instanceof Group && ((Group) data).variant < allSpecies().length ? (Group) data : null;
        if (group == null) group = new Group(pickSpecies());
        becomeSpecies(group.variant);
        // A group larger than the species' is cut down, as Untamed Wilds spawns only that many.
        if (++group.members > getSpecies().group && !worldObj.isRemote) setDead();
        return group;
    }

    /** A species that lives in this biome, weighted by rarity; any but the never-spawning ones elsewhere. */
    protected int pickSpecies() {
        BiomeGenBase biome = worldObj
            .getBiomeGenForCoords(MathHelper.floor_double(posX), MathHelper.floor_double(posZ));
        return SpeciesPicker.pick(allSpecies(), biome, rand);
    }

    // Sleep and activity

    /** Whether its species is awake now. */
    public boolean isActive() {
        if (!UWConfig.sleepBehaviour) return true;
        return getSpecies().activity.isActive(worldObj.getWorldTime(), ticksExisted);
    }

    /** Neither sitting nor asleep nor ridden. */
    public boolean canMove() {
        return !isSitting() && !isSleeping() && riddenByEntity == null;
    }

    /** It sleeps in water as well as on land. */
    public boolean sleepsInWater() {
        return false;
    }

    /** Wakes it and keeps it awake for a while. */
    public void wake(int awake) {
        if (isSleeping() && forceSleep <= 0) {
            setSleeping(false);
            forceSleep = -awake;
        }
        setSitting(false);
    }

    // Hunger

    public int getHunger() {
        return hunger;
    }

    public boolean isStarving() {
        return hunger <= 0;
    }

    public void addHunger(int change) {
        hunger = MathHelper.clamp_int(hunger + change, 0, MAX_HUNGER);
    }

    // Rank

    /** Untamed Wilds' eco level: how dangerous a creature is, from its health and its attack. */
    public static int ecoLevel(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) return (int) (4 + entity.getHealth() / 6);
        IAttributeInstance attack = entity.getEntityAttribute(SharedMonsterAttributes.attackDamage);
        double damage = Math.max(attack != null ? attack.getAttributeValue() : 1, 4);
        int level = (int) (Math.sqrt(entity.getHealth() * damage) / 2.5F);
        // A herd member counts its herd, as Untamed Wilds' does.
        if (entity instanceof EntityUntamed && ((EntityUntamed) entity).herds())
            level += ((EntityUntamed) entity).herdSize;
        return level;
    }

    /** Counts its herd every two seconds. */
    private void countHerd() {
        if (ticksExisted < nextHerdCount) return;
        nextHerdCount = ticksExisted + 40 + rand.nextInt(5);
        int count = 0;
        int most = Math.max(getSpecies().group, 1);
        for (Object o : worldObj.getEntitiesWithinAABB(getClass(), boundingBox.expand(16, 4, 16))) {
            EntityUntamed other = (EntityUntamed) o;
            if (!other.isChild() && other.getVariant() == getVariant() && ++count >= most) break;
        }
        herdSize = Math.max(count, 1);
    }

    // Ticking

    @Override
    public void onLivingUpdate() {
        AnimationHandler.INSTANCE.updateAnimations(this);
        if (!worldObj.isRemote) {
            if (animation != NO_ANIMATION) animationEvent(animation, animationTick);
            if (forceSleep > 0) forceSleep--;
            else if (forceSleep < 0) forceSleep++;
            if (huntingCooldown > 0) huntingCooldown--;
            if (forceSleep > 0 && !isSleeping()) setSleeping(true);
            if (isSleeping() && (getAttackTarget() != null || isInWater() && !sleepsInWater())) wake(300);
            if (isSitting() && (getAttackTarget() != null || isInWater())) setSitting(false);
            if (ticksExisted >= nextHunger) {
                nextHunger = ticksExisted + 1000;
                addHunger(-hungerLoss());
                if (!isStarving()) heal(hungerHeal());
            }
            setWatchedFlag(ANGRY, getAttackTarget() != null);
            if (herds()) countHerd();
            // Whatever moves it gets it up, as any path did in the original.
            if (isSitting() && !isNotMoving()) setSitting(false);
            if (animation == NO_ANIMATION && getAttackTarget() == null && !isSleeping()) idle(rand.nextInt(3000));
        }
        if (isSitting() ? sitProgress < POSE_TICKS : sitProgress > 0) sitProgress += isSitting() ? 1 : -1;
        if (isSleeping() ? sleepProgress < POSE_TICKS : sleepProgress > 0) sleepProgress += isSleeping() ? 1 : -1;
        // Client size changes arrive through the data watcher rather than setMobSize.
        applySize(getMobSize());
        super.onLivingUpdate();
        if (worldObj.isRemote) {
            previousSwimTicks = swimTicks;
            if (!onGround && (isInWater() || swimTicks > 0 && feetInWater())) {
                swimTicks = Math.min(swimTicks + 1, SWIM_TICKS);
            } else if (swimTicks > 0) {
                swimTicks--;
            }
        }
    }

    // Vanilla checks 0.4 blocks above the feet. Keep paddling when just the paws dip below the surface.
    private boolean feetInWater() {
        return worldObj
            .getBlock(
                MathHelper.floor_double(posX),
                MathHelper.floor_double(boundingBox.minY),
                MathHelper.floor_double(posZ))
            .getMaterial() == Material.water;
    }

    /** Interpolated weight of the swimming pose, independent of the number of render passes. */
    public float swimAmount(float ageInTicks) {
        float partial = MathHelper.clamp_float(ageInTicks - ticksExisted, 0F, 1F);
        return (previousSwimTicks + (swimTicks - previousSwimTicks) * partial) / SWIM_TICKS;
    }

    /** On the server, each tick of an animation: for its sounds and effects. */
    protected void animationEvent(Animation animation, int tick) {}

    /** What it heals when its hunger ticks down and it isn't starving. */
    protected float hungerHeal() {
        return 2;
    }

    /**
     * Its idle acts, rolled each tick from 0 to 2999 while it has nothing better to do: sitting down, standing up
     * and the like. By default it sits now and then and gets up again.
     */
    protected void idle(int roll) {
        if (roll == 0 && !isInWater() && isNotMoving() && canMove() && isActive()) setSitting(true);
        else if (roll == 1 && isSitting()) setSitting(false);
        else if (roll > 2980 && !isInWater() && !isChild() && !isSitting() && talkAnimation() != null) {
            AnimationHandler.INSTANCE.sendAnimationMessage(this, talkAnimation());
            playLivingSound();
        }
    }

    /** Its "talk" animation, played with its call; null for none. */
    protected Animation talkAnimation() {
        return null;
    }

    /** It has come to rest; for the server, which hasn't moved it yet this tick. */
    public boolean isNotMoving() {
        return motionX * motionX + motionZ * motionZ < 1.0E-4;
    }

    /** As in ComplexMob, use horizontal velocity. Tracker corrections can turn a walk into a run for a tick. */
    public double getCurrentSpeed() {
        return Math.sqrt(motionX * motionX + motionZ * motionZ);
    }

    /** Its eyes are open: not asleep, not dying, not hurt and not blinking. */
    public boolean shouldRenderEyes() {
        return !isSleeping() && deathTime == 0 && hurtTime == 0 && ticksExisted % 60 <= 53;
    }

    // Fighting

    @Override
    public boolean attackEntityAsMob(Entity target) {
        float damage = (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
        if (!target.attackEntityFrom(DamageSource.causeMobDamage(this), damage)) return false;
        float knockback = attackKnockback();
        if (knockback > 0 && target instanceof EntityLivingBase) {
            float yaw = rotationYaw * (float) Math.PI / 180F;
            target.addVelocity(-MathHelper.sin(yaw) * knockback * 0.5F, 0.1D, MathHelper.cos(yaw) * knockback * 0.5F);
        }
        if (animation == NO_ANIMATION && !isChild()) {
            Animation attack = attackAnimation(target);
            if (attack != null) AnimationHandler.INSTANCE.sendAnimationMessage(this, attack);
        }
        return true;
    }

    /** The animation of a hit on this target; null for none. */
    protected Animation attackAnimation(Entity target) {
        return null;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable()) return false;
        if (!worldObj.isRemote) wake(4000);
        return super.attackEntityFrom(source, amount);
    }

    /** Wild animals can't be put on a lead; the original allowed it only for tamed ones. */
    @Override
    public boolean allowLeashing() {
        return false;
    }

    /** By its rank, as Untamed Wilds: half its eco level, up to twice that. */
    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        int xp = Math.max(ecoLevel(this) / 2, 1);
        return xp + rand.nextInt(xp);
    }

    @Override
    public ItemStack getPickedResult(net.minecraft.util.MovingObjectPosition target) {
        return new ItemStack(spawnEgg(), 1, allSpecies().length > 1 ? getVariant() : 0);
    }

    // Breeding

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return getSpecies().isFood(stack);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.inventory.getCurrentItem();
        boolean food = !isChild() && isBreedingItem(held) && getGrowingAge() == 0 && !isInLove();
        boolean result = super.interact(player);
        if (food && result && !worldObj.isRemote && eatAnimation() != null) {
            AnimationHandler.INSTANCE.sendAnimationMessage(this, eatAnimation());
            playSound("random.eat", 1, 1);
        }
        return result;
    }

    /** Its eating animation; null for none. */
    public Animation eatAnimation() {
        return null;
    }

    /** Only with its own species, and of the other gender. */
    @Override
    public boolean canMateWith(EntityAnimal other) {
        return super.canMateWith(other) && ((EntityUntamed) other).getVariant() == getVariant()
            && ((EntityUntamed) other).isMale() != isMale();
    }

    @Override
    public EntityAgeable createChild(EntityAgeable mate) {
        EntityUntamed child = newborn();
        child.becomeSpecies(getVariant());
        return child;
    }

    // Drops

    /** Drops {@code min} to {@code max} of an item, plus up to {@code looting} more. */
    protected void drop(Item item, int meta, int min, int max, int looting) {
        int count = min + rand.nextInt(max - min + 1) + (looting > 0 ? rand.nextInt(looting + 1) : 0);
        if (count > 0) entityDropItem(new ItemStack(item, count, meta), 0);
    }

    // Animations

    @Override
    public int getAnimationTick() {
        return animationTick;
    }

    @Override
    public void setAnimationTick(int tick) {
        animationTick = tick;
    }

    @Override
    public Animation getAnimation() {
        return animation;
    }

    @Override
    public void setAnimation(Animation animation) {
        this.animation = animation;
    }

    // Saving

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Variant", getVariant());
        tag.setInteger("Skin", getSkin());
        tag.setFloat("Size", getMobSize());
        tag.setInteger("Gender", isMale() ? 0 : 1);
        tag.setBoolean("Sleeping", isSleeping());
        tag.setInteger("SleepingTicks", forceSleep);
        tag.setBoolean("Sitting", isSitting());
        tag.setInteger("Hunger", hunger);
        tag.setInteger("HuntingCooldown", huntingCooldown);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setVariant(tag.getInteger("Variant"));
        setSkin(tag.getInteger("Skin"));
        setMobSize(tag.hasKey("Size") ? tag.getFloat("Size") : getSpecies().scale);
        setMale(tag.getInteger("Gender") == 0);
        setSleeping(tag.getBoolean("Sleeping"));
        forceSleep = tag.getInteger("SleepingTicks");
        setSitting(tag.getBoolean("Sitting"));
        hunger = tag.hasKey("Hunger") ? tag.getInteger("Hunger") : START_HUNGER;
        huntingCooldown = tag.getInteger("HuntingCooldown");
    }
}
