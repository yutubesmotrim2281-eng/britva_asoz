package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;

public class ServerboundUseItemOnPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundUseItemOnPacket> STREAM_CODEC = Packet.codec(
      ServerboundUseItemOnPacket::write, ServerboundUseItemOnPacket::new
   );
   private final BlockHitResult blockHit;
   private final InteractionHand hand;
   private final int sequence;

   public InteractionHand getHand() {
      return this.hand;
   }

   public void handle(ServerGamePacketListener arg0_m0d076c9e3ef4cbb4) {
      arg0_m0d076c9e3ef4cbb4.handleUseItemOn(this);
   }

   public int getSequence() {
      return this.sequence;
   }

   public BlockHitResult getHitResult() {
      return this.blockHit;
   }

   public ServerboundUseItemOnPacket(InteractionHand arg0_mb6af05b721832768, BlockHitResult arg1_mb6af05b721832768, int arg2_mb6af05b721832768) {
      this.hand = arg0_mb6af05b721832768;
      this.blockHit = arg1_mb6af05b721832768;
      this.sequence = arg2_mb6af05b721832768;
   }

   private void write(FriendlyByteBuf arg0_m61a6582d53e3c788) {
      arg0_m61a6582d53e3c788.writeEnum(this.hand);
      arg0_m61a6582d53e3c788.writeBlockHitResult(this.blockHit);
      arg0_m61a6582d53e3c788.writeVarInt(this.sequence);
   }

   @Override
   public PacketType<ServerboundUseItemOnPacket> type() {
      return GamePacketTypes.SERVERBOUND_USE_ITEM_ON;
   }

   private ServerboundUseItemOnPacket(FriendlyByteBuf arg0_m831f3e4634ad7c93) {
      this.hand = arg0_m831f3e4634ad7c93.readEnum(InteractionHand.class);
      this.blockHit = arg0_m831f3e4634ad7c93.readBlockHitResult();
      this.sequence = arg0_m831f3e4634ad7c93.readVarInt();
   }
}
