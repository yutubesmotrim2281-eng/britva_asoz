package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record WorldGenAttemptDebugPayload(BlockPos pos, float scale, float red, float green, float blue, float alpha) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, WorldGenAttemptDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(
      WorldGenAttemptDebugPayload::write, WorldGenAttemptDebugPayload::new
   );
   public static final CustomPacketPayload.Type<WorldGenAttemptDebugPayload> TYPE = CustomPacketPayload.createType("debug/worldgen_attempt");

   private WorldGenAttemptDebugPayload(FriendlyByteBuf arg0_m3572ac333f2dc873) {
      this(
         arg0_m3572ac333f2dc873.readBlockPos(),
         arg0_m3572ac333f2dc873.readFloat(),
         arg0_m3572ac333f2dc873.readFloat(),
         arg0_m3572ac333f2dc873.readFloat(),
         arg0_m3572ac333f2dc873.readFloat(),
         arg0_m3572ac333f2dc873.readFloat()
      );
   }

   private void write(FriendlyByteBuf arg0_m3756971292d6a1e8) {
      arg0_m3756971292d6a1e8.writeBlockPos(this.pos);
      arg0_m3756971292d6a1e8.writeFloat(this.scale);
      arg0_m3756971292d6a1e8.writeFloat(this.red);
      arg0_m3756971292d6a1e8.writeFloat(this.green);
      arg0_m3756971292d6a1e8.writeFloat(this.blue);
      arg0_m3756971292d6a1e8.writeFloat(this.alpha);
   }

   @Override
   public CustomPacketPayload.Type<WorldGenAttemptDebugPayload> type() {
      return TYPE;
   }
}
