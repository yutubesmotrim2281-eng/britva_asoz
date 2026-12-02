package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record PoiTicketCountDebugPayload(BlockPos pos, int freeTicketCount) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, PoiTicketCountDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(
      PoiTicketCountDebugPayload::write, PoiTicketCountDebugPayload::new
   );
   public static final CustomPacketPayload.Type<PoiTicketCountDebugPayload> TYPE = CustomPacketPayload.createType("debug/poi_ticket_count");

   private void write(FriendlyByteBuf arg0_mf08fe74554b091ec) {
      arg0_mf08fe74554b091ec.writeBlockPos(this.pos);
      arg0_mf08fe74554b091ec.writeInt(this.freeTicketCount);
   }

   @Override
   public CustomPacketPayload.Type<PoiTicketCountDebugPayload> type() {
      return TYPE;
   }

   private PoiTicketCountDebugPayload(FriendlyByteBuf arg0_m4128bd1f93236264) {
      this(arg0_m4128bd1f93236264.readBlockPos(), arg0_m4128bd1f93236264.readInt());
   }
}
