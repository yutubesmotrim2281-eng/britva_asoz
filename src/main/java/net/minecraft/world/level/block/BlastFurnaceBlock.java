package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;

public class BlastFurnaceBlock extends AbstractFurnaceBlock {
   public static final MapCodec<BlastFurnaceBlock> CODEC = simpleCodec(BlastFurnaceBlock::new);

   @Override
   protected void openContainer(Level arg0_mb1a32c6b97b402ba, BlockPos arg1_mb1a32c6b97b402ba, Player arg2_mb1a32c6b97b402ba) {
      BlockEntity local4_1_mb1a32c6b97b402ba = arg0_mb1a32c6b97b402ba.getBlockEntity(arg1_mb1a32c6b97b402ba);
      if (local4_1_mb1a32c6b97b402ba instanceof net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity) {
         arg2_mb1a32c6b97b402ba.openMenu((MenuProvider)local4_1_mb1a32c6b97b402ba);
         arg2_mb1a32c6b97b402ba.awardStat(Stats.INTERACT_WITH_BLAST_FURNACE);
      }
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_ma4fbe5fcf98b4e68, BlockState arg1_ma4fbe5fcf98b4e68, BlockEntityType<T> arg2_ma4fbe5fcf98b4e68
   ) {
      return createFurnaceTicker(arg0_ma4fbe5fcf98b4e68, arg2_ma4fbe5fcf98b4e68, BlockEntityType.BLAST_FURNACE);
   }

   @Override
   public MapCodec<BlastFurnaceBlock> codec() {
      return CODEC;
   }

   protected BlastFurnaceBlock(BlockBehaviour.Properties arg0_md514a75d37634ac5) {
      super(arg0_md514a75d37634ac5);
   }

   @Override
   public void animateTick(
      BlockState arg0_m4d3069bbbe22d943, Level arg1_m4d3069bbbe22d943, BlockPos arg2_m4d3069bbbe22d943, RandomSource arg3_m4d3069bbbe22d943
   ) {
      if (arg0_m4d3069bbbe22d943.getValue(LIT)) {
         double local5_1_m4d3069bbbe22d943 = arg2_m4d3069bbbe22d943.getX() + 0.5;
         double local7_2_m4d3069bbbe22d943 = arg2_m4d3069bbbe22d943.getY();
         double local9_3_m4d3069bbbe22d943 = arg2_m4d3069bbbe22d943.getZ() + 0.5;
         if (arg3_m4d3069bbbe22d943.nextDouble() < 0.1) {
            arg1_m4d3069bbbe22d943.playLocalSound(
               local5_1_m4d3069bbbe22d943,
               local7_2_m4d3069bbbe22d943,
               local9_3_m4d3069bbbe22d943,
               SoundEvents.BLASTFURNACE_FIRE_CRACKLE,
               SoundSource.BLOCKS,
               1.0F,
               1.0F,
               false
            );
         }

         Direction local11_5_m4d3069bbbe22d943 = arg0_m4d3069bbbe22d943.getValue(FACING);
         Direction.Axis local12_6_m4d3069bbbe22d943 = local11_5_m4d3069bbbe22d943.getAxis();
         double local13_7_m4d3069bbbe22d943 = 0.52;
         double local15_8_m4d3069bbbe22d943 = arg3_m4d3069bbbe22d943.nextDouble() * 0.6 - 0.3;
         double local17_11_m4d3069bbbe22d943 = local12_6_m4d3069bbbe22d943 == Direction.Axis.X
            ? local11_5_m4d3069bbbe22d943.getStepX() * 0.52
            : local15_8_m4d3069bbbe22d943;
         double local19_12_m4d3069bbbe22d943 = arg3_m4d3069bbbe22d943.nextDouble() * 9.0 / 16.0;
         double local21_15_m4d3069bbbe22d943 = local12_6_m4d3069bbbe22d943 == Direction.Axis.Z
            ? local11_5_m4d3069bbbe22d943.getStepZ() * 0.52
            : local15_8_m4d3069bbbe22d943;
         arg1_m4d3069bbbe22d943.addParticle(
            ParticleTypes.SMOKE,
            local5_1_m4d3069bbbe22d943 + local17_11_m4d3069bbbe22d943,
            local7_2_m4d3069bbbe22d943 + local19_12_m4d3069bbbe22d943,
            local9_3_m4d3069bbbe22d943 + local21_15_m4d3069bbbe22d943,
            0.0,
            0.0,
            0.0
         );
      }
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m1da2353bd2c95b08, BlockState arg1_m1da2353bd2c95b08) {
      return new net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity(arg0_m1da2353bd2c95b08, arg1_m1da2353bd2c95b08);
   }
}
