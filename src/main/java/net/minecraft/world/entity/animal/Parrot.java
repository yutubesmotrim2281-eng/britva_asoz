package net.minecraft.world.entity.animal;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowMobGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LandOnOwnersShoulderGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Parrot extends ShoulderRidingEntity implements VariantHolder<Parrot.Variant>, FlyingAnimal {
   private static final EntityDataAccessor<Integer> DATA_VARIANT_ID = SynchedEntityData.defineId(Parrot.class, EntityDataSerializers.INT);
   private static final Predicate<Mob> NOT_PARROT_PREDICATE = new Predicate<Mob>() {
      public boolean test(@Nullable Mob var1) {
         return var1 != null && Parrot.MOB_SOUND_MAP.containsKey(var1.getType());
      }
   };
   static final Map<EntityType<?>, SoundEvent> MOB_SOUND_MAP = Util.make(Maps.newHashMap(), arg0_m82f87462fd5e1dcc -> {
      arg0_m82f87462fd5e1dcc.put(EntityType.BLAZE, SoundEvents.PARROT_IMITATE_BLAZE);
      arg0_m82f87462fd5e1dcc.put(EntityType.BOGGED, SoundEvents.PARROT_IMITATE_BOGGED);
      arg0_m82f87462fd5e1dcc.put(EntityType.BREEZE, SoundEvents.PARROT_IMITATE_BREEZE);
      arg0_m82f87462fd5e1dcc.put(EntityType.CAVE_SPIDER, SoundEvents.PARROT_IMITATE_SPIDER);
      arg0_m82f87462fd5e1dcc.put(EntityType.CREAKING, SoundEvents.PARROT_IMITATE_CREAKING);
      arg0_m82f87462fd5e1dcc.put(EntityType.CREEPER, SoundEvents.PARROT_IMITATE_CREEPER);
      arg0_m82f87462fd5e1dcc.put(EntityType.DROWNED, SoundEvents.PARROT_IMITATE_DROWNED);
      arg0_m82f87462fd5e1dcc.put(EntityType.ELDER_GUARDIAN, SoundEvents.PARROT_IMITATE_ELDER_GUARDIAN);
      arg0_m82f87462fd5e1dcc.put(EntityType.ENDER_DRAGON, SoundEvents.PARROT_IMITATE_ENDER_DRAGON);
      arg0_m82f87462fd5e1dcc.put(EntityType.ENDERMITE, SoundEvents.PARROT_IMITATE_ENDERMITE);
      arg0_m82f87462fd5e1dcc.put(EntityType.EVOKER, SoundEvents.PARROT_IMITATE_EVOKER);
      arg0_m82f87462fd5e1dcc.put(EntityType.GHAST, SoundEvents.PARROT_IMITATE_GHAST);
      arg0_m82f87462fd5e1dcc.put(EntityType.GUARDIAN, SoundEvents.PARROT_IMITATE_GUARDIAN);
      arg0_m82f87462fd5e1dcc.put(EntityType.HOGLIN, SoundEvents.PARROT_IMITATE_HOGLIN);
      arg0_m82f87462fd5e1dcc.put(EntityType.HUSK, SoundEvents.PARROT_IMITATE_HUSK);
      arg0_m82f87462fd5e1dcc.put(EntityType.ILLUSIONER, SoundEvents.PARROT_IMITATE_ILLUSIONER);
      arg0_m82f87462fd5e1dcc.put(EntityType.MAGMA_CUBE, SoundEvents.PARROT_IMITATE_MAGMA_CUBE);
      arg0_m82f87462fd5e1dcc.put(EntityType.PHANTOM, SoundEvents.PARROT_IMITATE_PHANTOM);
      arg0_m82f87462fd5e1dcc.put(EntityType.PIGLIN, SoundEvents.PARROT_IMITATE_PIGLIN);
      arg0_m82f87462fd5e1dcc.put(EntityType.PIGLIN_BRUTE, SoundEvents.PARROT_IMITATE_PIGLIN_BRUTE);
      arg0_m82f87462fd5e1dcc.put(EntityType.PILLAGER, SoundEvents.PARROT_IMITATE_PILLAGER);
      arg0_m82f87462fd5e1dcc.put(EntityType.RAVAGER, SoundEvents.PARROT_IMITATE_RAVAGER);
      arg0_m82f87462fd5e1dcc.put(EntityType.SHULKER, SoundEvents.PARROT_IMITATE_SHULKER);
      arg0_m82f87462fd5e1dcc.put(EntityType.SILVERFISH, SoundEvents.PARROT_IMITATE_SILVERFISH);
      arg0_m82f87462fd5e1dcc.put(EntityType.SKELETON, SoundEvents.PARROT_IMITATE_SKELETON);
      arg0_m82f87462fd5e1dcc.put(EntityType.SLIME, SoundEvents.PARROT_IMITATE_SLIME);
      arg0_m82f87462fd5e1dcc.put(EntityType.SPIDER, SoundEvents.PARROT_IMITATE_SPIDER);
      arg0_m82f87462fd5e1dcc.put(EntityType.STRAY, SoundEvents.PARROT_IMITATE_STRAY);
      arg0_m82f87462fd5e1dcc.put(EntityType.VEX, SoundEvents.PARROT_IMITATE_VEX);
      arg0_m82f87462fd5e1dcc.put(EntityType.VINDICATOR, SoundEvents.PARROT_IMITATE_VINDICATOR);
      arg0_m82f87462fd5e1dcc.put(EntityType.WARDEN, SoundEvents.PARROT_IMITATE_WARDEN);
      arg0_m82f87462fd5e1dcc.put(EntityType.WITCH, SoundEvents.PARROT_IMITATE_WITCH);
      arg0_m82f87462fd5e1dcc.put(EntityType.WITHER, SoundEvents.PARROT_IMITATE_WITHER);
      arg0_m82f87462fd5e1dcc.put(EntityType.WITHER_SKELETON, SoundEvents.PARROT_IMITATE_WITHER_SKELETON);
      arg0_m82f87462fd5e1dcc.put(EntityType.ZOGLIN, SoundEvents.PARROT_IMITATE_ZOGLIN);
      arg0_m82f87462fd5e1dcc.put(EntityType.ZOMBIE, SoundEvents.PARROT_IMITATE_ZOMBIE);
      arg0_m82f87462fd5e1dcc.put(EntityType.ZOMBIE_VILLAGER, SoundEvents.PARROT_IMITATE_ZOMBIE_VILLAGER);
   });
   public float flap;
   public float flapSpeed;
   public float oFlapSpeed;
   public float oFlap;
   private float flapping = 1.0F;
   private float nextFlap = 1.0F;
   private boolean partyParrot;
   @Nullable
   private BlockPos jukebox;

   @Override
   protected boolean canFlyToOwner() {
      return true;
   }

   @Override
   protected void doPush(Entity arg0_m0d55716d7c87f39b) {
      if (!(arg0_m0d55716d7c87f39b instanceof Player)) {
         super.doPush(arg0_m0d55716d7c87f39b);
      }
   }

   public static boolean checkParrotSpawnRules(
      EntityType<Parrot> arg0_m26828a63488b74fa,
      LevelAccessor arg1_m26828a63488b74fa,
      EntitySpawnReason arg2_m26828a63488b74fa,
      BlockPos arg3_m26828a63488b74fa,
      RandomSource arg4_m26828a63488b74fa
   ) {
      return arg1_m26828a63488b74fa.getBlockState(arg3_m26828a63488b74fa.below()).is(BlockTags.PARROTS_SPAWNABLE_ON)
         && isBrightEnoughToSpawn(arg1_m26828a63488b74fa, arg3_m26828a63488b74fa);
   }

   public boolean isPartyParrot() {
      return this.partyParrot;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_me620daf109dda536) {
      super.readAdditionalSaveData(arg0_me620daf109dda536);
      this.setVariant(Parrot.Variant.byId(arg0_me620daf109dda536.getInt("Variant")));
   }

   public static boolean imitateNearbyMobs(Level arg0_m260a67adbfb305d7, Entity arg1_m260a67adbfb305d7) {
      if (arg1_m260a67adbfb305d7.isAlive() && !arg1_m260a67adbfb305d7.isSilent() && arg0_m260a67adbfb305d7.random.nextInt(2) == 0) {
         List<Mob> local2_1_m260a67adbfb305d7 = arg0_m260a67adbfb305d7.getEntitiesOfClass(
            Mob.class, arg1_m260a67adbfb305d7.getBoundingBox().inflate(20.0), NOT_PARROT_PREDICATE
         );
         if (!local2_1_m260a67adbfb305d7.isEmpty()) {
            Mob local3_2_m260a67adbfb305d7 = local2_1_m260a67adbfb305d7.get(arg0_m260a67adbfb305d7.random.nextInt(local2_1_m260a67adbfb305d7.size()));
            if (!local3_2_m260a67adbfb305d7.isSilent()) {
               SoundEvent local4_3_m260a67adbfb305d7 = getImitatedSound(local3_2_m260a67adbfb305d7.getType());
               arg0_m260a67adbfb305d7.playSound(
                  null,
                  arg1_m260a67adbfb305d7.getX(),
                  arg1_m260a67adbfb305d7.getY(),
                  arg1_m260a67adbfb305d7.getZ(),
                  local4_3_m260a67adbfb305d7,
                  arg1_m260a67adbfb305d7.getSoundSource(),
                  0.7F,
                  getPitch(arg0_m260a67adbfb305d7.random)
               );
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static SoundEvent getImitatedSound(EntityType<?> arg0_mb57ac62f1975d127) {
      return MOB_SOUND_MAP.getOrDefault(arg0_mb57ac62f1975d127, SoundEvents.PARROT_AMBIENT);
   }

   @Override
   public boolean isFood(ItemStack arg0_md87b131b0598b475) {
      return false;
   }

   public void setVariant(Parrot.Variant arg0_m642c4e19d51bea5d) {
      this.entityData.set(DATA_VARIANT_ID, arg0_m642c4e19d51bea5d.id);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m66f29e84a8331f3e) {
      return SoundEvents.PARROT_HURT;
   }

   @Override
   protected void checkFallDamage(
      double arg0_mb2ba9253762d6046, boolean arg1_mb2ba9253762d6046, BlockState arg2_mb2ba9253762d6046, BlockPos arg3_mb2ba9253762d6046
   ) {
   }

   @Override
   protected boolean isFlapping() {
      return this.flyDist > this.nextFlap;
   }

   @Override
   public void setRecordPlayingNearby(BlockPos arg0_m7710f811a7d9c25c, boolean arg1_m7710f811a7d9c25c) {
      this.jukebox = arg0_m7710f811a7d9c25c;
      this.partyParrot = arg1_m7710f811a7d9c25c;
   }

   public static SoundEvent getAmbient(Level arg0_m4ced1368e1b19e41, RandomSource arg1_m4ced1368e1b19e41) {
      if (arg0_m4ced1368e1b19e41.getDifficulty() != Difficulty.PEACEFUL && arg1_m4ced1368e1b19e41.nextInt(1000) == 0) {
         List<EntityType<?>> local2_1_m4ced1368e1b19e41 = Lists.newArrayList(MOB_SOUND_MAP.keySet());
         return getImitatedSound(local2_1_m4ced1368e1b19e41.get(arg1_m4ced1368e1b19e41.nextInt(local2_1_m4ced1368e1b19e41.size())));
      } else {
         return SoundEvents.PARROT_AMBIENT;
      }
   }

   @Override
   protected void onFlap() {
      this.playSound(SoundEvents.PARROT_FLY, 0.15F, 1.0F);
      this.nextFlap = this.flyDist + this.flapSpeed / 2.0F;
   }

   @Nullable
   @Override
   public SoundEvent getAmbientSound() {
      return getAmbient(this.level(), this.level().random);
   }

   @Override
   public boolean isFlying() {
      return !this.onGround();
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m1186d9b85af019c9,
      DifficultyInstance arg1_m1186d9b85af019c9,
      EntitySpawnReason arg2_m1186d9b85af019c9,
      @Nullable SpawnGroupData arg3_m1186d9b85af019c9
   ) {
      this.setVariant(Util.getRandom(Parrot.Variant.values(), arg0_m1186d9b85af019c9.getRandom()));
      if (arg3_m1186d9b85af019c9 == null) {
         arg3_m1186d9b85af019c9 = new AgeableMob.AgeableMobGroupData(false);
      }

      return super.finalizeSpawn(arg0_m1186d9b85af019c9, arg1_m1186d9b85af019c9, arg2_m1186d9b85af019c9, arg3_m1186d9b85af019c9);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m5df5ce10fcd0b053, InteractionHand arg1_m5df5ce10fcd0b053) {
      ItemStack local3_1_m5df5ce10fcd0b053 = arg0_m5df5ce10fcd0b053.getItemInHand(arg1_m5df5ce10fcd0b053);
      if (!this.isTame() && local3_1_m5df5ce10fcd0b053.is(ItemTags.PARROT_FOOD)) {
         this.usePlayerItem(arg0_m5df5ce10fcd0b053, arg1_m5df5ce10fcd0b053, local3_1_m5df5ce10fcd0b053);
         if (!this.isSilent()) {
            this.level()
               .playSound(
                  null,
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  SoundEvents.PARROT_EAT,
                  this.getSoundSource(),
                  1.0F,
                  1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
               );
         }

         if (!this.level().isClientSide) {
            if (this.random.nextInt(10) == 0) {
               this.tame(arg0_m5df5ce10fcd0b053);
               this.level().broadcastEntityEvent(this, (byte)7);
            } else {
               this.level().broadcastEntityEvent(this, (byte)6);
            }
         }

         return InteractionResult.SUCCESS;
      } else if (!local3_1_m5df5ce10fcd0b053.is(ItemTags.PARROT_POISONOUS_FOOD)) {
         if (!this.isFlying() && this.isTame() && this.isOwnedBy(arg0_m5df5ce10fcd0b053)) {
            if (!this.level().isClientSide) {
               this.setOrderedToSit(!this.isOrderedToSit());
            }

            return InteractionResult.SUCCESS;
         } else {
            return super.mobInteract(arg0_m5df5ce10fcd0b053, arg1_m5df5ce10fcd0b053);
         }
      } else {
         this.usePlayerItem(arg0_m5df5ce10fcd0b053, arg1_m5df5ce10fcd0b053, local3_1_m5df5ce10fcd0b053);
         this.addEffect(new MobEffectInstance(MobEffects.POISON, 900));
         if (arg0_m5df5ce10fcd0b053.isCreative() || !this.isInvulnerable()) {
            this.hurt(this.damageSources().playerAttack(arg0_m5df5ce10fcd0b053), Float.MAX_VALUE);
         }

         return InteractionResult.SUCCESS;
      }
   }

   @Override
   public boolean canMate(Animal arg0_m4b3b4bb356890336) {
      return false;
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m038d54cdc1fea0b4) {
      FlyingPathNavigation local2_1_m038d54cdc1fea0b4 = new FlyingPathNavigation(this, arg0_m038d54cdc1fea0b4);
      local2_1_m038d54cdc1fea0b4.setCanOpenDoors(false);
      local2_1_m038d54cdc1fea0b4.setCanFloat(true);
      return local2_1_m038d54cdc1fea0b4;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mcf272f06fb5bbb0f, DamageSource arg1_mcf272f06fb5bbb0f, float arg2_mcf272f06fb5bbb0f) {
      if (this.isInvulnerableTo(arg0_mcf272f06fb5bbb0f, arg1_mcf272f06fb5bbb0f)) {
         return false;
      }

      this.setOrderedToSit(false);
      return super.hurtServer(arg0_mcf272f06fb5bbb0f, arg1_mcf272f06fb5bbb0f, arg2_mcf272f06fb5bbb0f);
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_m41b6cd60edb59dfc, AgeableMob arg1_m41b6cd60edb59dfc) {
      return null;
   }

   @Override
   public boolean isBaby() {
      return false;
   }

   @Override
   public boolean isPushable() {
      return true;
   }

   @Override
   protected void playStepSound(BlockPos arg0_m5c93d4421248eedf, BlockState arg1_m5c93d4421248eedf) {
      this.playSound(SoundEvents.PARROT_STEP, 0.15F, 1.0F);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m7d27f94201307d7c) {
      super.defineSynchedData(arg0_m7d27f94201307d7c);
      arg0_m7d27f94201307d7c.define(DATA_VARIANT_ID, 0);
   }

   public Parrot.Variant getVariant() {
      return Parrot.Variant.byId(this.entityData.get(DATA_VARIANT_ID));
   }

   public static float getPitch(RandomSource arg0_m3a577be17169f1dd) {
      return (arg0_m3a577be17169f1dd.nextFloat() - arg0_m3a577be17169f1dd.nextFloat()) * 0.2F + 1.0F;
   }

   @Override
   public float getVoicePitch() {
      return getPitch(this.random);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MAX_HEALTH, 6.0)
         .add(Attributes.FLYING_SPEED, 0.4F)
         .add(Attributes.MOVEMENT_SPEED, 0.2F)
         .add(Attributes.ATTACK_DAMAGE, 3.0);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mc45d4009e3af34ea) {
      super.addAdditionalSaveData(arg0_mc45d4009e3af34ea);
      arg0_mc45d4009e3af34ea.putInt("Variant", this.getVariant().id);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PARROT_DEATH;
   }

   @Override
   public void aiStep() {
      if (this.jukebox == null || !this.jukebox.closerToCenterThan(this.position(), 3.46) || !this.level().getBlockState(this.jukebox).is(Blocks.JUKEBOX)) {
         this.partyParrot = false;
         this.jukebox = null;
      }

      if (this.level().random.nextInt(400) == 0) {
         imitateNearbyMobs(this.level(), this);
      }

      super.aiStep();
      this.calculateFlapping();
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.5F * this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new TamableAnimal.TamableAnimalPanicGoal(1.25));
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
      this.goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.0, 5.0F, 1.0F));
      this.goalSelector.addGoal(2, new Parrot.ParrotWanderGoal(this, 1.0));
      this.goalSelector.addGoal(3, new LandOnOwnersShoulderGoal(this));
      this.goalSelector.addGoal(3, new FollowMobGoal(this, 1.0, 3.0F, 7.0F));
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.NEUTRAL;
   }

   public Parrot(EntityType<? extends Parrot> arg0_m1c241860958c8cbf, Level arg1_m1c241860958c8cbf) {
      super(arg0_m1c241860958c8cbf, arg1_m1c241860958c8cbf);
      this.moveControl = new FlyingMoveControl(this, 10, false);
      this.setPathfindingMalus(PathType.DANGER_FIRE, -1.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
      this.setPathfindingMalus(PathType.COCOA, -1.0F);
   }

   private void calculateFlapping() {
      this.oFlap = this.flap;
      this.oFlapSpeed = this.flapSpeed;
      this.flapSpeed = this.flapSpeed + (!this.onGround() && !this.isPassenger() ? 4 : -1) * 0.3F;
      this.flapSpeed = Mth.clamp(this.flapSpeed, 0.0F, 1.0F);
      if (!this.onGround() && this.flapping < 1.0F) {
         this.flapping = 1.0F;
      }

      this.flapping *= 0.9F;
      Vec3 local1_4_m4b363ca9c4d04259 = this.getDeltaMovement();
      if (!this.onGround() && local1_4_m4b363ca9c4d04259.y < 0.0) {
         this.setDeltaMovement(local1_4_m4b363ca9c4d04259.multiply(1.0, 0.6, 1.0));
      }

      this.flap = this.flap + this.flapping * 2.0F;
   }

   static class ParrotWanderGoal extends WaterAvoidingRandomFlyingGoal {
      public ParrotWanderGoal(PathfinderMob arg0_ma5232fa5bb6640c1, double arg1_ma5232fa5bb6640c1) {
         super(arg0_ma5232fa5bb6640c1, arg1_ma5232fa5bb6640c1);
      }

      @Nullable
      private Vec3 getTreePos() {
         BlockPos local1_1_m3a880f988f2ddb86 = this.mob.blockPosition();
         BlockPos.MutableBlockPos local2_2_m3a880f988f2ddb86 = new BlockPos.MutableBlockPos();
         BlockPos.MutableBlockPos local3_3_m3a880f988f2ddb86 = new BlockPos.MutableBlockPos();

         for (BlockPos local5_5_m3a880f988f2ddb86 : BlockPos.betweenClosed(
            Mth.floor(this.mob.getX() - 3.0),
            Mth.floor(this.mob.getY() - 6.0),
            Mth.floor(this.mob.getZ() - 3.0),
            Mth.floor(this.mob.getX() + 3.0),
            Mth.floor(this.mob.getY() + 6.0),
            Mth.floor(this.mob.getZ() + 3.0)
         )) {
            if (!local1_1_m3a880f988f2ddb86.equals(local5_5_m3a880f988f2ddb86)) {
               BlockState local6_6_m3a880f988f2ddb86 = this.mob
                  .level()
                  .getBlockState(local3_3_m3a880f988f2ddb86.setWithOffset(local5_5_m3a880f988f2ddb86, Direction.DOWN));
               boolean local7_10_m3a880f988f2ddb86 = local6_6_m3a880f988f2ddb86.getBlock() instanceof LeavesBlock
                  || local6_6_m3a880f988f2ddb86.is(BlockTags.LOGS);
               if (local7_10_m3a880f988f2ddb86
                  && this.mob.level().isEmptyBlock(local5_5_m3a880f988f2ddb86)
                  && this.mob.level().isEmptyBlock(local2_2_m3a880f988f2ddb86.setWithOffset(local5_5_m3a880f988f2ddb86, Direction.UP))) {
                  return Vec3.atBottomCenterOf(local5_5_m3a880f988f2ddb86);
               }
            }
         }

         return null;
      }

      @Nullable
      @Override
      protected Vec3 getPosition() {
         Vec3 local1_1_mfc26ece89e116eff = null;
         if (this.mob.isInWater()) {
            local1_1_mfc26ece89e116eff = LandRandomPos.getPos(this.mob, 15, 15);
         }

         if (this.mob.getRandom().nextFloat() >= this.probability) {
            local1_1_mfc26ece89e116eff = this.getTreePos();
         }

         return local1_1_mfc26ece89e116eff == null ? super.getPosition() : local1_1_mfc26ece89e116eff;
      }
   }

   public enum Variant implements StringRepresentable {
      RED_BLUE(0, "red_blue"),
      BLUE(1, "blue"),
      GREEN(2, "green"),
      YELLOW_BLUE(3, "yellow_blue"),
      GRAY(4, "gray");

      public static final Codec<Parrot.Variant> CODEC = StringRepresentable.fromEnum(Parrot.Variant::values);
      private static final IntFunction<Parrot.Variant> BY_ID = ByIdMap.continuous(Parrot.Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.CLAMP);
      final int id;
      private final String name;

      Variant(int arg2_m738b836bde631f03, String arg3_m738b836bde631f03) {
         this.id = arg2_m738b836bde631f03;
         this.name = arg3_m738b836bde631f03;
      }

      public int getId() {
         return this.id;
      }

      public static Parrot.Variant byId(int arg0_m703d15f557d93ef4) {
         return BY_ID.apply(arg0_m703d15f557d93ef4);
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
