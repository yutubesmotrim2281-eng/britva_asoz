package net.minecraft.server;

import com.mojang.datafixers.util.Either;
import io.netty.buffer.ByteBuf;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;

public record ServerLinks(List<ServerLinks.Entry> entries) {
   public static final ServerLinks EMPTY = new ServerLinks(List.of());
   public static final StreamCodec<ByteBuf, Either<ServerLinks.KnownLinkType, Component>> TYPE_STREAM_CODEC = ByteBufCodecs.either(
      ServerLinks.KnownLinkType.STREAM_CODEC, ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC
   );
   public static final StreamCodec<ByteBuf, List<ServerLinks.UntrustedEntry>> UNTRUSTED_LINKS_STREAM_CODEC = ServerLinks.UntrustedEntry.STREAM_CODEC
      .apply(ByteBufCodecs.list());

   public Optional<ServerLinks.Entry> findKnownType(ServerLinks.KnownLinkType var1) {
      return this.entries.stream().filter(var1x -> var1x.type.map(var1xx -> var1xx == var1, var0x -> false)).findFirst();
   }

   public List<ServerLinks.UntrustedEntry> untrust() {
      return this.entries.stream().map(var0 -> new ServerLinks.UntrustedEntry(var0.type, var0.link.toString())).toList();
   }

   public boolean isEmpty() {
      return this.entries.isEmpty();
   }

   public record Entry(Either<ServerLinks.KnownLinkType, Component> type, URI link) {
      public Component displayName() {
         return this.type.map(ServerLinks.KnownLinkType::displayName, var0 -> (Component)var0);
      }

      public static ServerLinks.Entry custom(Component var0, URI var1) {
         return new ServerLinks.Entry(Either.right(var0), var1);
      }

      public static ServerLinks.Entry knownType(ServerLinks.KnownLinkType var0, URI var1) {
         return new ServerLinks.Entry(Either.left(var0), var1);
      }
   }

   public enum KnownLinkType {
      BUG_REPORT(0, "report_bug"),
      COMMUNITY_GUIDELINES(1, "community_guidelines"),
      SUPPORT(2, "support"),
      STATUS(3, "status"),
      FEEDBACK(4, "feedback"),
      COMMUNITY(5, "community"),
      WEBSITE(6, "website"),
      FORUMS(7, "forums"),
      NEWS(8, "news"),
      ANNOUNCEMENTS(9, "announcements");

      private static final IntFunction<ServerLinks.KnownLinkType> BY_ID = ByIdMap.continuous(
         arg0_mb51df15866823a7e -> arg0_mb51df15866823a7e.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
      );
      public static final StreamCodec<ByteBuf, ServerLinks.KnownLinkType> STREAM_CODEC = ByteBufCodecs.idMapper(
         BY_ID, arg0_md6c060f0ec481519 -> arg0_md6c060f0ec481519.id
      );
      private final int id;
      private final String name;

      KnownLinkType(int arg2_m0233e3fa37829220, String arg3_m0233e3fa37829220) {
         this.id = arg2_m0233e3fa37829220;
         this.name = arg3_m0233e3fa37829220;
      }

      private Component displayName() {
         return Component.translatable("known_server_link." + this.name);
      }

      public ServerLinks.Entry create(URI arg0_m7c35bca4a39f5000) {
         return ServerLinks.Entry.knownType(this, arg0_m7c35bca4a39f5000);
      }
   }

   public record UntrustedEntry(Either<ServerLinks.KnownLinkType, Component> type, String link) {
      public static final StreamCodec<ByteBuf, ServerLinks.UntrustedEntry> STREAM_CODEC = StreamCodec.composite(
         ServerLinks.TYPE_STREAM_CODEC,
         ServerLinks.UntrustedEntry::type,
         ByteBufCodecs.STRING_UTF8,
         ServerLinks.UntrustedEntry::link,
         ServerLinks.UntrustedEntry::new
      );
   }
}
