package net.minecraft.network.protocol.game;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;

public record ClientboundRecipeBookAddPacket(List<ClientboundRecipeBookAddPacket.Entry> entries, boolean replace) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRecipeBookAddPacket> STREAM_CODEC = StreamCodec.composite(
      ClientboundRecipeBookAddPacket.Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
      ClientboundRecipeBookAddPacket::entries,
      ByteBufCodecs.BOOL,
      ClientboundRecipeBookAddPacket::replace,
      ClientboundRecipeBookAddPacket::new
   );

   public void handle(ClientGamePacketListener arg0_m151f32428fd663dd) {
      arg0_m151f32428fd663dd.handleRecipeBookAdd(this);
   }

   @Override
   public PacketType<ClientboundRecipeBookAddPacket> type() {
      return GamePacketTypes.CLIENTBOUND_RECIPE_BOOK_ADD;
   }

   public record Entry(RecipeDisplayEntry contents, byte flags) {
      public static final byte FLAG_NOTIFICATION = 1;
      public static final byte FLAG_HIGHLIGHT = 2;
      public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRecipeBookAddPacket.Entry> STREAM_CODEC = StreamCodec.composite(
         RecipeDisplayEntry.STREAM_CODEC,
         ClientboundRecipeBookAddPacket.Entry::contents,
         ByteBufCodecs.BYTE,
         ClientboundRecipeBookAddPacket.Entry::flags,
         ClientboundRecipeBookAddPacket.Entry::new
      );

      public boolean highlight() {
         return (this.flags & 2) != 0;
      }

      public boolean notification() {
         return (this.flags & 1) != 0;
      }

      public Entry(RecipeDisplayEntry arg0_m8ad957d89a00ed8f, boolean arg1_m8ad957d89a00ed8f, boolean arg2_m8ad957d89a00ed8f) {
         this(arg0_m8ad957d89a00ed8f, (byte)((arg1_m8ad957d89a00ed8f ? 1 : 0) | (arg2_m8ad957d89a00ed8f ? 2 : 0)));
      }
   }
}
