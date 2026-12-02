package net.minecraft.network.protocol.game;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.item.trading.MerchantOffers;

public class ClientboundMerchantOffersPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundMerchantOffersPacket> STREAM_CODEC = Packet.codec(
      ClientboundMerchantOffersPacket::write, ClientboundMerchantOffersPacket::new
   );
   private final int containerId;
   private final MerchantOffers offers;
   private final int villagerLevel;
   private final int villagerXp;
   private final boolean showProgress;
   private final boolean canRestock;

   public MerchantOffers getOffers() {
      return this.offers;
   }

   public void handle(ClientGamePacketListener arg0_me7ea7d4cae8458d1) {
      arg0_me7ea7d4cae8458d1.handleMerchantOffers(this);
   }

   private ClientboundMerchantOffersPacket(RegistryFriendlyByteBuf arg0_m2022dc7cc42b6e59) {
      this.containerId = arg0_m2022dc7cc42b6e59.readContainerId();
      this.offers = MerchantOffers.STREAM_CODEC.decode(arg0_m2022dc7cc42b6e59);
      this.villagerLevel = arg0_m2022dc7cc42b6e59.readVarInt();
      this.villagerXp = arg0_m2022dc7cc42b6e59.readVarInt();
      this.showProgress = arg0_m2022dc7cc42b6e59.readBoolean();
      this.canRestock = arg0_m2022dc7cc42b6e59.readBoolean();
   }

   public boolean showProgress() {
      return this.showProgress;
   }

   public ClientboundMerchantOffersPacket(
      int arg0_m54271468250d6964,
      MerchantOffers arg1_m54271468250d6964,
      int arg2_m54271468250d6964,
      int arg3_m54271468250d6964,
      boolean arg4_m54271468250d6964,
      boolean arg5_m54271468250d6964
   ) {
      this.containerId = arg0_m54271468250d6964;
      this.offers = arg1_m54271468250d6964.copy();
      this.villagerLevel = arg2_m54271468250d6964;
      this.villagerXp = arg3_m54271468250d6964;
      this.showProgress = arg4_m54271468250d6964;
      this.canRestock = arg5_m54271468250d6964;
   }

   public int getVillagerXp() {
      return this.villagerXp;
   }

   @Override
   public PacketType<ClientboundMerchantOffersPacket> type() {
      return GamePacketTypes.CLIENTBOUND_MERCHANT_OFFERS;
   }

   public int getContainerId() {
      return this.containerId;
   }

   public int getVillagerLevel() {
      return this.villagerLevel;
   }

   private void write(RegistryFriendlyByteBuf arg0_ma20be2469df54c28) {
      arg0_ma20be2469df54c28.writeContainerId(this.containerId);
      MerchantOffers.STREAM_CODEC.encode(arg0_ma20be2469df54c28, this.offers);
      arg0_ma20be2469df54c28.writeVarInt(this.villagerLevel);
      arg0_ma20be2469df54c28.writeVarInt(this.villagerXp);
      arg0_ma20be2469df54c28.writeBoolean(this.showProgress);
      arg0_ma20be2469df54c28.writeBoolean(this.canRestock);
   }

   public boolean canRestock() {
      return this.canRestock;
   }
}
