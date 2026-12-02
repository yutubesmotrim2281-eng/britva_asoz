package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BlockStateProvider {
   public static final Codec<BlockStateProvider> CODEC = BuiltInRegistries.BLOCKSTATE_PROVIDER_TYPE
      .byNameCodec()
      .dispatch(BlockStateProvider::type, BlockStateProviderType::codec);

   protected abstract BlockStateProviderType<?> type();

   public static SimpleStateProvider simple(Block var0) {
      return new SimpleStateProvider(var0.defaultBlockState());
   }

   public abstract BlockState getState(RandomSource var1, BlockPos var2);

   public static SimpleStateProvider simple(BlockState var0) {
      return new SimpleStateProvider(var0);
   }
}
