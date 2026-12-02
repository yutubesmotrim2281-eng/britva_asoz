package net.minecraft.network.protocol.game;

import com.google.common.base.MoreObjects;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.GameType;

public class ClientboundPlayerInfoUpdatePacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundPlayerInfoUpdatePacket> STREAM_CODEC = Packet.codec(
      ClientboundPlayerInfoUpdatePacket::write, ClientboundPlayerInfoUpdatePacket::new
   );
   private final EnumSet<ClientboundPlayerInfoUpdatePacket.Action> actions;
   private final List<ClientboundPlayerInfoUpdatePacket.Entry> entries;

   public List<ClientboundPlayerInfoUpdatePacket.Entry> newEntries() {
      return this.actions.contains(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER) ? this.entries : List.of();
   }

   private ClientboundPlayerInfoUpdatePacket(RegistryFriendlyByteBuf var1) {
      this.actions = var1.readEnumSet(ClientboundPlayerInfoUpdatePacket.Action.class);
      this.entries = var1.readList(var1x -> {
         ClientboundPlayerInfoUpdatePacket.EntryBuilder var2 = new ClientboundPlayerInfoUpdatePacket.EntryBuilder(var1x.readUUID());

         for (ClientboundPlayerInfoUpdatePacket.Action var4 : this.actions) {
            var4.reader.read(var2, (RegistryFriendlyByteBuf)var1x);
         }

         return var2.build();
      });
   }

   public EnumSet<ClientboundPlayerInfoUpdatePacket.Action> actions() {
      return this.actions;
   }

   @Override
   public PacketType<ClientboundPlayerInfoUpdatePacket> type() {
      return GamePacketTypes.CLIENTBOUND_PLAYER_INFO_UPDATE;
   }

   private void write(RegistryFriendlyByteBuf var1) {
      var1.writeEnumSet(this.actions, ClientboundPlayerInfoUpdatePacket.Action.class);
      var1.writeCollection(this.entries, (var1x, var2) -> {
         var1x.writeUUID(var2.profileId());

         for (ClientboundPlayerInfoUpdatePacket.Action var4 : this.actions) {
            var4.writer.write((RegistryFriendlyByteBuf)var1x, var2);
         }
      });
   }

   public List<ClientboundPlayerInfoUpdatePacket.Entry> entries() {
      return this.entries;
   }

   public static ClientboundPlayerInfoUpdatePacket createPlayerInitializing(Collection<ServerPlayer> var0) {
      java.util.EnumSet<net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action> var1 = EnumSet.of(
         ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
         ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT,
         ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE,
         ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED,
         ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY,
         ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME,
         ClientboundPlayerInfoUpdatePacket.Action.UPDATE_HAT,
         ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LIST_ORDER
      );
      return new ClientboundPlayerInfoUpdatePacket(var1, var0);
   }

   @Override
   public String toString() {
      return MoreObjects.toStringHelper(this).add("actions", this.actions).add("entries", this.entries).toString();
   }

   public void handle(ClientGamePacketListener var1) {
      var1.handlePlayerInfoUpdate(this);
   }

   public ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action var1, ServerPlayer var2) {
      this.actions = EnumSet.of(var1);
      this.entries = List.of(new ClientboundPlayerInfoUpdatePacket.Entry(var2));
   }

   public ClientboundPlayerInfoUpdatePacket(EnumSet<ClientboundPlayerInfoUpdatePacket.Action> var1, Collection<ServerPlayer> var2) {
      this.actions = var1;
      this.entries = var2.stream().map(ClientboundPlayerInfoUpdatePacket.Entry::new).toList();
   }

   public enum Action {
      ADD_PLAYER((var0, var1) -> {
         GameProfile var2 = new GameProfile(var0.profileId, var1.readUtf(16));
         var2.getProperties().putAll(ByteBufCodecs.GAME_PROFILE_PROPERTIES.decode(var1));
         var0.profile = var2;
      }, (var0, var1) -> {
         GameProfile var2 = Objects.requireNonNull(var1.profile());
         var0.writeUtf(var2.getName(), 16);
         ByteBufCodecs.GAME_PROFILE_PROPERTIES.encode(var0, var2.getProperties());
      }),
      INITIALIZE_CHAT(
         (var0, var1) -> var0.chatSession = var1.readNullable(RemoteChatSession.Data::read),
         (var0, var1) -> var0.writeNullable(var1.chatSession, RemoteChatSession.Data::write)
      ),
      UPDATE_GAME_MODE((var0, var1) -> var0.gameMode = GameType.byId(var1.readVarInt()), (var0, var1) -> var0.writeVarInt(var1.gameMode().getId())),
      UPDATE_LISTED((var0, var1) -> var0.listed = var1.readBoolean(), (var0, var1) -> var0.writeBoolean(var1.listed())),
      UPDATE_LATENCY((var0, var1) -> var0.latency = var1.readVarInt(), (var0, var1) -> var0.writeVarInt(var1.latency())),
      UPDATE_DISPLAY_NAME(
         (var0, var1) -> var0.displayName = FriendlyByteBuf.readNullable(var1, ComponentSerialization.TRUSTED_STREAM_CODEC),
         (var0, var1) -> FriendlyByteBuf.writeNullable(var0, var1.displayName(), ComponentSerialization.TRUSTED_STREAM_CODEC)
      ),
      UPDATE_LIST_ORDER((var0, var1) -> var0.listOrder = var1.readVarInt(), (var0, var1) -> var0.writeVarInt(var1.listOrder)),
      UPDATE_HAT((var0, var1) -> var0.showHat = var1.readBoolean(), (var0, var1) -> var0.writeBoolean(var1.showHat));

      final ClientboundPlayerInfoUpdatePacket.Action.Reader reader;
      final ClientboundPlayerInfoUpdatePacket.Action.Writer writer;

      Action(ClientboundPlayerInfoUpdatePacket.Action.Reader var3, ClientboundPlayerInfoUpdatePacket.Action.Writer var4) {
         this.reader = var3;
         this.writer = var4;
      }

      public interface Reader {
         void read(ClientboundPlayerInfoUpdatePacket.EntryBuilder var1, RegistryFriendlyByteBuf var2);
      }

      public interface Writer {
         void write(RegistryFriendlyByteBuf var1, ClientboundPlayerInfoUpdatePacket.Entry var2);
      }
   }

   public record Entry(
      UUID profileId,
      @Nullable GameProfile profile,
      boolean listed,
      int latency,
      GameType gameMode,
      @Nullable Component displayName,
      boolean showHat,
      int listOrder,
      @Nullable RemoteChatSession.Data chatSession
   ) {
      Entry(ServerPlayer arg0_mbc5c5a6880602351) {
         this(
            arg0_mbc5c5a6880602351.getUUID(),
            arg0_mbc5c5a6880602351.getGameProfile(),
            true,
            arg0_mbc5c5a6880602351.connection.latency(),
            arg0_mbc5c5a6880602351.gameMode.getGameModeForPlayer(),
            arg0_mbc5c5a6880602351.getTabListDisplayName(),
            arg0_mbc5c5a6880602351.isModelPartShown(PlayerModelPart.HAT),
            arg0_mbc5c5a6880602351.getTabListOrder(),
            Optionull.map(arg0_mbc5c5a6880602351.getChatSession(), RemoteChatSession::asData)
         );
      }
   }

   static class EntryBuilder {
      final UUID profileId;
      @Nullable
      GameProfile profile;
      boolean listed;
      int latency;
      GameType gameMode = GameType.DEFAULT_MODE;
      @Nullable
      Component displayName;
      boolean showHat;
      int listOrder;
      @Nullable
      RemoteChatSession.Data chatSession;

      ClientboundPlayerInfoUpdatePacket.Entry build() {
         return new ClientboundPlayerInfoUpdatePacket.Entry(
            this.profileId, this.profile, this.listed, this.latency, this.gameMode, this.displayName, this.showHat, this.listOrder, this.chatSession
         );
      }

      EntryBuilder(UUID var1) {
         this.profileId = var1;
      }
   }
}
