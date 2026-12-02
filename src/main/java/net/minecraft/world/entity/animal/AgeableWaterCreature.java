package net.minecraft.world.entity.animal;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.PathType;

public abstract class AgeableWaterCreature extends AgeableMob {
   @Override
   public int getBaseExperienceReward(ServerLevel arg0_m191659a1780ff5d3) {
      return 1 + this.random.nextInt(3);
   }

   @Override
   public int getAmbientSoundInterval() {
      return 120;
   }

   protected void handleAirSupply(int arg0_mb200258d9d5d01b0) {
      if (this.isAlive() && !this.isInWaterOrBubble()) {
         this.setAirSupply(arg0_mb200258d9d5d01b0 - 1);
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
   public boolean checkSpawnObstruction(LevelReader arg0_m920548b4eba9da12) {
      return arg0_m920548b4eba9da12.isUnobstructed(this);
   }

   @Override
   public boolean isPushedByFluid() {
      return false;
   }

   @Override
   public void baseTick() {
      int local1_1_m8a543ca6e8b92dc0 = this.getAirSupply();
      super.baseTick();
      this.handleAirSupply(local1_1_m8a543ca6e8b92dc0);
   }

   protected AgeableWaterCreature(EntityType<? extends AgeableWaterCreature> arg0_mc13a7f69649f4d4f, Level arg1_mc13a7f69649f4d4f) {
      super(arg0_mc13a7f69649f4d4f, arg1_mc13a7f69649f4d4f);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
   }

   public static boolean checkSurfaceAgeableWaterCreatureSpawnRules(
      EntityType<? extends AgeableWaterCreature> arg0_m9a48f4e816f43412,
      LevelAccessor arg1_m9a48f4e816f43412,
      EntitySpawnReason arg2_m9a48f4e816f43412,
      BlockPos arg3_m9a48f4e816f43412,
      RandomSource arg4_m9a48f4e816f43412
   ) {
      int local5_1_m9a48f4e816f43412 = arg1_m9a48f4e816f43412.getSeaLevel();
      int local6_2_m9a48f4e816f43412 = local5_1_m9a48f4e816f43412 - 13;
      return arg3_m9a48f4e816f43412.getY() >= local6_2_m9a48f4e816f43412
         && arg3_m9a48f4e816f43412.getY() <= local5_1_m9a48f4e816f43412
         && arg1_m9a48f4e816f43412.getFluidState(arg3_m9a48f4e816f43412.below()).is(FluidTags.WATER)
         && arg1_m9a48f4e816f43412.getBlockState(arg3_m9a48f4e816f43412.above()).is(Blocks.WATER);
   }
}
