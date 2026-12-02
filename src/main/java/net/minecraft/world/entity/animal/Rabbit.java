package net.minecraft.world.entity.animal;

import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.CarrotBlock;

public class Rabbit extends Animal implements VariantHolder<Rabbit.Variant> {
   public static final double STROLL_SPEED_MOD = 0.6;
   public static final double BREED_SPEED_MOD = 0.8;
   public static final double FOLLOW_SPEED_MOD = 1.0;
   public static final double FLEE_SPEED_MOD = 2.2;
   public static final double ATTACK_SPEED_MOD = 1.4;
   private static final EntityDataAccessor<Integer> DATA_TYPE_ID = SynchedEntityData.defineId(Rabbit.class, EntityDataSerializers.INT);
   private static final ResourceLocation KILLER_BUNNY = ResourceLocation.withDefaultNamespace("killer_bunny");
   private static final int DEFAULT_ATTACK_POWER = 3;
   private static final int EVIL_ATTACK_POWER_INCREMENT = 5;
   private static final ResourceLocation EVIL_ATTACK_POWER_MODIFIER = ResourceLocation.withDefaultNamespace("evil");
   private static final int EVIL_ARMOR_VALUE = 8;
   private static final int MORE_CARROTS_DELAY = 40;
   private int jumpTicks;
   private int jumpDuration;
   private boolean wasOnGround;
   private int jumpDelayTicks;
   int moreCarrotTicks;

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.jumpTicks != this.jumpDuration) {
         this.jumpTicks++;
      } else if (this.jumpDuration != 0) {
         this.jumpTicks = 0;
         this.jumpDuration = 0;
         this.setJumping(false);
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 3.0).add(Attributes.MOVEMENT_SPEED, 0.3F).add(Attributes.ATTACK_DAMAGE, 3.0);
   }

   public Rabbit.Variant getVariant() {
      return Rabbit.Variant.byId(this.entityData.get(DATA_TYPE_ID));
   }

   public static boolean checkRabbitSpawnRules(
      EntityType<Rabbit> arg0_m4ec4eb260a64c77b,
      LevelAccessor arg1_m4ec4eb260a64c77b,
      EntitySpawnReason arg2_m4ec4eb260a64c77b,
      BlockPos arg3_m4ec4eb260a64c77b,
      RandomSource arg4_m4ec4eb260a64c77b
   ) {
      return arg1_m4ec4eb260a64c77b.getBlockState(arg3_m4ec4eb260a64c77b.below()).is(BlockTags.RABBITS_SPAWNABLE_ON)
         && isBrightEnoughToSpawn(arg1_m4ec4eb260a64c77b, arg3_m4ec4eb260a64c77b);
   }

   @Override
   public void playAttackSound() {
      if (this.getVariant() == Rabbit.Variant.EVIL) {
         this.playSound(SoundEvents.RABBIT_ATTACK, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
      }
   }

   @Override
   public void handleEntityEvent(byte arg0_mf6d7fd8a4ec7b292) {
      if (arg0_mf6d7fd8a4ec7b292 == 1) {
         this.spawnSprintParticle();
         this.jumpDuration = 10;
         this.jumpTicks = 0;
      } else {
         super.handleEntityEvent(arg0_mf6d7fd8a4ec7b292);
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m6c057117a0d264c9) {
      super.readAdditionalSaveData(arg0_m6c057117a0d264c9);
      this.setVariant(Rabbit.Variant.byId(arg0_m6c057117a0d264c9.getInt("RabbitType")));
      this.moreCarrotTicks = arg0_m6c057117a0d264c9.getInt("MoreCarrotTicks");
   }

   public float getJumpCompletion(float arg0_mf0b01346ba2a484a) {
      return this.jumpDuration == 0 ? 0.0F : (this.jumpTicks + arg0_mf0b01346ba2a484a) / this.jumpDuration;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m2c1fa0d652621305,
      DifficultyInstance arg1_m2c1fa0d652621305,
      EntitySpawnReason arg2_m2c1fa0d652621305,
      @Nullable SpawnGroupData arg3_m2c1fa0d652621305
   ) {
      Rabbit.Variant local5_1_m2c1fa0d652621305 = getRandomRabbitVariant(arg0_m2c1fa0d652621305, this.blockPosition());
      if (arg3_m2c1fa0d652621305 instanceof Rabbit.RabbitGroupData) {
         local5_1_m2c1fa0d652621305 = ((Rabbit.RabbitGroupData)arg3_m2c1fa0d652621305).variant;
      } else {
         arg3_m2c1fa0d652621305 = new Rabbit.RabbitGroupData(local5_1_m2c1fa0d652621305);
      }

      this.setVariant(local5_1_m2c1fa0d652621305);
      return super.finalizeSpawn(arg0_m2c1fa0d652621305, arg1_m2c1fa0d652621305, arg2_m2c1fa0d652621305, arg3_m2c1fa0d652621305);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_maeab1623ea01c9d3) {
      super.defineSynchedData(arg0_maeab1623ea01c9d3);
      arg0_maeab1623ea01c9d3.define(DATA_TYPE_ID, Rabbit.Variant.BROWN.id);
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.6F * this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mea94724a3873d08e) {
      super.addAdditionalSaveData(arg0_mea94724a3873d08e);
      arg0_mea94724a3873d08e.putInt("RabbitType", this.getVariant().id);
      arg0_mea94724a3873d08e.putInt("MoreCarrotTicks", this.moreCarrotTicks);
   }

   public Rabbit(EntityType<? extends Rabbit> arg0_m2520f1d48cb82caf, Level arg1_m2520f1d48cb82caf) {
      super(arg0_m2520f1d48cb82caf, arg1_m2520f1d48cb82caf);
      this.jumpControl = new Rabbit.RabbitJumpControl(this);
      this.moveControl = new Rabbit.RabbitMoveControl(this);
      this.setSpeedModifier(0.0);
   }

   boolean wantsMoreFood() {
      return this.moreCarrotTicks <= 0;
   }

   private void setLandingDelay() {
      if (this.moveControl.getSpeedModifier() < 2.2) {
         this.jumpDelayTicks = 10;
      } else {
         this.jumpDelayTicks = 1;
      }
   }

   private void disableJumpControl() {
      ((Rabbit.RabbitJumpControl)this.jumpControl).setCanJump(false);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.RABBIT_AMBIENT;
   }

   private void enableJumpControl() {
      ((Rabbit.RabbitJumpControl)this.jumpControl).setCanJump(true);
   }

   @Override
   public void setJumping(boolean arg0_maf2e2bc88ebce445) {
      super.setJumping(arg0_maf2e2bc88ebce445);
      if (arg0_maf2e2bc88ebce445) {
         this.playSound(this.getJumpSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
      }
   }

   @Override
   public void customServerAiStep(ServerLevel arg0_m5eac4582f2733f7f) {
      if (this.jumpDelayTicks > 0) {
         this.jumpDelayTicks--;
      }

      if (this.moreCarrotTicks > 0) {
         this.moreCarrotTicks = this.moreCarrotTicks - this.random.nextInt(3);
         if (this.moreCarrotTicks < 0) {
            this.moreCarrotTicks = 0;
         }
      }

      if (this.onGround()) {
         if (!this.wasOnGround) {
            this.setJumping(false);
            this.checkLandingDelay();
         }

         if (this.getVariant() == Rabbit.Variant.EVIL && this.jumpDelayTicks == 0) {
            LivingEntity local2_4_m5eac4582f2733f7f = this.getTarget();
            if (local2_4_m5eac4582f2733f7f != null && this.distanceToSqr(local2_4_m5eac4582f2733f7f) < 16.0) {
               this.facePoint(local2_4_m5eac4582f2733f7f.getX(), local2_4_m5eac4582f2733f7f.getZ());
               this.moveControl
                  .setWantedPosition(
                     local2_4_m5eac4582f2733f7f.getX(),
                     local2_4_m5eac4582f2733f7f.getY(),
                     local2_4_m5eac4582f2733f7f.getZ(),
                     this.moveControl.getSpeedModifier()
                  );
               this.startJumping();
               this.wasOnGround = true;
            }
         }

         Rabbit.RabbitJumpControl local2_6_m5eac4582f2733f7f = (Rabbit.RabbitJumpControl)this.jumpControl;
         if (!local2_6_m5eac4582f2733f7f.wantJump()) {
            if (this.moveControl.hasWanted() && this.jumpDelayTicks == 0) {
               Path local3_7_m5eac4582f2733f7f = this.navigation.getPath();
               Vec3 local4_8_m5eac4582f2733f7f = new Vec3(this.moveControl.getWantedX(), this.moveControl.getWantedY(), this.moveControl.getWantedZ());
               if (local3_7_m5eac4582f2733f7f != null && !local3_7_m5eac4582f2733f7f.isDone()) {
                  local4_8_m5eac4582f2733f7f = local3_7_m5eac4582f2733f7f.getNextEntityPos(this);
               }

               this.facePoint(local4_8_m5eac4582f2733f7f.x, local4_8_m5eac4582f2733f7f.z);
               this.startJumping();
            }
         } else if (!local2_6_m5eac4582f2733f7f.canJump()) {
            this.enableJumpControl();
         }
      }

      this.wasOnGround = this.onGround();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m0b756bf2c42e79d8) {
      return SoundEvents.RABBIT_HURT;
   }

   public void setSpeedModifier(double arg0_m091bcae8e480a9cf) {
      this.getNavigation().setSpeedModifier(arg0_m091bcae8e480a9cf);
      this.moveControl.setWantedPosition(this.moveControl.getWantedX(), this.moveControl.getWantedY(), this.moveControl.getWantedZ(), arg0_m091bcae8e480a9cf);
   }

   @Nullable
   public Rabbit getBreedOffspring(ServerLevel arg0_mcb9e96f5af27a841, AgeableMob arg1_mcb9e96f5af27a841) {
      Rabbit local3_1_mcb9e96f5af27a841 = EntityType.RABBIT.create(arg0_mcb9e96f5af27a841, EntitySpawnReason.BREEDING);
      if (local3_1_mcb9e96f5af27a841 != null) {
         Rabbit.Variant local4_2_mcb9e96f5af27a841 = getRandomRabbitVariant(arg0_mcb9e96f5af27a841, this.blockPosition());
         if (this.random.nextInt(20) != 0) {
            if (arg1_mcb9e96f5af27a841 instanceof Rabbit local5_3_mcb9e96f5af27a841 && this.random.nextBoolean()) {
               local4_2_mcb9e96f5af27a841 = local5_3_mcb9e96f5af27a841.getVariant();
            } else {
               local4_2_mcb9e96f5af27a841 = this.getVariant();
            }
         }

         local3_1_mcb9e96f5af27a841.setVariant(local4_2_mcb9e96f5af27a841);
      }

      return local3_1_mcb9e96f5af27a841;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.RABBIT_DEATH;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(1, new ClimbOnTopOfPowderSnowGoal(this, this.level()));
      this.goalSelector.addGoal(1, new Rabbit.RabbitPanicGoal(this, 2.2));
      this.goalSelector.addGoal(2, new BreedGoal(this, 0.8));
      this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, arg0_mee101ba12b1258b3 -> arg0_mee101ba12b1258b3.is(ItemTags.RABBIT_FOOD), false));
      this.goalSelector.addGoal(4, new Rabbit.RabbitAvoidEntityGoal<>(this, Player.class, 8.0F, 2.2, 2.2));
      this.goalSelector.addGoal(4, new Rabbit.RabbitAvoidEntityGoal<>(this, Wolf.class, 10.0F, 2.2, 2.2));
      this.goalSelector.addGoal(4, new Rabbit.RabbitAvoidEntityGoal<>(this, Monster.class, 4.0F, 2.2, 2.2));
      this.goalSelector.addGoal(5, new Rabbit.RaidGardenGoal(this));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 10.0F));
   }

   @Override
   public boolean canSpawnSprintParticle() {
      return false;
   }

   public void startJumping() {
      this.setJumping(true);
      this.jumpDuration = 10;
      this.jumpTicks = 0;
   }

   protected SoundEvent getJumpSound() {
      return SoundEvents.RABBIT_JUMP;
   }

   @Override
   public boolean isFood(ItemStack arg0_m0f71912f1a0c22cb) {
      return arg0_m0f71912f1a0c22cb.is(ItemTags.RABBIT_FOOD);
   }

   @Override
   public SoundSource getSoundSource() {
      return this.getVariant() == Rabbit.Variant.EVIL ? SoundSource.HOSTILE : SoundSource.NEUTRAL;
   }

   @Override
   protected float getJumpPower() {
      float local1_1_mdee76f3c84c4c8de = 0.3F;
      if (this.moveControl.getSpeedModifier() <= 0.6) {
         local1_1_mdee76f3c84c4c8de = 0.2F;
      }

      Path local2_3_mdee76f3c84c4c8de = this.navigation.getPath();
      if (local2_3_mdee76f3c84c4c8de != null && !local2_3_mdee76f3c84c4c8de.isDone()) {
         Vec3 local3_4_mdee76f3c84c4c8de = local2_3_mdee76f3c84c4c8de.getNextEntityPos(this);
         if (local3_4_mdee76f3c84c4c8de.y > this.getY() + 0.5) {
            local1_1_mdee76f3c84c4c8de = 0.5F;
         }
      }

      if (this.horizontalCollision || this.jumping && this.moveControl.getWantedY() > this.getY() + 0.5) {
         local1_1_mdee76f3c84c4c8de = 0.5F;
      }

      return super.getJumpPower(local1_1_mdee76f3c84c4c8de / 0.42F);
   }

   @Override
   public void jumpFromGround() {
      super.jumpFromGround();
      double local1_1_m48a4345a01bff49c = this.moveControl.getSpeedModifier();
      if (local1_1_m48a4345a01bff49c > 0.0) {
         double local3_2_m48a4345a01bff49c = this.getDeltaMovement().horizontalDistanceSqr();
         if (local3_2_m48a4345a01bff49c < 0.01) {
            this.moveRelative(0.1F, new Vec3(0.0, 0.0, 1.0));
         }
      }

      if (!this.level().isClientSide) {
         this.level().broadcastEntityEvent(this, (byte)1);
      }
   }

   public void setVariant(Rabbit.Variant arg0_mec0f4ac62ae83cd4) {
      if (arg0_mec0f4ac62ae83cd4 == Rabbit.Variant.EVIL) {
         this.getAttribute(Attributes.ARMOR).setBaseValue(8.0);
         this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.4, true));
         this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
         this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
         this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Wolf.class, true));
         this.getAttribute(Attributes.ATTACK_DAMAGE)
            .addOrUpdateTransientModifier(new AttributeModifier(EVIL_ATTACK_POWER_MODIFIER, 5.0, AttributeModifier.Operation.ADD_VALUE));
         if (!this.hasCustomName()) {
            this.setCustomName(Component.translatable(Util.makeDescriptionId("entity", KILLER_BUNNY)));
         }
      } else {
         this.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(EVIL_ATTACK_POWER_MODIFIER);
      }

      this.entityData.set(DATA_TYPE_ID, arg0_mec0f4ac62ae83cd4.id);
   }

   private void facePoint(double arg0_m2a73a2306c2daabe, double arg1_m2a73a2306c2daabe) {
      this.setYRot((float)(Mth.atan2(arg1_m2a73a2306c2daabe - this.getZ(), arg0_m2a73a2306c2daabe - this.getX()) * 180.0 / (float) Math.PI) - 90.0F);
   }

   private void checkLandingDelay() {
      this.setLandingDelay();
      this.disableJumpControl();
   }

   private static Rabbit.Variant getRandomRabbitVariant(LevelAccessor arg0_m1c6ee7d20069a2f1, BlockPos arg1_m1c6ee7d20069a2f1) {
      Holder<Biome> local2_1_m1c6ee7d20069a2f1 = arg0_m1c6ee7d20069a2f1.getBiome(arg1_m1c6ee7d20069a2f1);
      int local3_2_m1c6ee7d20069a2f1 = arg0_m1c6ee7d20069a2f1.getRandom().nextInt(100);
      if (local2_1_m1c6ee7d20069a2f1.is(BiomeTags.SPAWNS_WHITE_RABBITS)) {
         return local3_2_m1c6ee7d20069a2f1 < 80 ? Rabbit.Variant.WHITE : Rabbit.Variant.WHITE_SPLOTCHED;
      } else if (local2_1_m1c6ee7d20069a2f1.is(BiomeTags.SPAWNS_GOLD_RABBITS)) {
         return Rabbit.Variant.GOLD;
      } else {
         return local3_2_m1c6ee7d20069a2f1 < 50 ? Rabbit.Variant.BROWN : (local3_2_m1c6ee7d20069a2f1 < 90 ? Rabbit.Variant.SALT : Rabbit.Variant.BLACK);
      }
   }

   static class RabbitAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
      private final Rabbit rabbit;

      @Override
      public boolean canUse() {
         return this.rabbit.getVariant() != Rabbit.Variant.EVIL && super.canUse();
      }

      public RabbitAvoidEntityGoal(
         Rabbit arg0_mddfa90c115b6bb46,
         Class<T> arg1_mddfa90c115b6bb46,
         float arg2_mddfa90c115b6bb46,
         double arg3_mddfa90c115b6bb46,
         double arg4_mddfa90c115b6bb46
      ) {
         super(arg0_mddfa90c115b6bb46, arg1_mddfa90c115b6bb46, arg2_mddfa90c115b6bb46, arg3_mddfa90c115b6bb46, arg4_mddfa90c115b6bb46);
         this.rabbit = arg0_mddfa90c115b6bb46;
      }
   }

   public static class RabbitGroupData extends AgeableMob.AgeableMobGroupData {
      public final Rabbit.Variant variant;

      public RabbitGroupData(Rabbit.Variant var1) {
         super(1.0F);
         this.variant = var1;
      }
   }

   public static class RabbitJumpControl extends JumpControl {
      private final Rabbit rabbit;
      private boolean canJump;

      public boolean canJump() {
         return this.canJump;
      }

      public boolean wantJump() {
         return this.jump;
      }

      public void setCanJump(boolean arg0_me881e990f49728e9) {
         this.canJump = arg0_me881e990f49728e9;
      }

      public RabbitJumpControl(Rabbit arg0_m25c632cce309f8cb) {
         super(arg0_m25c632cce309f8cb);
         this.rabbit = arg0_m25c632cce309f8cb;
      }

      @Override
      public void tick() {
         if (this.jump) {
            this.rabbit.startJumping();
            this.jump = false;
         }
      }
   }

   static class RabbitMoveControl extends MoveControl {
      private final Rabbit rabbit;
      private double nextJumpSpeed;

      @Override
      public void setWantedPosition(double arg0_m5080237e06df9c7d, double arg1_m5080237e06df9c7d, double arg2_m5080237e06df9c7d, double arg3_m5080237e06df9c7d) {
         if (this.rabbit.isInWater()) {
            arg3_m5080237e06df9c7d = 1.5;
         }

         super.setWantedPosition(arg0_m5080237e06df9c7d, arg1_m5080237e06df9c7d, arg2_m5080237e06df9c7d, arg3_m5080237e06df9c7d);
         if (arg3_m5080237e06df9c7d > 0.0) {
            this.nextJumpSpeed = arg3_m5080237e06df9c7d;
         }
      }

      public RabbitMoveControl(Rabbit arg0_m751df263a0a02c04) {
         super(arg0_m751df263a0a02c04);
         this.rabbit = arg0_m751df263a0a02c04;
      }

      @Override
      public void tick() {
         if (this.rabbit.onGround() && !this.rabbit.jumping && !((Rabbit.RabbitJumpControl)this.rabbit.jumpControl).wantJump()) {
            this.rabbit.setSpeedModifier(0.0);
         } else if (this.hasWanted() || this.operation == MoveControl.Operation.JUMPING) {
            this.rabbit.setSpeedModifier(this.nextJumpSpeed);
         }

         super.tick();
      }
   }

   static class RabbitPanicGoal extends PanicGoal {
      private final Rabbit rabbit;

      @Override
      public void tick() {
         super.tick();
         this.rabbit.setSpeedModifier(this.speedModifier);
      }

      public RabbitPanicGoal(Rabbit arg0_m2fdddf0d168a16ac, double arg1_m2fdddf0d168a16ac) {
         super(arg0_m2fdddf0d168a16ac, arg1_m2fdddf0d168a16ac);
         this.rabbit = arg0_m2fdddf0d168a16ac;
      }
   }

   static class RaidGardenGoal extends MoveToBlockGoal {
      private final Rabbit rabbit;
      private boolean wantsToRaid;
      private boolean canRaid;

      @Override
      public boolean canUse() {
         if (this.nextStartTick <= 0) {
            if (!getServerLevel(this.rabbit).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
               return false;
            }

            this.canRaid = false;
            this.wantsToRaid = this.rabbit.wantsMoreFood();
         }

         return super.canUse();
      }

      @Override
      protected boolean isValidTarget(LevelReader arg0_mb5135bf87c4a508c, BlockPos arg1_mb5135bf87c4a508c) {
         BlockState local3_1_mb5135bf87c4a508c = arg0_mb5135bf87c4a508c.getBlockState(arg1_mb5135bf87c4a508c);
         if (local3_1_mb5135bf87c4a508c.is(Blocks.FARMLAND) && this.wantsToRaid && !this.canRaid) {
            local3_1_mb5135bf87c4a508c = arg0_mb5135bf87c4a508c.getBlockState(arg1_mb5135bf87c4a508c.above());
            if (local3_1_mb5135bf87c4a508c.getBlock() instanceof net.minecraft.world.level.block.CarrotBlock
               && ((net.minecraft.world.level.block.CarrotBlock)local3_1_mb5135bf87c4a508c.getBlock()).isMaxAge(local3_1_mb5135bf87c4a508c)) {
               this.canRaid = true;
               return true;
            }
         }

         return false;
      }

      public RaidGardenGoal(Rabbit arg0_mf86a505791b11938) {
         super(arg0_mf86a505791b11938, 0.7F, 16);
         this.rabbit = arg0_mf86a505791b11938;
      }

      @Override
      public void tick() {
         super.tick();
         this.rabbit
            .getLookControl()
            .setLookAt(this.blockPos.getX() + 0.5, this.blockPos.getY() + 1, this.blockPos.getZ() + 0.5, 10.0F, this.rabbit.getMaxHeadXRot());
         if (this.isReachedTarget()) {
            Level local1_1_m5e9f76bc5047ad08 = this.rabbit.level();
            BlockPos local2_2_m5e9f76bc5047ad08 = this.blockPos.above();
            BlockState local3_3_m5e9f76bc5047ad08 = local1_1_m5e9f76bc5047ad08.getBlockState(local2_2_m5e9f76bc5047ad08);
            Block local4_4_m5e9f76bc5047ad08 = local3_3_m5e9f76bc5047ad08.getBlock();
            if (this.canRaid && local4_4_m5e9f76bc5047ad08 instanceof net.minecraft.world.level.block.CarrotBlock) {
               int local5_5_m5e9f76bc5047ad08 = local3_3_m5e9f76bc5047ad08.getValue(net.minecraft.world.level.block.CarrotBlock.AGE);
               if (local5_5_m5e9f76bc5047ad08 == 0) {
                  local1_1_m5e9f76bc5047ad08.setBlock(local2_2_m5e9f76bc5047ad08, Blocks.AIR.defaultBlockState(), 2);
                  local1_1_m5e9f76bc5047ad08.destroyBlock(local2_2_m5e9f76bc5047ad08, true, this.rabbit);
               } else {
                  local1_1_m5e9f76bc5047ad08.setBlock(
                     local2_2_m5e9f76bc5047ad08, local3_3_m5e9f76bc5047ad08.setValue(net.minecraft.world.level.block.CarrotBlock.AGE, local5_5_m5e9f76bc5047ad08 - 1), 2
                  );
                  local1_1_m5e9f76bc5047ad08.gameEvent(GameEvent.BLOCK_CHANGE, local2_2_m5e9f76bc5047ad08, GameEvent.Context.of(this.rabbit));
                  local1_1_m5e9f76bc5047ad08.levelEvent(2001, local2_2_m5e9f76bc5047ad08, Block.getId(local3_3_m5e9f76bc5047ad08));
               }

               this.rabbit.moreCarrotTicks = 40;
            }

            this.canRaid = false;
            this.nextStartTick = 10;
         }
      }

      @Override
      public boolean canContinueToUse() {
         return this.canRaid && super.canContinueToUse();
      }
   }

   public enum Variant implements StringRepresentable {
      BROWN(0, "brown"),
      WHITE(1, "white"),
      BLACK(2, "black"),
      WHITE_SPLOTCHED(3, "white_splotched"),
      GOLD(4, "gold"),
      SALT(5, "salt"),
      EVIL(99, "evil");

      private static final IntFunction<Rabbit.Variant> BY_ID = ByIdMap.sparse(Rabbit.Variant::id, values(), BROWN);
      public static final Codec<Rabbit.Variant> CODEC = StringRepresentable.fromEnum(Rabbit.Variant::values);
      final int id;
      private final String name;

      Variant(int arg2_m7da0b64544268666, String arg3_m7da0b64544268666) {
         this.id = arg2_m7da0b64544268666;
         this.name = arg3_m7da0b64544268666;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public int id() {
         return this.id;
      }

      public static Rabbit.Variant byId(int arg0_m4f3f9b19d491bb2d) {
         return BY_ID.apply(arg0_m4f3f9b19d491bb2d);
      }
   }
}
