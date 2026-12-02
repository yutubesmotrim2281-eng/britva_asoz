package net.minecraft.network.protocol.game;

import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class ClientboundSoundPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSoundPacket> STREAM_CODEC = Packet.codec(
      ClientboundSoundPacket::write, ClientboundSoundPacket::new
   );
   public static final float LOCATION_ACCURACY = 8.0F;
   private final Holder<SoundEvent> sound;
   private final SoundSource source;
   private final int x;
   private final int y;
   private final int z;
   private final float volume;
   private final float pitch;
   private final long seed;

   public double getX() {
      return this.x / 8.0F;
   }

   @Override
   public PacketType<ClientboundSoundPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SOUND;
   }

   public ClientboundSoundPacket(
      Holder<SoundEvent> arg0_me2f87c582a323487,
      SoundSource arg1_me2f87c582a323487,
      double arg2_me2f87c582a323487,
      double arg3_me2f87c582a323487,
      double arg4_me2f87c582a323487,
      float arg5_me2f87c582a323487,
      float arg6_me2f87c582a323487,
      long arg7_me2f87c582a323487
   ) {
      this.sound = arg0_me2f87c582a323487;
      this.source = arg1_me2f87c582a323487;
      this.x = (int)(arg2_me2f87c582a323487 * 8.0);
      this.y = (int)(arg3_me2f87c582a323487 * 8.0);
      this.z = (int)(arg4_me2f87c582a323487 * 8.0);
      this.volume = arg5_me2f87c582a323487;
      this.pitch = arg6_me2f87c582a323487;
      this.seed = arg7_me2f87c582a323487;
   }

   public SoundSource getSource() {
      return this.source;
   }

   public Holder<SoundEvent> getSound() {
      return this.sound;
   }

   private void write(RegistryFriendlyByteBuf arg0_mdb99189602e40461) {
      SoundEvent.STREAM_CODEC.encode(arg0_mdb99189602e40461, this.sound);
      arg0_mdb99189602e40461.writeEnum(this.source);
      arg0_mdb99189602e40461.writeInt(this.x);
      arg0_mdb99189602e40461.writeInt(this.y);
      arg0_mdb99189602e40461.writeInt(this.z);
      arg0_mdb99189602e40461.writeFloat(this.volume);
      arg0_mdb99189602e40461.writeFloat(this.pitch);
      arg0_mdb99189602e40461.writeLong(this.seed);
   }

   private ClientboundSoundPacket(RegistryFriendlyByteBuf arg0_m0bf10419f6030079) {
      this.sound = SoundEvent.STREAM_CODEC.decode(arg0_m0bf10419f6030079);
      this.source = arg0_m0bf10419f6030079.readEnum(SoundSource.class);
      this.x = arg0_m0bf10419f6030079.readInt();
      this.y = arg0_m0bf10419f6030079.readInt();
      this.z = arg0_m0bf10419f6030079.readInt();
      this.volume = arg0_m0bf10419f6030079.readFloat();
      this.pitch = arg0_m0bf10419f6030079.readFloat();
      this.seed = arg0_m0bf10419f6030079.readLong();
   }

   public long getSeed() {
      return this.seed;
   }

   public void handle(ClientGamePacketListener arg0_m12caf7ff0be8d3e5) {
      arg0_m12caf7ff0be8d3e5.handleSoundEvent(this);
   }

   public float getVolume() {
      return this.volume;
   }

   public float getPitch() {
      return this.pitch;
   }

   public double getZ() {
      return this.z / 8.0F;
   }

   public double getY() {
      return this.y / 8.0F;
   }
}
