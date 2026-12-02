package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public abstract class FallingBlock extends Block implements Fallable {
   @Override
   protected BlockState updateShape(
      BlockState arg0_m23055baba0ae8ecd,
      LevelReader arg1_m23055baba0ae8ecd,
      ScheduledTickAccess arg2_m23055baba0ae8ecd,
      BlockPos arg3_m23055baba0ae8ecd,
      Direction arg4_m23055baba0ae8ecd,
      BlockPos arg5_m23055baba0ae8ecd,
      BlockState arg6_m23055baba0ae8ecd,
      RandomSource arg7_m23055baba0ae8ecd
   ) {
      arg2_m23055baba0ae8ecd.scheduleTick(arg3_m23055baba0ae8ecd, this, this.getDelayAfterPlace());
      return super.updateShape(
         arg0_m23055baba0ae8ecd,
         arg1_m23055baba0ae8ecd,
         arg2_m23055baba0ae8ecd,
         arg3_m23055baba0ae8ecd,
         arg4_m23055baba0ae8ecd,
         arg5_m23055baba0ae8ecd,
         arg6_m23055baba0ae8ecd,
         arg7_m23055baba0ae8ecd
      );
   }

   @Override
   protected abstract MapCodec<? extends FallingBlock> codec();

   protected int getDelayAfterPlace() {
      return 2;
   }

   @Override
   protected void tick(
      BlockState arg0_ma703e18bf8d13c19, ServerLevel arg1_ma703e18bf8d13c19, BlockPos arg2_ma703e18bf8d13c19, RandomSource arg3_ma703e18bf8d13c19
   ) {
      if (isFree(arg1_ma703e18bf8d13c19.getBlockState(arg2_ma703e18bf8d13c19.below())) && arg2_ma703e18bf8d13c19.getY() >= arg1_ma703e18bf8d13c19.getMinY()) {
         FallingBlockEntity local5_1_ma703e18bf8d13c19 = FallingBlockEntity.fall(arg1_ma703e18bf8d13c19, arg2_ma703e18bf8d13c19, arg0_ma703e18bf8d13c19);
         this.falling(local5_1_ma703e18bf8d13c19);
      }
   }

   public int getDustColor(BlockState arg0_mb5e8b84c68cda42b, BlockGetter arg1_mb5e8b84c68cda42b, BlockPos arg2_mb5e8b84c68cda42b) {
      return -16777216;
   }

   public static boolean isFree(BlockState arg0_m685392d64d3fc8a1) {
      return arg0_m685392d64d3fc8a1.isAir()
         || arg0_m685392d64d3fc8a1.is(BlockTags.FIRE)
         || arg0_m685392d64d3fc8a1.liquid()
         || arg0_m685392d64d3fc8a1.canBeReplaced();
   }

   @Override
   protected void onPlace(
      BlockState arg0_m38a0449493a64a8f,
      Level arg1_m38a0449493a64a8f,
      BlockPos arg2_m38a0449493a64a8f,
      BlockState arg3_m38a0449493a64a8f,
      boolean arg4_m38a0449493a64a8f
   ) {
      arg1_m38a0449493a64a8f.scheduleTick(arg2_m38a0449493a64a8f, this, this.getDelayAfterPlace());
   }

   @Override
   public void animateTick(
      BlockState arg0_mc70f16c8ab1d8220, Level arg1_mc70f16c8ab1d8220, BlockPos arg2_mc70f16c8ab1d8220, RandomSource arg3_mc70f16c8ab1d8220
   ) {
      if (arg3_mc70f16c8ab1d8220.nextInt(16) == 0) {
         BlockPos local5_1_mc70f16c8ab1d8220 = arg2_mc70f16c8ab1d8220.below();
         if (isFree(arg1_mc70f16c8ab1d8220.getBlockState(local5_1_mc70f16c8ab1d8220))) {
            ParticleUtils.spawnParticleBelow(
               arg1_mc70f16c8ab1d8220,
               arg2_mc70f16c8ab1d8220,
               arg3_mc70f16c8ab1d8220,
               new BlockParticleOption(ParticleTypes.FALLING_DUST, arg0_mc70f16c8ab1d8220)
            );
         }
      }
   }

   public FallingBlock(BlockBehaviour.Properties arg0_m40cecbca9b5dcaac) {
      super(arg0_m40cecbca9b5dcaac);
   }

   protected void falling(FallingBlockEntity arg0_m48c834ca778daf19) {
   }
}
