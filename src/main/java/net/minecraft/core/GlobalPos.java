package net.minecraft.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record GlobalPos(ResourceKey<Level> dimension, BlockPos pos) {
   public static final MapCodec<GlobalPos> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m4ad1e1563c75ea5c -> arg0_m4ad1e1563c75ea5c.group(
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(GlobalPos::dimension), BlockPos.CODEC.fieldOf("pos").forGetter(GlobalPos::pos)
         )
         .apply(arg0_m4ad1e1563c75ea5c, GlobalPos::of)
   );
   public static final Codec<GlobalPos> CODEC = MAP_CODEC.codec();
   public static final StreamCodec<ByteBuf, GlobalPos> STREAM_CODEC = StreamCodec.composite(
      ResourceKey.streamCodec(Registries.DIMENSION), GlobalPos::dimension, BlockPos.STREAM_CODEC, GlobalPos::pos, GlobalPos::of
   );

   public static GlobalPos of(ResourceKey<Level> arg0_md63cdc412362bfcf, BlockPos arg1_md63cdc412362bfcf) {
      return new GlobalPos(arg0_md63cdc412362bfcf, arg1_md63cdc412362bfcf);
   }

   @Override
   public String toString() {
      return this.dimension + " " + this.pos;
   }

   public boolean isCloseEnough(ResourceKey<Level> arg0_m4cf31851a86001e3, BlockPos arg1_m4cf31851a86001e3, int arg2_m4cf31851a86001e3) {
      return this.dimension.equals(arg0_m4cf31851a86001e3) && this.pos.distChessboard(arg1_m4cf31851a86001e3) <= arg2_m4cf31851a86001e3;
   }
}
