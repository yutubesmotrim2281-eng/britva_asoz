package net.minecraft.network.protocol.game;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record ClientboundLoginPacket(
   int playerId,
   boolean hardcore,
   Set<ResourceKey<Level>> levels,
   int maxPlayers,
   int chunkRadius,
   int simulationDistance,
   boolean reducedDebugInfo,
   boolean showDeathScreen,
   boolean doLimitedCrafting,
   CommonPlayerSpawnInfo commonPlayerSpawnInfo,
   boolean enforcesSecureChat
) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundLoginPacket> STREAM_CODEC = Packet.codec(
      ClientboundLoginPacket::write, ClientboundLoginPacket::new
   );

   private void write(RegistryFriendlyByteBuf arg0_mceefca8ab61e5826) {
      arg0_mceefca8ab61e5826.writeInt(this.playerId);
      arg0_mceefca8ab61e5826.writeBoolean(this.hardcore);
      arg0_mceefca8ab61e5826.writeCollection(this.levels, FriendlyByteBuf::writeResourceKey);
      arg0_mceefca8ab61e5826.writeVarInt(this.maxPlayers);
      arg0_mceefca8ab61e5826.writeVarInt(this.chunkRadius);
      arg0_mceefca8ab61e5826.writeVarInt(this.simulationDistance);
      arg0_mceefca8ab61e5826.writeBoolean(this.reducedDebugInfo);
      arg0_mceefca8ab61e5826.writeBoolean(this.showDeathScreen);
      arg0_mceefca8ab61e5826.writeBoolean(this.doLimitedCrafting);
      this.commonPlayerSpawnInfo.write(arg0_mceefca8ab61e5826);
      arg0_mceefca8ab61e5826.writeBoolean(this.enforcesSecureChat);
   }

   public void handle(ClientGamePacketListener arg0_mbdc70a8875303ff0) {
      arg0_mbdc70a8875303ff0.handleLogin(this);
   }

   private ClientboundLoginPacket(RegistryFriendlyByteBuf arg0_md7c001dcec55bd24) {
      this(
         arg0_md7c001dcec55bd24.readInt(),
         arg0_md7c001dcec55bd24.readBoolean(),
         arg0_md7c001dcec55bd24.readCollection(
            Sets::newHashSetWithExpectedSize, arg0_ma492fcad492cab42 -> arg0_ma492fcad492cab42.readResourceKey(Registries.DIMENSION)
         ),
         arg0_md7c001dcec55bd24.readVarInt(),
         arg0_md7c001dcec55bd24.readVarInt(),
         arg0_md7c001dcec55bd24.readVarInt(),
         arg0_md7c001dcec55bd24.readBoolean(),
         arg0_md7c001dcec55bd24.readBoolean(),
         arg0_md7c001dcec55bd24.readBoolean(),
         new CommonPlayerSpawnInfo(arg0_md7c001dcec55bd24),
         arg0_md7c001dcec55bd24.readBoolean()
      );
   }

   @Override
   public PacketType<ClientboundLoginPacket> type() {
      return GamePacketTypes.CLIENTBOUND_LOGIN;
   }
}
