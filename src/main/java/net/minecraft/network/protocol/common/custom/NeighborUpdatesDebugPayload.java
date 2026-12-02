package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record NeighborUpdatesDebugPayload(long time, BlockPos pos) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, NeighborUpdatesDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(
      NeighborUpdatesDebugPayload::write, NeighborUpdatesDebugPayload::new
   );
   public static final CustomPacketPayload.Type<NeighborUpdatesDebugPayload> TYPE = CustomPacketPayload.createType("debug/neighbors_update");

   @Override
   public CustomPacketPayload.Type<NeighborUpdatesDebugPayload> type() {
      return TYPE;
   }

   private void write(FriendlyByteBuf arg0_m10b6b2cc135c13e1) {
      arg0_m10b6b2cc135c13e1.writeVarLong(this.time);
      arg0_m10b6b2cc135c13e1.writeBlockPos(this.pos);
   }

   private NeighborUpdatesDebugPayload(FriendlyByteBuf arg0_m38c985fba8c6d4a8) {
      this(arg0_m38c985fba8c6d4a8.readVarLong(), arg0_m38c985fba8c6d4a8.readBlockPos());
   }
}
