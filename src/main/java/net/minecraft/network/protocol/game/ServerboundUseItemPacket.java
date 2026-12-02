package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.InteractionHand;

public class ServerboundUseItemPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundUseItemPacket> STREAM_CODEC = Packet.codec(
      ServerboundUseItemPacket::write, ServerboundUseItemPacket::new
   );
   private final InteractionHand hand;
   private final int sequence;
   private final float yRot;
   private final float xRot;

   private ServerboundUseItemPacket(FriendlyByteBuf arg0_mabf1c886345cef94) {
      this.hand = arg0_mabf1c886345cef94.readEnum(InteractionHand.class);
      this.sequence = arg0_mabf1c886345cef94.readVarInt();
      this.yRot = arg0_mabf1c886345cef94.readFloat();
      this.xRot = arg0_mabf1c886345cef94.readFloat();
   }

   public ServerboundUseItemPacket(
      InteractionHand arg0_me4c1f39d31c3ea67, int arg1_me4c1f39d31c3ea67, float arg2_me4c1f39d31c3ea67, float arg3_me4c1f39d31c3ea67
   ) {
      this.hand = arg0_me4c1f39d31c3ea67;
      this.sequence = arg1_me4c1f39d31c3ea67;
      this.yRot = arg2_me4c1f39d31c3ea67;
      this.xRot = arg3_me4c1f39d31c3ea67;
   }

   @Override
   public PacketType<ServerboundUseItemPacket> type() {
      return GamePacketTypes.SERVERBOUND_USE_ITEM;
   }

   public void handle(ServerGamePacketListener arg0_mb68d5807996f43ed) {
      arg0_mb68d5807996f43ed.handleUseItem(this);
   }

   public int getSequence() {
      return this.sequence;
   }

   public InteractionHand getHand() {
      return this.hand;
   }

   public float getYRot() {
      return this.yRot;
   }

   private void write(FriendlyByteBuf arg0_m971ca1cd5cff76d1) {
      arg0_m971ca1cd5cff76d1.writeEnum(this.hand);
      arg0_m971ca1cd5cff76d1.writeVarInt(this.sequence);
      arg0_m971ca1cd5cff76d1.writeFloat(this.yRot);
      arg0_m971ca1cd5cff76d1.writeFloat(this.xRot);
   }

   public float getXRot() {
      return this.xRot;
   }
}
