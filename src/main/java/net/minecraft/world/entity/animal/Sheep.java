package net.minecraft.world.entity.animal;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class Sheep extends Animal implements Shearable {
   private static final int EAT_ANIMATION_TICKS = 40;
   private static final EntityDataAccessor<Byte> DATA_WOOL_ID = SynchedEntityData.defineId(Sheep.class, EntityDataSerializers.BYTE);
   private static final Map<DyeColor, Integer> COLOR_BY_DYE = Maps.<DyeColor, Integer>newEnumMap(
      Arrays.stream(DyeColor.values()).collect(Collectors.toMap(arg0_me9cc3fb183401772 -> (DyeColor)arg0_me9cc3fb183401772, Sheep::createSheepColor))
   );
   private int eatAnimationTick;
   private EatBlockGoal eatBlockGoal;

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_me034520663d40c2c) {
      super.addAdditionalSaveData(arg0_me034520663d40c2c);
      arg0_me034520663d40c2c.putBoolean("Sheared", this.isSheared());
      arg0_me034520663d40c2c.putByte("Color", (byte)this.getColor().getId());
   }

   public void setSheared(boolean arg0_mf8ba3dc83560d221) {
      byte local2_1_mf8ba3dc83560d221 = this.entityData.get(DATA_WOOL_ID);
      if (arg0_mf8ba3dc83560d221) {
         this.entityData.set(DATA_WOOL_ID, (byte)(local2_1_mf8ba3dc83560d221 | 16));
      } else {
         this.entityData.set(DATA_WOOL_ID, (byte)(local2_1_mf8ba3dc83560d221 & -17));
      }
   }

   @Override
   protected void playStepSound(BlockPos arg0_m05105ef281df71eb, BlockState arg1_m05105ef281df71eb) {
      this.playSound(SoundEvents.SHEEP_STEP, 0.15F, 1.0F);
   }

   @Override
   public void handleEntityEvent(byte arg0_m953dc9fa78955a35) {
      if (arg0_m953dc9fa78955a35 == 10) {
         this.eatAnimationTick = 40;
      } else {
         super.handleEntityEvent(arg0_m953dc9fa78955a35);
      }
   }

   @Override
   public boolean readyForShearing() {
      return this.isAlive() && !this.isSheared() && !this.isBaby();
   }

   @Override
   public void ate() {
      super.ate();
      this.setSheared(false);
      if (this.isBaby()) {
         this.ageUp(60);
      }
   }

   @Override
   public void shear(ServerLevel arg0_mca6fb89a3ff7a0f4, SoundSource arg1_mca6fb89a3ff7a0f4, ItemStack arg2_mca6fb89a3ff7a0f4) {
      arg0_mca6fb89a3ff7a0f4.playSound(null, this, SoundEvents.SHEEP_SHEAR, arg1_mca6fb89a3ff7a0f4, 1.0F, 1.0F);
      this.dropFromShearingLootTable(
         arg0_mca6fb89a3ff7a0f4,
         BuiltInLootTables.SHEAR_SHEEP,
         arg2_mca6fb89a3ff7a0f4,
         (arg0_m235c801435ba1764, arg1_m235c801435ba1764) -> {
            for (int local3_1_m235c801435ba1764 = 0; local3_1_m235c801435ba1764 < arg1_m235c801435ba1764.getCount(); local3_1_m235c801435ba1764++) {
               ItemEntity local4_2_m235c801435ba1764 = this.spawnAtLocation(arg0_m235c801435ba1764, arg1_m235c801435ba1764.copyWithCount(1), (float)1.0F);
               if (local4_2_m235c801435ba1764 != null) {
                  local4_2_m235c801435ba1764.setDeltaMovement(
                     local4_2_m235c801435ba1764.getDeltaMovement()
                        .add(
                           (this.random.nextFloat() - this.random.nextFloat()) * 0.1F,
                           this.random.nextFloat() * 0.05F,
                           (this.random.nextFloat() - this.random.nextFloat()) * 0.1F
                        )
                  );
               }
            }
         }
      );
      this.setSheared(true);
   }

   public boolean isSheared() {
      return (this.entityData.get(DATA_WOOL_ID) & 16) != 0;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m99dabbfc7a3352b8) {
      super.readAdditionalSaveData(arg0_m99dabbfc7a3352b8);
      this.setSheared(arg0_m99dabbfc7a3352b8.getBoolean("Sheared"));
      this.setColor(DyeColor.byId(arg0_m99dabbfc7a3352b8.getByte("Color")));
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_md7c4210eb65ba2f0,
      DifficultyInstance arg1_md7c4210eb65ba2f0,
      EntitySpawnReason arg2_md7c4210eb65ba2f0,
      @Nullable SpawnGroupData arg3_md7c4210eb65ba2f0
   ) {
      this.setColor(getRandomSheepColor(arg0_md7c4210eb65ba2f0.getRandom()));
      return super.finalizeSpawn(arg0_md7c4210eb65ba2f0, arg1_md7c4210eb65ba2f0, arg2_md7c4210eb65ba2f0, arg3_md7c4210eb65ba2f0);
   }

   public float getHeadEatPositionScale(float arg0_mf16d1a189fda4224) {
      if (this.eatAnimationTick <= 0) {
         return 0.0F;
      } else if (this.eatAnimationTick >= 4 && this.eatAnimationTick <= 36) {
         return 1.0F;
      } else {
         return this.eatAnimationTick < 4
            ? (this.eatAnimationTick - arg0_mf16d1a189fda4224) / 4.0F
            : -(this.eatAnimationTick - 40 - arg0_mf16d1a189fda4224) / 4.0F;
      }
   }

   public void setColor(DyeColor arg0_mde02a7215bc700f1) {
      byte local2_1_mde02a7215bc700f1 = this.entityData.get(DATA_WOOL_ID);
      this.entityData.set(DATA_WOOL_ID, (byte)(local2_1_mde02a7215bc700f1 & 240 | arg0_mde02a7215bc700f1.getId() & 15));
   }

   @Nullable
   public Sheep getBreedOffspring(ServerLevel arg0_m53fb6afe8e5e175a, AgeableMob arg1_m53fb6afe8e5e175a) {
      Sheep local3_1_m53fb6afe8e5e175a = EntityType.SHEEP.create(arg0_m53fb6afe8e5e175a, EntitySpawnReason.BREEDING);
      if (local3_1_m53fb6afe8e5e175a != null) {
         DyeColor local4_2_m53fb6afe8e5e175a = this.getColor();
         DyeColor local5_3_m53fb6afe8e5e175a = ((Sheep)arg1_m53fb6afe8e5e175a).getColor();
         local3_1_m53fb6afe8e5e175a.setColor(DyeColor.getMixedColor(arg0_m53fb6afe8e5e175a, local4_2_m53fb6afe8e5e175a, local5_3_m53fb6afe8e5e175a));
      }

      return local3_1_m53fb6afe8e5e175a;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mfade618782f838cf) {
      return SoundEvents.SHEEP_HURT;
   }

   public static int getColor(DyeColor arg0_m4055b9da9d53f6fc) {
      return COLOR_BY_DYE.get(arg0_m4055b9da9d53f6fc);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_md82fbb021b8aaf0b) {
      super.defineSynchedData(arg0_md82fbb021b8aaf0b);
      arg0_md82fbb021b8aaf0b.define(DATA_WOOL_ID, (byte)0);
   }

   @Override
   public boolean isFood(ItemStack arg0_mf01332d58ccb3146) {
      return arg0_mf01332d58ccb3146.is(ItemTags.SHEEP_FOOD);
   }

   @Override
   protected void registerGoals() {
      this.eatBlockGoal = new EatBlockGoal(this);
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, arg0_m3f23a0b47506399e -> arg0_m3f23a0b47506399e.is(ItemTags.SHEEP_FOOD), false));
      this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
      this.goalSelector.addGoal(5, this.eatBlockGoal);
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m327653f4b908613e) {
      this.eatAnimationTick = this.eatBlockGoal.getEatAnimationTick();
      super.customServerAiStep(arg0_m327653f4b908613e);
   }

   public Sheep(EntityType<? extends Sheep> arg0_m5cec7534a6c40a93, Level arg1_m5cec7534a6c40a93) {
      super(arg0_m5cec7534a6c40a93, arg1_m5cec7534a6c40a93);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m30b7d9996817c08a, InteractionHand arg1_m30b7d9996817c08a) {
      ItemStack local3_1_m30b7d9996817c08a = arg0_m30b7d9996817c08a.getItemInHand(arg1_m30b7d9996817c08a);
      if (local3_1_m30b7d9996817c08a.is(Items.SHEARS)) {
         if (this.level() instanceof ServerLevel local4_2_m30b7d9996817c08a && this.readyForShearing()) {
            this.shear(local4_2_m30b7d9996817c08a, SoundSource.PLAYERS, local3_1_m30b7d9996817c08a);
            this.gameEvent(GameEvent.SHEAR, arg0_m30b7d9996817c08a);
            local3_1_m30b7d9996817c08a.hurtAndBreak(1, arg0_m30b7d9996817c08a, getSlotForHand(arg1_m30b7d9996817c08a));
            return InteractionResult.SUCCESS_SERVER;
         } else {
            return InteractionResult.CONSUME;
         }
      } else {
         return super.mobInteract(arg0_m30b7d9996817c08a, arg1_m30b7d9996817c08a);
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.SHEEP_AMBIENT;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.23F);
   }

   private static int createSheepColor(DyeColor arg0_md3d4a011362f71e9) {
      if (arg0_md3d4a011362f71e9 == DyeColor.WHITE) {
         return -1644826;
      }

      int local1_2_md3d4a011362f71e9 = arg0_md3d4a011362f71e9.getTextureDiffuseColor();
      float local2_3_md3d4a011362f71e9 = 0.75F;
      return ARGB.color(
         255,
         Mth.floor(ARGB.red(local1_2_md3d4a011362f71e9) * 0.75F),
         Mth.floor(ARGB.green(local1_2_md3d4a011362f71e9) * 0.75F),
         Mth.floor(ARGB.blue(local1_2_md3d4a011362f71e9) * 0.75F)
      );
   }

   public static DyeColor getRandomSheepColor(RandomSource arg0_m9ac72acbdaa7d543) {
      int local1_1_m9ac72acbdaa7d543 = arg0_m9ac72acbdaa7d543.nextInt(100);
      if (local1_1_m9ac72acbdaa7d543 < 5) {
         return DyeColor.BLACK;
      } else if (local1_1_m9ac72acbdaa7d543 < 10) {
         return DyeColor.GRAY;
      } else if (local1_1_m9ac72acbdaa7d543 < 15) {
         return DyeColor.LIGHT_GRAY;
      } else if (local1_1_m9ac72acbdaa7d543 < 18) {
         return DyeColor.BROWN;
      } else {
         return arg0_m9ac72acbdaa7d543.nextInt(500) == 0 ? DyeColor.PINK : DyeColor.WHITE;
      }
   }

   @Override
   public void aiStep() {
      if (this.level().isClientSide) {
         this.eatAnimationTick = Math.max(0, this.eatAnimationTick - 1);
      }

      super.aiStep();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SHEEP_DEATH;
   }

   public float getHeadEatAngleScale(float arg0_m307f32c19c3ea0c7) {
      if (this.eatAnimationTick > 4 && this.eatAnimationTick <= 36) {
         float local2_1_m307f32c19c3ea0c7 = (this.eatAnimationTick - 4 - arg0_m307f32c19c3ea0c7) / 32.0F;
         return (float) (Math.PI / 5) + 0.21991149F * Mth.sin(local2_1_m307f32c19c3ea0c7 * 28.7F);
      } else {
         return this.eatAnimationTick > 0 ? (float) (Math.PI / 5) : this.getXRot() * (float) (Math.PI / 180.0);
      }
   }

   public DyeColor getColor() {
      return DyeColor.byId(this.entityData.get(DATA_WOOL_ID) & 15);
   }
}
