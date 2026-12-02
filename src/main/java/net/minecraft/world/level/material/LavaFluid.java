package net.minecraft.world.level.material;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

public abstract class LavaFluid extends FlowingFluid {
   public static final float MIN_LEVEL_CUTOFF = 0.44444445F;

   @Nullable
   @Override
   public ParticleOptions getDripParticle() {
      return ParticleTypes.DRIPPING_LAVA;
   }

   @Override
   public int getSlopeFindDistance(LevelReader arg0_mcd43ac3342edd14e) {
      return arg0_mcd43ac3342edd14e.dimensionType().ultraWarm() ? 4 : 2;
   }

   private boolean hasFlammableNeighbours(LevelReader arg0_m1b588a10fc2633d8, BlockPos arg1_m1b588a10fc2633d8) {
      for (Direction local6_2_m1b588a10fc2633d8 : Direction.values()) {
         if (this.isFlammable(arg0_m1b588a10fc2633d8, arg1_m1b588a10fc2633d8.relative(local6_2_m1b588a10fc2633d8))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void animateTick(
      Level arg0_m307f5683051f50a8, BlockPos arg1_m307f5683051f50a8, FluidState arg2_m307f5683051f50a8, RandomSource arg3_m307f5683051f50a8
   ) {
      BlockPos local5_1_m307f5683051f50a8 = arg1_m307f5683051f50a8.above();
      if (arg0_m307f5683051f50a8.getBlockState(local5_1_m307f5683051f50a8).isAir()
         && !arg0_m307f5683051f50a8.getBlockState(local5_1_m307f5683051f50a8).isSolidRender()) {
         if (arg3_m307f5683051f50a8.nextInt(100) == 0) {
            double local6_2_m307f5683051f50a8 = arg1_m307f5683051f50a8.getX() + arg3_m307f5683051f50a8.nextDouble();
            double local8_3_m307f5683051f50a8 = arg1_m307f5683051f50a8.getY() + 1.0;
            double local10_4_m307f5683051f50a8 = arg1_m307f5683051f50a8.getZ() + arg3_m307f5683051f50a8.nextDouble();
            arg0_m307f5683051f50a8.addParticle(
               ParticleTypes.LAVA, local6_2_m307f5683051f50a8, local8_3_m307f5683051f50a8, local10_4_m307f5683051f50a8, 0.0, 0.0, 0.0
            );
            arg0_m307f5683051f50a8.playLocalSound(
               local6_2_m307f5683051f50a8,
               local8_3_m307f5683051f50a8,
               local10_4_m307f5683051f50a8,
               SoundEvents.LAVA_POP,
               SoundSource.BLOCKS,
               0.2F + arg3_m307f5683051f50a8.nextFloat() * 0.2F,
               0.9F + arg3_m307f5683051f50a8.nextFloat() * 0.15F,
               false
            );
         }

         if (arg3_m307f5683051f50a8.nextInt(200) == 0) {
            arg0_m307f5683051f50a8.playLocalSound(
               arg1_m307f5683051f50a8.getX(),
               arg1_m307f5683051f50a8.getY(),
               arg1_m307f5683051f50a8.getZ(),
               SoundEvents.LAVA_AMBIENT,
               SoundSource.BLOCKS,
               0.2F + arg3_m307f5683051f50a8.nextFloat() * 0.2F,
               0.9F + arg3_m307f5683051f50a8.nextFloat() * 0.15F,
               false
            );
         }
      }
   }

   @Override
   public int getDropOff(LevelReader arg0_mcfd37bca7d561b35) {
      return arg0_mcfd37bca7d561b35.dimensionType().ultraWarm() ? 1 : 2;
   }

   @Override
   protected void spreadTo(
      LevelAccessor arg0_mba1a4b691fdbc050,
      BlockPos arg1_mba1a4b691fdbc050,
      BlockState arg2_mba1a4b691fdbc050,
      Direction arg3_mba1a4b691fdbc050,
      FluidState arg4_mba1a4b691fdbc050
   ) {
      if (arg3_mba1a4b691fdbc050 == Direction.DOWN) {
         FluidState local6_1_mba1a4b691fdbc050 = arg0_mba1a4b691fdbc050.getFluidState(arg1_mba1a4b691fdbc050);
         if (this.is(FluidTags.LAVA) && local6_1_mba1a4b691fdbc050.is(FluidTags.WATER)) {
            if (arg2_mba1a4b691fdbc050.getBlock() instanceof LiquidBlock) {
               arg0_mba1a4b691fdbc050.setBlock(arg1_mba1a4b691fdbc050, Blocks.STONE.defaultBlockState(), 3);
            }

            this.fizz(arg0_mba1a4b691fdbc050, arg1_mba1a4b691fdbc050);
            return;
         }
      }

      super.spreadTo(arg0_mba1a4b691fdbc050, arg1_mba1a4b691fdbc050, arg2_mba1a4b691fdbc050, arg3_mba1a4b691fdbc050, arg4_mba1a4b691fdbc050);
   }

   @Override
   public Fluid getSource() {
      return Fluids.LAVA;
   }

   @Override
   public int getSpreadDelay(
      Level arg0_mf5f7da72624133e3, BlockPos arg1_mf5f7da72624133e3, FluidState arg2_mf5f7da72624133e3, FluidState arg3_mf5f7da72624133e3
   ) {
      int local5_1_mf5f7da72624133e3 = this.getTickDelay(arg0_mf5f7da72624133e3);
      if (!arg2_mf5f7da72624133e3.isEmpty()
         && !arg3_mf5f7da72624133e3.isEmpty()
         && !arg2_mf5f7da72624133e3.getValue(FALLING)
         && !arg3_mf5f7da72624133e3.getValue(FALLING)
         && arg3_mf5f7da72624133e3.getHeight(arg0_mf5f7da72624133e3, arg1_mf5f7da72624133e3)
            > arg2_mf5f7da72624133e3.getHeight(arg0_mf5f7da72624133e3, arg1_mf5f7da72624133e3)
         && arg0_mf5f7da72624133e3.getRandom().nextInt(4) != 0) {
         local5_1_mf5f7da72624133e3 *= 4;
      }

      return local5_1_mf5f7da72624133e3;
   }

   @Override
   protected void beforeDestroyingBlock(LevelAccessor arg0_m1f50f49dc6134a53, BlockPos arg1_m1f50f49dc6134a53, BlockState arg2_m1f50f49dc6134a53) {
      this.fizz(arg0_m1f50f49dc6134a53, arg1_m1f50f49dc6134a53);
   }

   @Override
   public boolean canBeReplacedWith(
      FluidState arg0_m07f61fe573fd67b8,
      BlockGetter arg1_m07f61fe573fd67b8,
      BlockPos arg2_m07f61fe573fd67b8,
      Fluid arg3_m07f61fe573fd67b8,
      Direction arg4_m07f61fe573fd67b8
   ) {
      return arg0_m07f61fe573fd67b8.getHeight(arg1_m07f61fe573fd67b8, arg2_m07f61fe573fd67b8) >= 0.44444445F && arg3_m07f61fe573fd67b8.is(FluidTags.WATER);
   }

   @Override
   protected float getExplosionResistance() {
      return 100.0F;
   }

   @Override
   public Item getBucket() {
      return Items.LAVA_BUCKET;
   }

   @Override
   public boolean isSame(Fluid arg0_m53e1f54fc72234a8) {
      return arg0_m53e1f54fc72234a8 == Fluids.LAVA || arg0_m53e1f54fc72234a8 == Fluids.FLOWING_LAVA;
   }

   @Override
   public void randomTick(
      ServerLevel arg0_m2cb04b6aec0dc678, BlockPos arg1_m2cb04b6aec0dc678, FluidState arg2_m2cb04b6aec0dc678, RandomSource arg3_m2cb04b6aec0dc678
   ) {
      if (arg0_m2cb04b6aec0dc678.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
         int local5_1_m2cb04b6aec0dc678 = arg3_m2cb04b6aec0dc678.nextInt(3);
         if (local5_1_m2cb04b6aec0dc678 > 0) {
            BlockPos local6_2_m2cb04b6aec0dc678 = arg1_m2cb04b6aec0dc678;

            for (int local7_3_m2cb04b6aec0dc678 = 0; local7_3_m2cb04b6aec0dc678 < local5_1_m2cb04b6aec0dc678; local7_3_m2cb04b6aec0dc678++) {
               local6_2_m2cb04b6aec0dc678 = local6_2_m2cb04b6aec0dc678.offset(arg3_m2cb04b6aec0dc678.nextInt(3) - 1, 1, arg3_m2cb04b6aec0dc678.nextInt(3) - 1);
               if (!arg0_m2cb04b6aec0dc678.isLoaded(local6_2_m2cb04b6aec0dc678)) {
                  return;
               }

               BlockState local8_5_m2cb04b6aec0dc678 = arg0_m2cb04b6aec0dc678.getBlockState(local6_2_m2cb04b6aec0dc678);
               if (local8_5_m2cb04b6aec0dc678.isAir()) {
                  if (this.hasFlammableNeighbours(arg0_m2cb04b6aec0dc678, local6_2_m2cb04b6aec0dc678)) {
                     arg0_m2cb04b6aec0dc678.setBlockAndUpdate(
                        local6_2_m2cb04b6aec0dc678, BaseFireBlock.getState(arg0_m2cb04b6aec0dc678, local6_2_m2cb04b6aec0dc678)
                     );
                     return;
                  }
               } else if (local8_5_m2cb04b6aec0dc678.blocksMotion()) {
                  return;
               }
            }
         } else {
            for (int local6_10_m2cb04b6aec0dc678 = 0; local6_10_m2cb04b6aec0dc678 < 3; local6_10_m2cb04b6aec0dc678++) {
               BlockPos local7_11_m2cb04b6aec0dc678 = arg1_m2cb04b6aec0dc678.offset(
                  arg3_m2cb04b6aec0dc678.nextInt(3) - 1, 0, arg3_m2cb04b6aec0dc678.nextInt(3) - 1
               );
               if (!arg0_m2cb04b6aec0dc678.isLoaded(local7_11_m2cb04b6aec0dc678)) {
                  return;
               }

               if (arg0_m2cb04b6aec0dc678.isEmptyBlock(local7_11_m2cb04b6aec0dc678.above())
                  && this.isFlammable(arg0_m2cb04b6aec0dc678, local7_11_m2cb04b6aec0dc678)) {
                  arg0_m2cb04b6aec0dc678.setBlockAndUpdate(
                     local7_11_m2cb04b6aec0dc678.above(), BaseFireBlock.getState(arg0_m2cb04b6aec0dc678, local7_11_m2cb04b6aec0dc678)
                  );
               }
            }
         }
      }
   }

   @Override
   public int getTickDelay(LevelReader arg0_m4e4cf85af67dd08d) {
      return arg0_m4e4cf85af67dd08d.dimensionType().ultraWarm() ? 10 : 30;
   }

   private boolean isFlammable(LevelReader arg0_m10724f53c972c8ce, BlockPos arg1_m10724f53c972c8ce) {
      return arg0_m10724f53c972c8ce.isInsideBuildHeight(arg1_m10724f53c972c8ce.getY()) && !arg0_m10724f53c972c8ce.hasChunkAt(arg1_m10724f53c972c8ce)
         ? false
         : arg0_m10724f53c972c8ce.getBlockState(arg1_m10724f53c972c8ce).ignitedByLava();
   }

   @Override
   public Optional<SoundEvent> getPickupSound() {
      return Optional.of(SoundEvents.BUCKET_FILL_LAVA);
   }

   @Override
   protected boolean canConvertToSource(ServerLevel arg0_m35e8f0fdff74aa02) {
      return arg0_m35e8f0fdff74aa02.getGameRules().getBoolean(GameRules.RULE_LAVA_SOURCE_CONVERSION);
   }

   private void fizz(LevelAccessor arg0_m528f9b0abfcd2287, BlockPos arg1_m528f9b0abfcd2287) {
      arg0_m528f9b0abfcd2287.levelEvent(1501, arg1_m528f9b0abfcd2287, 0);
   }

   @Override
   public BlockState createLegacyBlock(FluidState arg0_mfe212fd8cc4ffd69) {
      return Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(arg0_mfe212fd8cc4ffd69));
   }

   @Override
   protected boolean isRandomlyTicking() {
      return true;
   }

   @Override
   public Fluid getFlowing() {
      return Fluids.FLOWING_LAVA;
   }

   public static class Flowing extends LavaFluid {
      @Override
      protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> var1) {
         super.createFluidStateDefinition(var1);
         var1.add(LEVEL);
      }

      @Override
      public boolean isSource(FluidState var1) {
         return false;
      }

      @Override
      public int getAmount(FluidState var1) {
         return var1.getValue(LEVEL);
      }
   }

   public static class Source extends LavaFluid {
      @Override
      public int getAmount(FluidState var1) {
         return 8;
      }

      @Override
      public boolean isSource(FluidState var1) {
         return true;
      }
   }
}
