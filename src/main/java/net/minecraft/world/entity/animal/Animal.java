package net.minecraft.world.entity.animal;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.PathType;

public abstract class Animal extends AgeableMob {
   protected static final int PARENT_AGE_AFTER_BREEDING = 6000;
   private int inLove;
   @Nullable
   private UUID loveCause;

   @Override
   protected int getBaseExperienceReward(ServerLevel arg0_maefa627d2c5270e3) {
      return 1 + this.random.nextInt(3);
   }

   protected Animal(EntityType<? extends Animal> arg0_m3ee09f131647af8a, Level arg1_m3ee09f131647af8a) {
      super(arg0_m3ee09f131647af8a, arg1_m3ee09f131647af8a);
      this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
   }

   public abstract boolean isFood(ItemStack var1);

   public boolean isInLove() {
      return this.inLove > 0;
   }

   public void spawnChildFromBreeding(ServerLevel arg0_mcf874b03aa5ca386, Animal arg1_mcf874b03aa5ca386) {
      AgeableMob local3_1_mcf874b03aa5ca386 = this.getBreedOffspring(arg0_mcf874b03aa5ca386, arg1_mcf874b03aa5ca386);
      if (local3_1_mcf874b03aa5ca386 != null) {
         local3_1_mcf874b03aa5ca386.setBaby(true);
         local3_1_mcf874b03aa5ca386.moveTo(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
         this.finalizeSpawnChildFromBreeding(arg0_mcf874b03aa5ca386, arg1_mcf874b03aa5ca386, local3_1_mcf874b03aa5ca386);
         arg0_mcf874b03aa5ca386.addFreshEntityWithPassengers(local3_1_mcf874b03aa5ca386);
      }
   }

   public boolean canFallInLove() {
      return this.inLove <= 0;
   }

   public void finalizeSpawnChildFromBreeding(ServerLevel arg0_mfee02423f481eca7, Animal arg1_mfee02423f481eca7, @Nullable AgeableMob arg2_mfee02423f481eca7) {
      Optional.ofNullable(this.getLoveCause()).or(() -> Optional.ofNullable(arg1_mfee02423f481eca7.getLoveCause())).ifPresent(arg2_m4ed78647307acf67 -> {
         arg2_m4ed78647307acf67.awardStat(Stats.ANIMALS_BRED);
         CriteriaTriggers.BRED_ANIMALS.trigger(arg2_m4ed78647307acf67, this, arg1_mfee02423f481eca7, arg2_mfee02423f481eca7);
      });
      this.setAge(6000);
      arg1_mfee02423f481eca7.setAge(6000);
      this.resetLove();
      arg1_mfee02423f481eca7.resetLove();
      arg0_mfee02423f481eca7.broadcastEntityEvent(this, (byte)18);
      if (arg0_mfee02423f481eca7.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
         arg0_mfee02423f481eca7.addFreshEntity(
            new ExperienceOrb(arg0_mfee02423f481eca7, this.getX(), this.getY(), this.getZ(), this.getRandom().nextInt(7) + 1)
         );
      }
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m8d009d5ad59b223c) {
      if (this.getAge() != 0) {
         this.inLove = 0;
      }

      super.customServerAiStep(arg0_m8d009d5ad59b223c);
   }

   @Override
   public int getAmbientSoundInterval() {
      return 120;
   }

   public void resetLove() {
      this.inLove = 0;
   }

   public static boolean checkAnimalSpawnRules(
      EntityType<? extends Animal> arg0_m63abacc2b95a29d4,
      LevelAccessor arg1_m63abacc2b95a29d4,
      EntitySpawnReason arg2_m63abacc2b95a29d4,
      BlockPos arg3_m63abacc2b95a29d4,
      RandomSource arg4_m63abacc2b95a29d4
   ) {
      boolean local5_4_m63abacc2b95a29d4 = EntitySpawnReason.ignoresLightRequirements(arg2_m63abacc2b95a29d4)
         || isBrightEnoughToSpawn(arg1_m63abacc2b95a29d4, arg3_m63abacc2b95a29d4);
      return arg1_m63abacc2b95a29d4.getBlockState(arg3_m63abacc2b95a29d4.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON) && local5_4_m63abacc2b95a29d4;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m846de401b53e8f8f) {
      super.readAdditionalSaveData(arg0_m846de401b53e8f8f);
      this.inLove = arg0_m846de401b53e8f8f.getInt("InLove");
      this.loveCause = arg0_m846de401b53e8f8f.hasUUID("LoveCause") ? arg0_m846de401b53e8f8f.getUUID("LoveCause") : null;
   }

   @Override
   public void handleEntityEvent(byte arg0_m0bd1ab41df21031f) {
      if (arg0_m0bd1ab41df21031f == 18) {
         for (int local2_1_m0bd1ab41df21031f = 0; local2_1_m0bd1ab41df21031f < 7; local2_1_m0bd1ab41df21031f++) {
            double local3_2_m0bd1ab41df21031f = this.random.nextGaussian() * 0.02;
            double local5_3_m0bd1ab41df21031f = this.random.nextGaussian() * 0.02;
            double local7_4_m0bd1ab41df21031f = this.random.nextGaussian() * 0.02;
            this.level()
               .addParticle(
                  ParticleTypes.HEART,
                  this.getRandomX(1.0),
                  this.getRandomY() + 0.5,
                  this.getRandomZ(1.0),
                  local3_2_m0bd1ab41df21031f,
                  local5_3_m0bd1ab41df21031f,
                  local7_4_m0bd1ab41df21031f
               );
         }
      } else {
         super.handleEntityEvent(arg0_m0bd1ab41df21031f);
      }
   }

   public void setInLoveTime(int arg0_m96938584e124936a) {
      this.inLove = arg0_m96938584e124936a;
   }

   protected static boolean isBrightEnoughToSpawn(BlockAndTintGetter arg0_mc51b217d7ce868cb, BlockPos arg1_mc51b217d7ce868cb) {
      return arg0_mc51b217d7ce868cb.getRawBrightness(arg1_mc51b217d7ce868cb, 0) > 8;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.getAge() != 0) {
         this.inLove = 0;
      }

      if (this.inLove > 0) {
         this.inLove--;
         if (this.inLove % 10 == 0) {
            double local1_2_m7cf685aa64596643 = this.random.nextGaussian() * 0.02;
            double local3_3_m7cf685aa64596643 = this.random.nextGaussian() * 0.02;
            double local5_4_m7cf685aa64596643 = this.random.nextGaussian() * 0.02;
            this.level()
               .addParticle(
                  ParticleTypes.HEART,
                  this.getRandomX(1.0),
                  this.getRandomY() + 0.5,
                  this.getRandomZ(1.0),
                  local1_2_m7cf685aa64596643,
                  local3_3_m7cf685aa64596643,
                  local5_4_m7cf685aa64596643
               );
         }
      }
   }

   @Override
   protected void actuallyHurt(ServerLevel arg0_m17946ba1a262be25, DamageSource arg1_m17946ba1a262be25, float arg2_m17946ba1a262be25) {
      this.resetLove();
      super.actuallyHurt(arg0_m17946ba1a262be25, arg1_m17946ba1a262be25, arg2_m17946ba1a262be25);
   }

   public int getInLoveTime() {
      return this.inLove;
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m1ea9c69779854253, LevelReader arg1_m1ea9c69779854253) {
      return arg1_m1ea9c69779854253.getBlockState(arg0_m1ea9c69779854253.below()).is(Blocks.GRASS_BLOCK)
         ? 10.0F
         : arg1_m1ea9c69779854253.getPathfindingCostFromLightLevels(arg0_m1ea9c69779854253);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m073d4740ed4d04ef, InteractionHand arg1_m073d4740ed4d04ef) {
      ItemStack local3_1_m073d4740ed4d04ef = arg0_m073d4740ed4d04ef.getItemInHand(arg1_m073d4740ed4d04ef);
      if (this.isFood(local3_1_m073d4740ed4d04ef)) {
         int local4_2_m073d4740ed4d04ef = this.getAge();
         if (!this.level().isClientSide && local4_2_m073d4740ed4d04ef == 0 && this.canFallInLove()) {
            this.usePlayerItem(arg0_m073d4740ed4d04ef, arg1_m073d4740ed4d04ef, local3_1_m073d4740ed4d04ef);
            this.setInLove(arg0_m073d4740ed4d04ef);
            this.playEatingSound();
            return InteractionResult.SUCCESS_SERVER;
         }

         if (this.isBaby()) {
            this.usePlayerItem(arg0_m073d4740ed4d04ef, arg1_m073d4740ed4d04ef, local3_1_m073d4740ed4d04ef);
            this.ageUp(getSpeedUpSecondsWhenFeeding(-local4_2_m073d4740ed4d04ef), true);
            this.playEatingSound();
            return InteractionResult.SUCCESS;
         }

         if (this.level().isClientSide) {
            return InteractionResult.CONSUME;
         }
      }

      return super.mobInteract(arg0_m073d4740ed4d04ef, arg1_m073d4740ed4d04ef);
   }

   public void setInLove(@Nullable Player arg0_m8428b3ae28ac73fe) {
      this.inLove = 600;
      if (arg0_m8428b3ae28ac73fe != null) {
         this.loveCause = arg0_m8428b3ae28ac73fe.getUUID();
      }

      this.level().broadcastEntityEvent(this, (byte)18);
   }

   protected void playEatingSound() {
   }

   public static AttributeSupplier.Builder createAnimalAttributes() {
      return Mob.createMobAttributes().add(Attributes.TEMPT_RANGE, 10.0);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m535a808bb9ec3108) {
      super.addAdditionalSaveData(arg0_m535a808bb9ec3108);
      arg0_m535a808bb9ec3108.putInt("InLove", this.inLove);
      if (this.loveCause != null) {
         arg0_m535a808bb9ec3108.putUUID("LoveCause", this.loveCause);
      }
   }

   @Nullable
   public ServerPlayer getLoveCause() {
      if (this.loveCause == null) {
         return null;
      }

      Player local1_2_md6efb4d785812d89 = this.level().getPlayerByUUID(this.loveCause);
      return local1_2_md6efb4d785812d89 instanceof ServerPlayer ? (ServerPlayer)local1_2_md6efb4d785812d89 : null;
   }

   protected void usePlayerItem(Player arg0_m82933186473eccde, InteractionHand arg1_m82933186473eccde, ItemStack arg2_m82933186473eccde) {
      int local4_1_m82933186473eccde = arg2_m82933186473eccde.getCount();
      UseRemainder local5_2_m82933186473eccde = arg2_m82933186473eccde.get(DataComponents.USE_REMAINDER);
      arg2_m82933186473eccde.consume(1, arg0_m82933186473eccde);
      if (local5_2_m82933186473eccde != null) {
         ItemStack local6_3_m82933186473eccde = local5_2_m82933186473eccde.convertIntoRemainder(
            arg2_m82933186473eccde,
            local4_1_m82933186473eccde,
            arg0_m82933186473eccde.hasInfiniteMaterials(),
            arg0_m82933186473eccde::handleExtraItemsCreatedOnUse
         );
         arg0_m82933186473eccde.setItemInHand(arg1_m82933186473eccde, local6_3_m82933186473eccde);
      }
   }

   public boolean canMate(Animal arg0_md59dad8cb024dcc0) {
      if (arg0_md59dad8cb024dcc0 == this) {
         return false;
      } else {
         return arg0_md59dad8cb024dcc0.getClass() != this.getClass() ? false : this.isInLove() && arg0_md59dad8cb024dcc0.isInLove();
      }
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m391d629e54c32267) {
      return false;
   }
}
