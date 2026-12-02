package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.inventory.RecipeBookType;

public class ServerboundRecipeBookChangeSettingsPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundRecipeBookChangeSettingsPacket> STREAM_CODEC = Packet.codec(
      ServerboundRecipeBookChangeSettingsPacket::write, ServerboundRecipeBookChangeSettingsPacket::new
   );
   private final RecipeBookType bookType;
   private final boolean isOpen;
   private final boolean isFiltering;

   public void handle(ServerGamePacketListener arg0_m6881cb7e0fc091f0) {
      arg0_m6881cb7e0fc091f0.handleRecipeBookChangeSettingsPacket(this);
   }

   private ServerboundRecipeBookChangeSettingsPacket(FriendlyByteBuf arg0_m2e43f1aa95ae4740) {
      this.bookType = arg0_m2e43f1aa95ae4740.readEnum(RecipeBookType.class);
      this.isOpen = arg0_m2e43f1aa95ae4740.readBoolean();
      this.isFiltering = arg0_m2e43f1aa95ae4740.readBoolean();
   }

   public ServerboundRecipeBookChangeSettingsPacket(RecipeBookType arg0_m214d01411820f366, boolean arg1_m214d01411820f366, boolean arg2_m214d01411820f366) {
      this.bookType = arg0_m214d01411820f366;
      this.isOpen = arg1_m214d01411820f366;
      this.isFiltering = arg2_m214d01411820f366;
   }

   public RecipeBookType getBookType() {
      return this.bookType;
   }

   @Override
   public PacketType<ServerboundRecipeBookChangeSettingsPacket> type() {
      return GamePacketTypes.SERVERBOUND_RECIPE_BOOK_CHANGE_SETTINGS;
   }

   public boolean isFiltering() {
      return this.isFiltering;
   }

   private void write(FriendlyByteBuf arg0_m761cb8d0dadfb7a8) {
      arg0_m761cb8d0dadfb7a8.writeEnum(this.bookType);
      arg0_m761cb8d0dadfb7a8.writeBoolean(this.isOpen);
      arg0_m761cb8d0dadfb7a8.writeBoolean(this.isFiltering);
   }

   public boolean isOpen() {
      return this.isOpen;
   }
}
