package net.minecraft.world.level.levelgen.flat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;

public class FlatLayerInfo {
   public static final Codec<FlatLayerInfo> CODEC = RecordCodecBuilder.create(
      arg0_md0a83f26c4334f73 -> arg0_md0a83f26c4334f73.group(
            Codec.intRange(0, DimensionType.Y_SIZE).fieldOf("height").forGetter(FlatLayerInfo::getHeight),
            BuiltInRegistries.BLOCK
               .byNameCodec()
               .fieldOf("block")
               .orElse(Blocks.AIR)
               .forGetter(arg0_me48d4dfb2b7b6163 -> arg0_me48d4dfb2b7b6163.getBlockState().getBlock())
         )
         .apply(arg0_md0a83f26c4334f73, FlatLayerInfo::new)
   );
   private final Block block;
   private final int height;

   public BlockState getBlockState() {
      return this.block.defaultBlockState();
   }

   @Override
   public String toString() {
      return (this.height != 1 ? this.height + "*" : "") + BuiltInRegistries.BLOCK.getKey(this.block);
   }

   public FlatLayerInfo(int arg0_mfa7814a1de52fa0d, Block arg1_mfa7814a1de52fa0d) {
      this.height = arg0_mfa7814a1de52fa0d;
      this.block = arg1_mfa7814a1de52fa0d;
   }

   public int getHeight() {
      return this.height;
   }
}
