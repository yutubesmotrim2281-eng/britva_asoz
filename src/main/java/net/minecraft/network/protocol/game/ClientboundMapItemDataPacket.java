package net.minecraft.network.protocol.game;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public record ClientboundMapItemDataPacket(
   MapId mapId, byte scale, boolean locked, Optional<List<MapDecoration>> decorations, Optional<MapItemSavedData.MapPatch> colorPatch
) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundMapItemDataPacket> STREAM_CODEC = StreamCodec.composite(
      MapId.STREAM_CODEC,
      ClientboundMapItemDataPacket::mapId,
      ByteBufCodecs.BYTE,
      ClientboundMapItemDataPacket::scale,
      ByteBufCodecs.BOOL,
      ClientboundMapItemDataPacket::locked,
      MapDecoration.STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs::optional),
      ClientboundMapItemDataPacket::decorations,
      MapItemSavedData.MapPatch.STREAM_CODEC,
      ClientboundMapItemDataPacket::colorPatch,
      ClientboundMapItemDataPacket::new
   );

   public ClientboundMapItemDataPacket(
      MapId arg0_m12c3cff28f5e7910,
      byte arg1_m12c3cff28f5e7910,
      boolean arg2_m12c3cff28f5e7910,
      @Nullable Collection<MapDecoration> arg3_m12c3cff28f5e7910,
      @Nullable MapItemSavedData.MapPatch arg4_m12c3cff28f5e7910
   ) {
      this(
         arg0_m12c3cff28f5e7910,
         arg1_m12c3cff28f5e7910,
         arg2_m12c3cff28f5e7910,
         arg3_m12c3cff28f5e7910 != null ? Optional.of(List.copyOf(arg3_m12c3cff28f5e7910)) : Optional.empty(),
         Optional.ofNullable(arg4_m12c3cff28f5e7910)
      );
   }

   public void handle(ClientGamePacketListener arg0_m30dca63a1e9903bf) {
      arg0_m30dca63a1e9903bf.handleMapItemData(this);
   }

   @Override
   public PacketType<ClientboundMapItemDataPacket> type() {
      return GamePacketTypes.CLIENTBOUND_MAP_ITEM_DATA;
   }

   public void applyToMap(MapItemSavedData arg0_m1698250a7f728506) {
      this.decorations.ifPresent(arg0_m1698250a7f728506::addClientSideDecorations);
      this.colorPatch.ifPresent(arg1_mebba964bb20d40fe -> arg1_mebba964bb20d40fe.applyToMap(arg0_m1698250a7f728506));
   }
}
