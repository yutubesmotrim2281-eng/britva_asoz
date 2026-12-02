package net.minecraft.network.protocol.game;

import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientboundCommandSuggestionsPacket(int id, int start, int length, List<ClientboundCommandSuggestionsPacket.Entry> suggestions)
   implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundCommandSuggestionsPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      ClientboundCommandSuggestionsPacket::id,
      ByteBufCodecs.VAR_INT,
      ClientboundCommandSuggestionsPacket::start,
      ByteBufCodecs.VAR_INT,
      ClientboundCommandSuggestionsPacket::length,
      ClientboundCommandSuggestionsPacket.Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
      ClientboundCommandSuggestionsPacket::suggestions,
      ClientboundCommandSuggestionsPacket::new
   );

   @Override
   public PacketType<ClientboundCommandSuggestionsPacket> type() {
      return GamePacketTypes.CLIENTBOUND_COMMAND_SUGGESTIONS;
   }

   public void handle(ClientGamePacketListener arg0_m59127aa9ea0bea01) {
      arg0_m59127aa9ea0bea01.handleCommandSuggestions(this);
   }

   public Suggestions toSuggestions() {
      StringRange local1_1_m68e1a67d728ba8eb = StringRange.between(this.start, this.start + this.length);
      return new Suggestions(
         local1_1_m68e1a67d728ba8eb,
         this.suggestions
            .stream()
            .map(
               arg1_mfec180bbeb092781 -> new Suggestion(
                  local1_1_m68e1a67d728ba8eb, arg1_mfec180bbeb092781.text(), arg1_mfec180bbeb092781.tooltip().orElse(null)
               )
            )
            .toList()
      );
   }

   public ClientboundCommandSuggestionsPacket(int arg0_mc970a66b4e66862b, Suggestions arg1_mc970a66b4e66862b) {
      this(
         arg0_mc970a66b4e66862b,
         arg1_mc970a66b4e66862b.getRange().getStart(),
         arg1_mc970a66b4e66862b.getRange().getLength(),
         arg1_mc970a66b4e66862b.getList()
            .stream()
            .map(
               arg0_mc88477334d98e37f -> new ClientboundCommandSuggestionsPacket.Entry(
                  arg0_mc88477334d98e37f.getText(), Optional.ofNullable(arg0_mc88477334d98e37f.getTooltip()).map(ComponentUtils::fromMessage)
               )
            )
            .toList()
      );
   }

   public record Entry(String text, Optional<Component> tooltip) {
      public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundCommandSuggestionsPacket.Entry> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8,
         ClientboundCommandSuggestionsPacket.Entry::text,
         ComponentSerialization.TRUSTED_OPTIONAL_STREAM_CODEC,
         ClientboundCommandSuggestionsPacket.Entry::tooltip,
         ClientboundCommandSuggestionsPacket.Entry::new
      );
   }
}
