package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundSetHealthPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSetHealthPacket> STREAM_CODEC = Packet.codec(
      ClientboundSetHealthPacket::write, ClientboundSetHealthPacket::new
   );
   private final float health;
   private final int food;
   private final float saturation;

   public float getSaturation() {
      return this.saturation;
   }

   public int getFood() {
      return this.food;
   }

   private void write(FriendlyByteBuf arg0_maa348df35966b6cb) {
      arg0_maa348df35966b6cb.writeFloat(this.health);
      arg0_maa348df35966b6cb.writeVarInt(this.food);
      arg0_maa348df35966b6cb.writeFloat(this.saturation);
   }

   public void handle(ClientGamePacketListener arg0_m9b7d5490a7f8df4b) {
      arg0_m9b7d5490a7f8df4b.handleSetHealth(this);
   }

   public float getHealth() {
      return this.health;
   }

   @Override
   public PacketType<ClientboundSetHealthPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_HEALTH;
   }

   public ClientboundSetHealthPacket(float arg0_me6474ee54363d299, int arg1_me6474ee54363d299, float arg2_me6474ee54363d299) {
      this.health = arg0_me6474ee54363d299;
      this.food = arg1_me6474ee54363d299;
      this.saturation = arg2_me6474ee54363d299;
   }

   private ClientboundSetHealthPacket(FriendlyByteBuf arg0_mf5083fc8d51c63d1) {
      this.health = arg0_mf5083fc8d51c63d1.readFloat();
      this.food = arg0_mf5083fc8d51c63d1.readVarInt();
      this.saturation = arg0_mf5083fc8d51c63d1.readFloat();
   }
}
