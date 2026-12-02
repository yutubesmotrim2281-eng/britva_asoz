package net.minecraft.world.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;

public class RemoveBlockGoal extends MoveToBlockGoal {
   private final Block blockToRemove;
   private final Mob removerMob;
   private int ticksSinceReachedGoal;
   private static final int WAIT_AFTER_BLOCK_FOUND = 20;

   public void playBreakSound(Level arg0_mce31b610f93cd56f, BlockPos arg1_mce31b610f93cd56f) {
   }

   public RemoveBlockGoal(Block arg0_m64b76248dc2a0806, PathfinderMob arg1_m64b76248dc2a0806, double arg2_m64b76248dc2a0806, int arg3_m64b76248dc2a0806) {
      super(arg1_m64b76248dc2a0806, arg2_m64b76248dc2a0806, 24, arg3_m64b76248dc2a0806);
      this.blockToRemove = arg0_m64b76248dc2a0806;
      this.removerMob = arg1_m64b76248dc2a0806;
   }

   @Override
   public void stop() {
      super.stop();
      this.removerMob.fallDistance = 1.0F;
   }

   public void playDestroyProgressSound(LevelAccessor arg0_m109280b9b7ad64cb, BlockPos arg1_m109280b9b7ad64cb) {
   }

   @Nullable
   private BlockPos getPosWithBlock(BlockPos arg0_m1a6e09f775bae68a, BlockGetter arg1_m1a6e09f775bae68a) {
      if (arg1_m1a6e09f775bae68a.getBlockState(arg0_m1a6e09f775bae68a).is(this.blockToRemove)) {
         return arg0_m1a6e09f775bae68a;
      }

      BlockPos[] local3_2_m1a6e09f775bae68a = new BlockPos[]{
         arg0_m1a6e09f775bae68a.below(),
         arg0_m1a6e09f775bae68a.west(),
         arg0_m1a6e09f775bae68a.east(),
         arg0_m1a6e09f775bae68a.north(),
         arg0_m1a6e09f775bae68a.south(),
         arg0_m1a6e09f775bae68a.below().below()
      };

      for (BlockPos local7_4_m1a6e09f775bae68a : local3_2_m1a6e09f775bae68a) {
         if (arg1_m1a6e09f775bae68a.getBlockState(local7_4_m1a6e09f775bae68a).is(this.blockToRemove)) {
            return local7_4_m1a6e09f775bae68a;
         }
      }

      return null;
   }

   @Override
   public void tick() {
      super.tick();
      Level local1_1_m63a7dbce98a376b4 = this.removerMob.level();
      BlockPos local2_2_m63a7dbce98a376b4 = this.removerMob.blockPosition();
      BlockPos local3_3_m63a7dbce98a376b4 = this.getPosWithBlock(local2_2_m63a7dbce98a376b4, local1_1_m63a7dbce98a376b4);
      RandomSource local4_4_m63a7dbce98a376b4 = this.removerMob.getRandom();
      if (this.isReachedTarget() && local3_3_m63a7dbce98a376b4 != null) {
         if (this.ticksSinceReachedGoal > 0) {
            Vec3 local5_5_m63a7dbce98a376b4 = this.removerMob.getDeltaMovement();
            this.removerMob.setDeltaMovement(local5_5_m63a7dbce98a376b4.x, 0.3, local5_5_m63a7dbce98a376b4.z);
            if (!local1_1_m63a7dbce98a376b4.isClientSide) {
               double local6_6_m63a7dbce98a376b4 = 0.08;
               ((ServerLevel)local1_1_m63a7dbce98a376b4)
                  .sendParticles(
                     new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.EGG)),
                     local3_3_m63a7dbce98a376b4.getX() + 0.5,
                     local3_3_m63a7dbce98a376b4.getY() + 0.7,
                     local3_3_m63a7dbce98a376b4.getZ() + 0.5,
                     3,
                     (local4_4_m63a7dbce98a376b4.nextFloat() - 0.5) * 0.08,
                     (local4_4_m63a7dbce98a376b4.nextFloat() - 0.5) * 0.08,
                     (local4_4_m63a7dbce98a376b4.nextFloat() - 0.5) * 0.08,
                     0.15F
                  );
            }
         }

         if (this.ticksSinceReachedGoal % 2 == 0) {
            Vec3 local5_8_m63a7dbce98a376b4 = this.removerMob.getDeltaMovement();
            this.removerMob.setDeltaMovement(local5_8_m63a7dbce98a376b4.x, -0.3, local5_8_m63a7dbce98a376b4.z);
            if (this.ticksSinceReachedGoal % 6 == 0) {
               this.playDestroyProgressSound(local1_1_m63a7dbce98a376b4, this.blockPos);
            }
         }

         if (this.ticksSinceReachedGoal > 60) {
            local1_1_m63a7dbce98a376b4.removeBlock(local3_3_m63a7dbce98a376b4, false);
            if (!local1_1_m63a7dbce98a376b4.isClientSide) {
               for (int local5_10_m63a7dbce98a376b4 = 0; local5_10_m63a7dbce98a376b4 < 20; local5_10_m63a7dbce98a376b4++) {
                  double local6_11_m63a7dbce98a376b4 = local4_4_m63a7dbce98a376b4.nextGaussian() * 0.02;
                  double local8_12_m63a7dbce98a376b4 = local4_4_m63a7dbce98a376b4.nextGaussian() * 0.02;
                  double local10_13_m63a7dbce98a376b4 = local4_4_m63a7dbce98a376b4.nextGaussian() * 0.02;
                  ((ServerLevel)local1_1_m63a7dbce98a376b4)
                     .sendParticles(
                        ParticleTypes.POOF,
                        local3_3_m63a7dbce98a376b4.getX() + 0.5,
                        local3_3_m63a7dbce98a376b4.getY(),
                        local3_3_m63a7dbce98a376b4.getZ() + 0.5,
                        1,
                        local6_11_m63a7dbce98a376b4,
                        local8_12_m63a7dbce98a376b4,
                        local10_13_m63a7dbce98a376b4,
                        0.15F
                     );
               }

               this.playBreakSound(local1_1_m63a7dbce98a376b4, local3_3_m63a7dbce98a376b4);
            }
         }

         this.ticksSinceReachedGoal++;
      }
   }

   @Override
   public boolean canUse() {
      if (!getServerLevel(this.removerMob).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         return false;
      } else if (this.nextStartTick > 0) {
         this.nextStartTick--;
         return false;
      } else if (this.findNearestBlock()) {
         this.nextStartTick = reducedTickDelay(20);
         return true;
      } else {
         this.nextStartTick = this.nextStartTick(this.mob);
         return false;
      }
   }

   @Override
   protected boolean isValidTarget(LevelReader arg0_m252ed09b9464b563, BlockPos arg1_m252ed09b9464b563) {
      ChunkAccess local3_1_m252ed09b9464b563 = arg0_m252ed09b9464b563.getChunk(
         SectionPos.blockToSectionCoord(arg1_m252ed09b9464b563.getX()), SectionPos.blockToSectionCoord(arg1_m252ed09b9464b563.getZ()), ChunkStatus.FULL, false
      );
      return local3_1_m252ed09b9464b563 == null
         ? false
         : local3_1_m252ed09b9464b563.getBlockState(arg1_m252ed09b9464b563).is(this.blockToRemove)
            && local3_1_m252ed09b9464b563.getBlockState(arg1_m252ed09b9464b563.above()).isAir()
            && local3_1_m252ed09b9464b563.getBlockState(arg1_m252ed09b9464b563.above(2)).isAir();
   }

   @Override
   public void start() {
      super.start();
      this.ticksSinceReachedGoal = 0;
   }
}
