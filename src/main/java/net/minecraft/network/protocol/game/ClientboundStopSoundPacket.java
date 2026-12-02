package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

public class ClientboundStopSoundPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundStopSoundPacket> STREAM_CODEC = Packet.codec(
      ClientboundStopSoundPacket::write, ClientboundStopSoundPacket::new
   );
   private static final int HAS_SOURCE = 1;
   private static final int HAS_SOUND = 2;
   @Nullable
   private final ResourceLocation name;
   @Nullable
   private final SoundSource source;

   @Override
   public PacketType<ClientboundStopSoundPacket> type() {
      return GamePacketTypes.CLIENTBOUND_STOP_SOUND;
   }

   @Nullable
   public ResourceLocation getName() {
      return this.name;
   }

   private void write(FriendlyByteBuf arg0_mea4636d8f615a08e) {
      if (this.source != null) {
         if (this.name != null) {
            arg0_mea4636d8f615a08e.writeByte(3);
            arg0_mea4636d8f615a08e.writeEnum(this.source);
            arg0_mea4636d8f615a08e.writeResourceLocation(this.name);
         } else {
            arg0_mea4636d8f615a08e.writeByte(1);
            arg0_mea4636d8f615a08e.writeEnum(this.source);
         }
      } else if (this.name != null) {
         arg0_mea4636d8f615a08e.writeByte(2);
         arg0_mea4636d8f615a08e.writeResourceLocation(this.name);
      } else {
         arg0_mea4636d8f615a08e.writeByte(0);
      }
   }

   public void handle(ClientGamePacketListener arg0_m3d979a6d5b6f5d4e) {
      arg0_m3d979a6d5b6f5d4e.handleStopSoundEvent(this);
   }

   private ClientboundStopSoundPacket(FriendlyByteBuf arg0_mc0de438fd66b3bdf) {
      int local2_1_mc0de438fd66b3bdf = arg0_mc0de438fd66b3bdf.readByte();
      if ((local2_1_mc0de438fd66b3bdf & 1) > 0) {
         this.source = arg0_mc0de438fd66b3bdf.readEnum(SoundSource.class);
      } else {
         this.source = null;
      }

      if ((local2_1_mc0de438fd66b3bdf & 2) > 0) {
         this.name = arg0_mc0de438fd66b3bdf.readResourceLocation();
      } else {
         this.name = null;
      }
   }

   @Nullable
   public SoundSource getSource() {
      return this.source;
   }

   public ClientboundStopSoundPacket(@Nullable ResourceLocation arg0_maa77493fa6223700, @Nullable SoundSource arg1_maa77493fa6223700) {
      this.name = arg0_maa77493fa6223700;
      this.source = arg1_maa77493fa6223700;
   }
}
