package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record PoiAddedDebugPayload(BlockPos pos, String poiType, int freeTicketCount) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, PoiAddedDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(
      PoiAddedDebugPayload::write, PoiAddedDebugPayload::new
   );
   public static final CustomPacketPayload.Type<PoiAddedDebugPayload> TYPE = CustomPacketPayload.createType("debug/poi_added");

   private void write(FriendlyByteBuf arg0_m5bc4b40dad316acc) {
      arg0_m5bc4b40dad316acc.writeBlockPos(this.pos);
      arg0_m5bc4b40dad316acc.writeUtf(this.poiType);
      arg0_m5bc4b40dad316acc.writeInt(this.freeTicketCount);
   }

   @Override
   public CustomPacketPayload.Type<PoiAddedDebugPayload> type() {
      return TYPE;
   }

   private PoiAddedDebugPayload(FriendlyByteBuf arg0_mf910bb2eaf712f31) {
      this(arg0_mf910bb2eaf712f31.readBlockPos(), arg0_mf910bb2eaf712f31.readUtf(), arg0_mf910bb2eaf712f31.readInt());
   }
}
