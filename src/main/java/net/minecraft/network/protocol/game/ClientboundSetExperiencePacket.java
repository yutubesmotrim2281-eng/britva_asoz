package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundSetExperiencePacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSetExperiencePacket> STREAM_CODEC = Packet.codec(
      ClientboundSetExperiencePacket::write, ClientboundSetExperiencePacket::new
   );
   private final float experienceProgress;
   private final int totalExperience;
   private final int experienceLevel;

   public float getExperienceProgress() {
      return this.experienceProgress;
   }

   @Override
   public PacketType<ClientboundSetExperiencePacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_EXPERIENCE;
   }

   public void handle(ClientGamePacketListener arg0_m75655e3cbc328f9f) {
      arg0_m75655e3cbc328f9f.handleSetExperience(this);
   }

   private void write(FriendlyByteBuf arg0_m7732f936ac66363c) {
      arg0_m7732f936ac66363c.writeFloat(this.experienceProgress);
      arg0_m7732f936ac66363c.writeVarInt(this.experienceLevel);
      arg0_m7732f936ac66363c.writeVarInt(this.totalExperience);
   }

   private ClientboundSetExperiencePacket(FriendlyByteBuf arg0_m7f58cffd957eaacc) {
      this.experienceProgress = arg0_m7f58cffd957eaacc.readFloat();
      this.experienceLevel = arg0_m7f58cffd957eaacc.readVarInt();
      this.totalExperience = arg0_m7f58cffd957eaacc.readVarInt();
   }

   public int getExperienceLevel() {
      return this.experienceLevel;
   }

   public int getTotalExperience() {
      return this.totalExperience;
   }

   public ClientboundSetExperiencePacket(float arg0_m742fad4eff25eb8a, int arg1_m742fad4eff25eb8a, int arg2_m742fad4eff25eb8a) {
      this.experienceProgress = arg0_m742fad4eff25eb8a;
      this.totalExperience = arg1_m742fad4eff25eb8a;
      this.experienceLevel = arg2_m742fad4eff25eb8a;
   }
}
