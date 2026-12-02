package net.minecraft.network.protocol.game;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceLocation;

public class ClientboundUpdateAdvancementsPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateAdvancementsPacket> STREAM_CODEC = Packet.codec(
      ClientboundUpdateAdvancementsPacket::write, ClientboundUpdateAdvancementsPacket::new
   );
   private final boolean reset;
   private final List<AdvancementHolder> added;
   private final Set<ResourceLocation> removed;
   private final Map<ResourceLocation, AdvancementProgress> progress;

   public List<AdvancementHolder> getAdded() {
      return this.added;
   }

   public Map<ResourceLocation, AdvancementProgress> getProgress() {
      return this.progress;
   }

   public boolean shouldReset() {
      return this.reset;
   }

   public Set<ResourceLocation> getRemoved() {
      return this.removed;
   }

   @Override
   public PacketType<ClientboundUpdateAdvancementsPacket> type() {
      return GamePacketTypes.CLIENTBOUND_UPDATE_ADVANCEMENTS;
   }

   public void handle(ClientGamePacketListener arg0_m322e4b0c2c8861c6) {
      arg0_m322e4b0c2c8861c6.handleUpdateAdvancementsPacket(this);
   }

   private void write(RegistryFriendlyByteBuf arg0_m1585cfbf14013c99) {
      arg0_m1585cfbf14013c99.writeBoolean(this.reset);
      AdvancementHolder.LIST_STREAM_CODEC.encode(arg0_m1585cfbf14013c99, this.added);
      arg0_m1585cfbf14013c99.writeCollection(this.removed, FriendlyByteBuf::writeResourceLocation);
      arg0_m1585cfbf14013c99.writeMap(
         this.progress,
         FriendlyByteBuf::writeResourceLocation,
         (arg0_mdc0d7901455d6f52, arg1_mdc0d7901455d6f52) -> arg1_mdc0d7901455d6f52.serializeToNetwork(arg0_mdc0d7901455d6f52)
      );
   }

   private ClientboundUpdateAdvancementsPacket(RegistryFriendlyByteBuf arg0_m7049d2a4c8008609) {
      this.reset = arg0_m7049d2a4c8008609.readBoolean();
      this.added = AdvancementHolder.LIST_STREAM_CODEC.decode(arg0_m7049d2a4c8008609);
      this.removed = arg0_m7049d2a4c8008609.readCollection(Sets::newLinkedHashSetWithExpectedSize, FriendlyByteBuf::readResourceLocation);
      this.progress = arg0_m7049d2a4c8008609.readMap(FriendlyByteBuf::readResourceLocation, AdvancementProgress::fromNetwork);
   }

   public ClientboundUpdateAdvancementsPacket(
      boolean arg0_m105540cf2b7cede2,
      Collection<AdvancementHolder> arg1_m105540cf2b7cede2,
      Set<ResourceLocation> arg2_m105540cf2b7cede2,
      Map<ResourceLocation, AdvancementProgress> arg3_m105540cf2b7cede2
   ) {
      this.reset = arg0_m105540cf2b7cede2;
      this.added = List.copyOf(arg1_m105540cf2b7cede2);
      this.removed = Set.copyOf(arg2_m105540cf2b7cede2);
      this.progress = Map.copyOf(arg3_m105540cf2b7cede2);
   }
}
