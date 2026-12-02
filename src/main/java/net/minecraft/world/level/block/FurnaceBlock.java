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
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class FurnaceBlock extends AbstractFurnaceBlock {
   public static final MapCodec<FurnaceBlock> CODEC = simpleCodec(FurnaceBlock::new);

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m35c45d11892572c1, BlockState arg1_m35c45d11892572c1) {
      return new FurnaceBlockEntity(arg0_m35c45d11892572c1, arg1_m35c45d11892572c1);
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m8b572c99fb760d85, BlockState arg1_m8b572c99fb760d85, BlockEntityType<T> arg2_m8b572c99fb760d85
   ) {
      return createFurnaceTicker(arg0_m8b572c99fb760d85, arg2_m8b572c99fb760d85, BlockEntityType.FURNACE);
   }

   @Override
   protected void openContainer(Level arg0_m09857c0a13395674, BlockPos arg1_m09857c0a13395674, Player arg2_m09857c0a13395674) {
      BlockEntity local4_1_m09857c0a13395674 = arg0_m09857c0a13395674.getBlockEntity(arg1_m09857c0a13395674);
      if (local4_1_m09857c0a13395674 instanceof FurnaceBlockEntity) {
         arg2_m09857c0a13395674.openMenu((MenuProvider)local4_1_m09857c0a13395674);
         arg2_m09857c0a13395674.awardStat(Stats.INTERACT_WITH_FURNACE);
      }
   }

   protected FurnaceBlock(BlockBehaviour.Properties arg0_m3b2b2b57407d190b) {
      super(arg0_m3b2b2b57407d190b);
   }

   @Override
   public MapCodec<FurnaceBlock> codec() {
      return CODEC;
   }

   @Override
   public void animateTick(
      BlockState arg0_m630ebf8fd7136660, Level arg1_m630ebf8fd7136660, BlockPos arg2_m630ebf8fd7136660, RandomSource arg3_m630ebf8fd7136660
   ) {
      if (arg0_m630ebf8fd7136660.getValue(LIT)) {
         double local5_1_m630ebf8fd7136660 = arg2_m630ebf8fd7136660.getX() + 0.5;
         double local7_2_m630ebf8fd7136660 = arg2_m630ebf8fd7136660.getY();
         double local9_3_m630ebf8fd7136660 = arg2_m630ebf8fd7136660.getZ() + 0.5;
         if (arg3_m630ebf8fd7136660.nextDouble() < 0.1) {
            arg1_m630ebf8fd7136660.playLocalSound(
               local5_1_m630ebf8fd7136660,
               local7_2_m630ebf8fd7136660,
               local9_3_m630ebf8fd7136660,
               SoundEvents.FURNACE_FIRE_CRACKLE,
               SoundSource.BLOCKS,
               1.0F,
               1.0F,
               false
            );
         }

         Direction local11_5_m630ebf8fd7136660 = arg0_m630ebf8fd7136660.getValue(FACING);
         Direction.Axis local12_6_m630ebf8fd7136660 = local11_5_m630ebf8fd7136660.getAxis();
         double local13_7_m630ebf8fd7136660 = 0.52;
         double local15_8_m630ebf8fd7136660 = arg3_m630ebf8fd7136660.nextDouble() * 0.6 - 0.3;
         double local17_11_m630ebf8fd7136660 = local12_6_m630ebf8fd7136660 == Direction.Axis.X
            ? local11_5_m630ebf8fd7136660.getStepX() * 0.52
            : local15_8_m630ebf8fd7136660;
         double local19_12_m630ebf8fd7136660 = arg3_m630ebf8fd7136660.nextDouble() * 6.0 / 16.0;
         double local21_15_m630ebf8fd7136660 = local12_6_m630ebf8fd7136660 == Direction.Axis.Z
            ? local11_5_m630ebf8fd7136660.getStepZ() * 0.52
            : local15_8_m630ebf8fd7136660;
         arg1_m630ebf8fd7136660.addParticle(
            ParticleTypes.SMOKE,
            local5_1_m630ebf8fd7136660 + local17_11_m630ebf8fd7136660,
            local7_2_m630ebf8fd7136660 + local19_12_m630ebf8fd7136660,
            local9_3_m630ebf8fd7136660 + local21_15_m630ebf8fd7136660,
            0.0,
            0.0,
            0.0
         );
         arg1_m630ebf8fd7136660.addParticle(
            ParticleTypes.FLAME,
            local5_1_m630ebf8fd7136660 + local17_11_m630ebf8fd7136660,
            local7_2_m630ebf8fd7136660 + local19_12_m630ebf8fd7136660,
            local9_3_m630ebf8fd7136660 + local21_15_m630ebf8fd7136660,
            0.0,
            0.0,
            0.0
         );
      }
   }
}
