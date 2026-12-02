package net.minecraft.network.protocol.common.custom;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;

public record BreezeDebugPayload(BreezeDebugPayload.BreezeInfo breezeInfo) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, BreezeDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(
      BreezeDebugPayload::write, BreezeDebugPayload::new
   );
   public static final CustomPacketPayload.Type<BreezeDebugPayload> TYPE = CustomPacketPayload.createType("debug/breeze");

   @Override
   public CustomPacketPayload.Type<BreezeDebugPayload> type() {
      return TYPE;
   }

   private void write(FriendlyByteBuf var1) {
      this.breezeInfo.write(var1);
   }

   private BreezeDebugPayload(FriendlyByteBuf var1) {
      this(new BreezeDebugPayload.BreezeInfo(var1));
   }

   public record BreezeInfo(UUID uuid, int id, Integer attackTarget, BlockPos jumpTarget) {
      public String generateName() {
         return DebugEntityNameGenerator.getEntityName(this.uuid);
      }

      @Override
      public String toString() {
         return this.generateName();
      }

      public BreezeInfo(FriendlyByteBuf arg0_m77be6edfc8d100ce) {
         this(
            arg0_m77be6edfc8d100ce.readUUID(),
            arg0_m77be6edfc8d100ce.readInt(),
            arg0_m77be6edfc8d100ce.readNullable(FriendlyByteBuf::readInt),
            arg0_m77be6edfc8d100ce.readNullable(BlockPos.STREAM_CODEC)
         );
      }

      public void write(FriendlyByteBuf arg0_mefa9e5f09121d1c6) {
         arg0_mefa9e5f09121d1c6.writeUUID(this.uuid);
         arg0_mefa9e5f09121d1c6.writeInt(this.id);
         arg0_mefa9e5f09121d1c6.writeNullable(this.attackTarget, FriendlyByteBuf::writeInt);
         arg0_mefa9e5f09121d1c6.writeNullable(this.jumpTarget, BlockPos.STREAM_CODEC);
      }
   }
}
