package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundSetTitlesAnimationPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSetTitlesAnimationPacket> STREAM_CODEC = Packet.codec(
      ClientboundSetTitlesAnimationPacket::write, ClientboundSetTitlesAnimationPacket::new
   );
   private final int fadeIn;
   private final int stay;
   private final int fadeOut;

   public int getFadeOut() {
      return this.fadeOut;
   }

   public void handle(ClientGamePacketListener arg0_m1399fa452ca413a9) {
      arg0_m1399fa452ca413a9.setTitlesAnimation(this);
   }

   private ClientboundSetTitlesAnimationPacket(FriendlyByteBuf arg0_m7e988c990a827d3d) {
      this.fadeIn = arg0_m7e988c990a827d3d.readInt();
      this.stay = arg0_m7e988c990a827d3d.readInt();
      this.fadeOut = arg0_m7e988c990a827d3d.readInt();
   }

   public ClientboundSetTitlesAnimationPacket(int arg0_mfadf458d36790512, int arg1_mfadf458d36790512, int arg2_mfadf458d36790512) {
      this.fadeIn = arg0_mfadf458d36790512;
      this.stay = arg1_mfadf458d36790512;
      this.fadeOut = arg2_mfadf458d36790512;
   }

   private void write(FriendlyByteBuf arg0_m1075e40189fe2da2) {
      arg0_m1075e40189fe2da2.writeInt(this.fadeIn);
      arg0_m1075e40189fe2da2.writeInt(this.stay);
      arg0_m1075e40189fe2da2.writeInt(this.fadeOut);
   }

   public int getFadeIn() {
      return this.fadeIn;
   }

   @Override
   public PacketType<ClientboundSetTitlesAnimationPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_TITLES_ANIMATION;
   }

   public int getStay() {
      return this.stay;
   }
}
