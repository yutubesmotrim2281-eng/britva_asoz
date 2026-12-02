package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class GlowLichenBlock extends MultifaceSpreadeableBlock implements BonemealableBlock {
   public static final MapCodec<GlowLichenBlock> CODEC = simpleCodec(GlowLichenBlock::new);
   private final MultifaceSpreader spreader = new MultifaceSpreader(this);

   @Override
   public void performBonemeal(
      ServerLevel arg0_m791ddda0ebe37af2, RandomSource arg1_m791ddda0ebe37af2, BlockPos arg2_m791ddda0ebe37af2, BlockState arg3_m791ddda0ebe37af2
   ) {
      this.spreader.spreadFromRandomFaceTowardRandomDirection(arg3_m791ddda0ebe37af2, arg0_m791ddda0ebe37af2, arg2_m791ddda0ebe37af2, arg1_m791ddda0ebe37af2);
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_m261070ad81cb0690) {
      return arg0_m261070ad81cb0690.getFluidState().isEmpty();
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_mb33fa778103086a5, BlockPos arg1_mb33fa778103086a5, BlockState arg2_mb33fa778103086a5) {
      return Direction.stream()
         .anyMatch(
            arg3_m7126dbd4751de44c -> this.spreader
               .canSpreadInAnyDirection(arg2_mb33fa778103086a5, arg0_mb33fa778103086a5, arg1_mb33fa778103086a5, arg3_m7126dbd4751de44c.getOpposite())
         );
   }

   @Override
   public MapCodec<GlowLichenBlock> codec() {
      return CODEC;
   }

   @Override
   public MultifaceSpreader getSpreader() {
      return this.spreader;
   }

   public GlowLichenBlock(BlockBehaviour.Properties arg0_m599a6ce7c424af89) {
      super(arg0_m599a6ce7c424af89);
   }

   public static ToIntFunction<BlockState> emission(int arg0_m34cf382508ea091e) {
      return arg1_m49952fabd883123d -> MultifaceBlock.hasAnyFace(arg1_m49952fabd883123d) ? arg0_m34cf382508ea091e : 0;
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m12678daa165b0868, RandomSource arg1_m12678daa165b0868, BlockPos arg2_m12678daa165b0868, BlockState arg3_m12678daa165b0868
   ) {
      return true;
   }
}
