package net.minecraft.world.entity.monster;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.dimension.DimensionType;

public abstract class Monster extends PathfinderMob implements Enemy {
   @Override
   public boolean shouldDropExperience() {
      return true;
   }

   @Override
   protected SoundEvent getSwimSplashSound() {
      return SoundEvents.HOSTILE_SPLASH;
   }

   @Override
   protected SoundEvent getSwimSound() {
      return SoundEvents.HOSTILE_SWIM;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m7f4102cd3a4c0806) {
      return SoundEvents.HOSTILE_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.HOSTILE_DEATH;
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   @Override
   public LivingEntity.Fallsounds getFallSounds() {
      return new LivingEntity.Fallsounds(SoundEvents.HOSTILE_SMALL_FALL, SoundEvents.HOSTILE_BIG_FALL);
   }

   protected Monster(EntityType<? extends Monster> arg0_m5a229bda89058fdd, Level arg1_m5a229bda89058fdd) {
      super(arg0_m5a229bda89058fdd, arg1_m5a229bda89058fdd);
      this.xpReward = 5;
   }

   public static boolean checkMonsterSpawnRules(
      EntityType<? extends Monster> arg0_m441c18681b0869eb,
      ServerLevelAccessor arg1_m441c18681b0869eb,
      EntitySpawnReason arg2_m441c18681b0869eb,
      BlockPos arg3_m441c18681b0869eb,
      RandomSource arg4_m441c18681b0869eb
   ) {
      return arg1_m441c18681b0869eb.getDifficulty() != Difficulty.PEACEFUL
         && (
            EntitySpawnReason.ignoresLightRequirements(arg2_m441c18681b0869eb)
               || isDarkEnoughToSpawn(arg1_m441c18681b0869eb, arg3_m441c18681b0869eb, arg4_m441c18681b0869eb)
         )
         && checkMobSpawnRules(arg0_m441c18681b0869eb, arg1_m441c18681b0869eb, arg2_m441c18681b0869eb, arg3_m441c18681b0869eb, arg4_m441c18681b0869eb);
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m19e1ac834eec4e83, LevelReader arg1_m19e1ac834eec4e83) {
      return -arg1_m19e1ac834eec4e83.getPathfindingCostFromLightLevels(arg0_m19e1ac834eec4e83);
   }

   public static boolean checkAnyLightMonsterSpawnRules(
      EntityType<? extends Monster> arg0_m2482d99ee1b685fa,
      LevelAccessor arg1_m2482d99ee1b685fa,
      EntitySpawnReason arg2_m2482d99ee1b685fa,
      BlockPos arg3_m2482d99ee1b685fa,
      RandomSource arg4_m2482d99ee1b685fa
   ) {
      return arg1_m2482d99ee1b685fa.getDifficulty() != Difficulty.PEACEFUL
         && checkMobSpawnRules(arg0_m2482d99ee1b685fa, arg1_m2482d99ee1b685fa, arg2_m2482d99ee1b685fa, arg3_m2482d99ee1b685fa, arg4_m2482d99ee1b685fa);
   }

   protected void updateNoActionTime() {
      float local1_1_m49e1300796b76253 = this.getLightLevelDependentMagicValue();
      if (local1_1_m49e1300796b76253 > 0.5F) {
         this.noActionTime += 2;
      }
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return true;
   }

   @Override
   protected boolean shouldDropLoot() {
      return true;
   }

   public boolean isPreventingPlayerRest(ServerLevel arg0_m814e11f082ce9e18, Player arg1_m814e11f082ce9e18) {
      return true;
   }

   @Override
   public ItemStack getProjectile(ItemStack arg0_m26b3b0546d7c9b67) {
      if (arg0_m26b3b0546d7c9b67.getItem() instanceof ProjectileWeaponItem) {
         Predicate<ItemStack> local2_1_m26b3b0546d7c9b67 = ((ProjectileWeaponItem)arg0_m26b3b0546d7c9b67.getItem()).getSupportedHeldProjectiles();
         ItemStack local3_2_m26b3b0546d7c9b67 = ProjectileWeaponItem.getHeldProjectile(this, local2_1_m26b3b0546d7c9b67);
         return local3_2_m26b3b0546d7c9b67.isEmpty() ? new ItemStack(Items.ARROW) : local3_2_m26b3b0546d7c9b67;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public static AttributeSupplier.Builder createMonsterAttributes() {
      return Mob.createMobAttributes().add(Attributes.ATTACK_DAMAGE);
   }

   public static boolean isDarkEnoughToSpawn(ServerLevelAccessor arg0_mf1ed9e30dcbe471d, BlockPos arg1_mf1ed9e30dcbe471d, RandomSource arg2_mf1ed9e30dcbe471d) {
      if (arg0_mf1ed9e30dcbe471d.getBrightness(LightLayer.SKY, arg1_mf1ed9e30dcbe471d) > arg2_mf1ed9e30dcbe471d.nextInt(32)) {
         return false;
      }

      DimensionType local3_2_mf1ed9e30dcbe471d = arg0_mf1ed9e30dcbe471d.dimensionType();
      int local4_3_mf1ed9e30dcbe471d = local3_2_mf1ed9e30dcbe471d.monsterSpawnBlockLightLimit();
      if (local4_3_mf1ed9e30dcbe471d < 15 && arg0_mf1ed9e30dcbe471d.getBrightness(LightLayer.BLOCK, arg1_mf1ed9e30dcbe471d) > local4_3_mf1ed9e30dcbe471d) {
         return false;
      }

      int local5_7_mf1ed9e30dcbe471d = arg0_mf1ed9e30dcbe471d.getLevel().isThundering()
         ? arg0_mf1ed9e30dcbe471d.getMaxLocalRawBrightness(arg1_mf1ed9e30dcbe471d, 10)
         : arg0_mf1ed9e30dcbe471d.getMaxLocalRawBrightness(arg1_mf1ed9e30dcbe471d);
      return local5_7_mf1ed9e30dcbe471d <= local3_2_mf1ed9e30dcbe471d.monsterSpawnLightTest().sample(arg2_mf1ed9e30dcbe471d);
   }

   @Override
   public void aiStep() {
      this.updateSwingTime();
      this.updateNoActionTime();
      super.aiStep();
   }
}
