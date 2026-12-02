package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.entity.SmokerBlockEntity;

public class SmokerBlock extends AbstractFurnaceBlock {
   public static final MapCodec<SmokerBlock> CODEC = simpleCodec(SmokerBlock::new);

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_ma5930aa48d8bf81a, BlockState arg1_ma5930aa48d8bf81a) {
      return new net.minecraft.world.level.block.entity.SmokerBlockEntity(arg0_ma5930aa48d8bf81a, arg1_ma5930aa48d8bf81a);
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_mc676489f3359b3be, BlockState arg1_mc676489f3359b3be, BlockEntityType<T> arg2_mc676489f3359b3be
   ) {
      return createFurnaceTicker(arg0_mc676489f3359b3be, arg2_mc676489f3359b3be, BlockEntityType.SMOKER);
   }

   @Override
   public MapCodec<SmokerBlock> codec() {
      return CODEC;
   }

   @Override
   public void animateTick(
      BlockState arg0_mb90f63fc6982f829, Level arg1_mb90f63fc6982f829, BlockPos arg2_mb90f63fc6982f829, RandomSource arg3_mb90f63fc6982f829
   ) {
      if (arg0_mb90f63fc6982f829.getValue(LIT)) {
         double local5_1_mb90f63fc6982f829 = arg2_mb90f63fc6982f829.getX() + 0.5;
         double local7_2_mb90f63fc6982f829 = arg2_mb90f63fc6982f829.getY();
         double local9_3_mb90f63fc6982f829 = arg2_mb90f63fc6982f829.getZ() + 0.5;
         if (arg3_mb90f63fc6982f829.nextDouble() < 0.1) {
            arg1_mb90f63fc6982f829.playLocalSound(
               local5_1_mb90f63fc6982f829,
               local7_2_mb90f63fc6982f829,
               local9_3_mb90f63fc6982f829,
               SoundEvents.SMOKER_SMOKE,
               SoundSource.BLOCKS,
               1.0F,
               1.0F,
               false
            );
         }

         arg1_mb90f63fc6982f829.addParticle(
            ParticleTypes.SMOKE, local5_1_mb90f63fc6982f829, local7_2_mb90f63fc6982f829 + 1.1, local9_3_mb90f63fc6982f829, 0.0, 0.0, 0.0
         );
      }
   }

   protected SmokerBlock(BlockBehaviour.Properties arg0_mce3ee9c9c514873d) {
      super(arg0_mce3ee9c9c514873d);
   }

   @Override
   protected void openContainer(Level arg0_m9e09fba3991c77e0, BlockPos arg1_m9e09fba3991c77e0, Player arg2_m9e09fba3991c77e0) {
      BlockEntity local4_1_m9e09fba3991c77e0 = arg0_m9e09fba3991c77e0.getBlockEntity(arg1_m9e09fba3991c77e0);
      if (local4_1_m9e09fba3991c77e0 instanceof net.minecraft.world.level.block.entity.SmokerBlockEntity) {
         arg2_m9e09fba3991c77e0.openMenu((MenuProvider)local4_1_m9e09fba3991c77e0);
         arg2_m9e09fba3991c77e0.awardStat(Stats.INTERACT_WITH_SMOKER);
      }
   }
}
