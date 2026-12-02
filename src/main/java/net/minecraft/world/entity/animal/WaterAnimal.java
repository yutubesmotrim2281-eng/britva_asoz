package net.minecraft.world.entity.animal;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.PathType;

public abstract class WaterAnimal extends PathfinderMob {
   public static final int AMBIENT_SOUND_INTERVAL = 120;

   public static boolean checkSurfaceWaterAnimalSpawnRules(
      EntityType<? extends WaterAnimal> arg0_mf0bdb2eb88d35546,
      LevelAccessor arg1_mf0bdb2eb88d35546,
      EntitySpawnReason arg2_mf0bdb2eb88d35546,
      BlockPos arg3_mf0bdb2eb88d35546,
      RandomSource arg4_mf0bdb2eb88d35546
   ) {
      int local5_1_mf0bdb2eb88d35546 = arg1_mf0bdb2eb88d35546.getSeaLevel();
      int local6_2_mf0bdb2eb88d35546 = local5_1_mf0bdb2eb88d35546 - 13;
      return arg3_mf0bdb2eb88d35546.getY() >= local6_2_mf0bdb2eb88d35546
         && arg3_mf0bdb2eb88d35546.getY() <= local5_1_mf0bdb2eb88d35546
         && arg1_mf0bdb2eb88d35546.getFluidState(arg3_mf0bdb2eb88d35546.below()).is(FluidTags.WATER)
         && arg1_mf0bdb2eb88d35546.getBlockState(arg3_mf0bdb2eb88d35546.above()).is(Blocks.WATER);
   }

   @Override
   public void baseTick() {
      int local1_1_m36bb72018fc71257 = this.getAirSupply();
      super.baseTick();
      this.handleAirSupply(local1_1_m36bb72018fc71257);
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_mb2a9a131216d8021) {
      return arg0_mb2a9a131216d8021.isUnobstructed(this);
   }

   protected WaterAnimal(EntityType<? extends WaterAnimal> arg0_m295b53f978c745f2, Level arg1_m295b53f978c745f2) {
      super(arg0_m295b53f978c745f2, arg1_m295b53f978c745f2);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
   }

   @Override
   public boolean isPushedByFluid() {
      return false;
   }

   protected void handleAirSupply(int arg0_mbfb76a9657ee8e9b) {
      if (this.isAlive() && !this.isInWaterOrBubble()) {
         this.setAirSupply(arg0_mbfb76a9657ee8e9b - 1);
         if (this.getAirSupply() == -20) {
            this.setAirSupply(0);
            this.hurt(this.damageSources().drown(), 2.0F);
         }
      } else {
         this.setAirSupply(300);
      }
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   @Override
   public int getAmbientSoundInterval() {
      return 120;
   }

   @Override
   protected int getBaseExperienceReward(ServerLevel arg0_mfc08e9af02b77533) {
      return 1 + this.random.nextInt(3);
   }
}
