package net.minecraft.network.protocol.game;

import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

public class ClientboundSoundEntityPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSoundEntityPacket> STREAM_CODEC = Packet.codec(
      ClientboundSoundEntityPacket::write, ClientboundSoundEntityPacket::new
   );
   private final Holder<SoundEvent> sound;
   private final SoundSource source;
   private final int id;
   private final float volume;
   private final float pitch;
   private final long seed;

   public int getId() {
      return this.id;
   }

   public Holder<SoundEvent> getSound() {
      return this.sound;
   }

   private void write(RegistryFriendlyByteBuf arg0_m088e9d5cc9af3926) {
      SoundEvent.STREAM_CODEC.encode(arg0_m088e9d5cc9af3926, this.sound);
      arg0_m088e9d5cc9af3926.writeEnum(this.source);
      arg0_m088e9d5cc9af3926.writeVarInt(this.id);
      arg0_m088e9d5cc9af3926.writeFloat(this.volume);
      arg0_m088e9d5cc9af3926.writeFloat(this.pitch);
      arg0_m088e9d5cc9af3926.writeLong(this.seed);
   }

   private ClientboundSoundEntityPacket(RegistryFriendlyByteBuf arg0_ma4a095db0ee0daba) {
      this.sound = SoundEvent.STREAM_CODEC.decode(arg0_ma4a095db0ee0daba);
      this.source = arg0_ma4a095db0ee0daba.readEnum(SoundSource.class);
      this.id = arg0_ma4a095db0ee0daba.readVarInt();
      this.volume = arg0_ma4a095db0ee0daba.readFloat();
      this.pitch = arg0_ma4a095db0ee0daba.readFloat();
      this.seed = arg0_ma4a095db0ee0daba.readLong();
   }

   @Override
   public PacketType<ClientboundSoundEntityPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SOUND_ENTITY;
   }

   public float getPitch() {
      return this.pitch;
   }

   public long getSeed() {
      return this.seed;
   }

   public float getVolume() {
      return this.volume;
   }

   public SoundSource getSource() {
      return this.source;
   }

   public void handle(ClientGamePacketListener arg0_m5043deea219cdeae) {
      arg0_m5043deea219cdeae.handleSoundEntityEvent(this);
   }

   public ClientboundSoundEntityPacket(
      Holder<SoundEvent> arg0_m185a37ea34305814,
      SoundSource arg1_m185a37ea34305814,
      Entity arg2_m185a37ea34305814,
      float arg3_m185a37ea34305814,
      float arg4_m185a37ea34305814,
      long arg5_m185a37ea34305814
   ) {
      this.sound = arg0_m185a37ea34305814;
      this.source = arg1_m185a37ea34305814;
      this.id = arg2_m185a37ea34305814.getId();
      this.volume = arg3_m185a37ea34305814;
      this.pitch = arg4_m185a37ea34305814;
      this.seed = arg5_m185a37ea34305814;
   }
}
