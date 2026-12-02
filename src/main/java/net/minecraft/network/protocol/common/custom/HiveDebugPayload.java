package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record HiveDebugPayload(HiveDebugPayload.HiveInfo hiveInfo) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, HiveDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(HiveDebugPayload::write, HiveDebugPayload::new);
   public static final CustomPacketPayload.Type<HiveDebugPayload> TYPE = CustomPacketPayload.createType("debug/hive");

   @Override
   public CustomPacketPayload.Type<HiveDebugPayload> type() {
      return TYPE;
   }

   private void write(FriendlyByteBuf var1) {
      this.hiveInfo.write(var1);
   }

   private HiveDebugPayload(FriendlyByteBuf var1) {
      this(new HiveDebugPayload.HiveInfo(var1));
   }

   public record HiveInfo(BlockPos pos, String hiveType, int occupantCount, int honeyLevel, boolean sedated) {
      public void write(FriendlyByteBuf arg0_m1531fc28d1dd1f79) {
         arg0_m1531fc28d1dd1f79.writeBlockPos(this.pos);
         arg0_m1531fc28d1dd1f79.writeUtf(this.hiveType);
         arg0_m1531fc28d1dd1f79.writeInt(this.occupantCount);
         arg0_m1531fc28d1dd1f79.writeInt(this.honeyLevel);
         arg0_m1531fc28d1dd1f79.writeBoolean(this.sedated);
      }

      public HiveInfo(FriendlyByteBuf arg0_m2b2d5e1838edf23a) {
         this(
            arg0_m2b2d5e1838edf23a.readBlockPos(),
            arg0_m2b2d5e1838edf23a.readUtf(),
            arg0_m2b2d5e1838edf23a.readInt(),
            arg0_m2b2d5e1838edf23a.readInt(),
            arg0_m2b2d5e1838edf23a.readBoolean()
         );
      }
   }
}
