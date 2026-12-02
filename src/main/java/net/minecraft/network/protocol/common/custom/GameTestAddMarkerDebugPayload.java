package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record GameTestAddMarkerDebugPayload(BlockPos pos, int color, String text, int durationMs) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, GameTestAddMarkerDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(
      GameTestAddMarkerDebugPayload::write, GameTestAddMarkerDebugPayload::new
   );
   public static final CustomPacketPayload.Type<GameTestAddMarkerDebugPayload> TYPE = CustomPacketPayload.createType("debug/game_test_add_marker");

   private void write(FriendlyByteBuf arg0_mba8a09856dfb6cfa) {
      arg0_mba8a09856dfb6cfa.writeBlockPos(this.pos);
      arg0_mba8a09856dfb6cfa.writeInt(this.color);
      arg0_mba8a09856dfb6cfa.writeUtf(this.text);
      arg0_mba8a09856dfb6cfa.writeInt(this.durationMs);
   }

   @Override
   public CustomPacketPayload.Type<GameTestAddMarkerDebugPayload> type() {
      return TYPE;
   }

   private GameTestAddMarkerDebugPayload(FriendlyByteBuf arg0_m66da4892bf5a679c) {
      this(arg0_m66da4892bf5a679c.readBlockPos(), arg0_m66da4892bf5a679c.readInt(), arg0_m66da4892bf5a679c.readUtf(), arg0_m66da4892bf5a679c.readInt());
   }
}
