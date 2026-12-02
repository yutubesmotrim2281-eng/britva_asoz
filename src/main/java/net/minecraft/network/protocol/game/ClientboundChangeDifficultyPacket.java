package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.Difficulty;

public class ClientboundChangeDifficultyPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundChangeDifficultyPacket> STREAM_CODEC = Packet.codec(
      ClientboundChangeDifficultyPacket::write, ClientboundChangeDifficultyPacket::new
   );
   private final Difficulty difficulty;
   private final boolean locked;

   public boolean isLocked() {
      return this.locked;
   }

   private ClientboundChangeDifficultyPacket(FriendlyByteBuf arg0_ma5c197c4114427c0) {
      this.difficulty = Difficulty.byId(arg0_ma5c197c4114427c0.readUnsignedByte());
      this.locked = arg0_ma5c197c4114427c0.readBoolean();
   }

   private void write(FriendlyByteBuf arg0_m60d439efb386f188) {
      arg0_m60d439efb386f188.writeByte(this.difficulty.getId());
      arg0_m60d439efb386f188.writeBoolean(this.locked);
   }

   public Difficulty getDifficulty() {
      return this.difficulty;
   }

   public void handle(ClientGamePacketListener arg0_m6106ac9d77e19a25) {
      arg0_m6106ac9d77e19a25.handleChangeDifficulty(this);
   }

   @Override
   public PacketType<ClientboundChangeDifficultyPacket> type() {
      return GamePacketTypes.CLIENTBOUND_CHANGE_DIFFICULTY;
   }

   public ClientboundChangeDifficultyPacket(Difficulty arg0_m34dcb00b7b2ecbbf, boolean arg1_m34dcb00b7b2ecbbf) {
      this.difficulty = arg0_m34dcb00b7b2ecbbf;
      this.locked = arg1_m34dcb00b7b2ecbbf;
   }
}
