package net.minecraft.network.protocol.game;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientboundPlayerChatPacket(
   UUID sender,
   int index,
   @Nullable MessageSignature signature,
   SignedMessageBody.Packed body,
   @Nullable Component unsignedContent,
   FilterMask filterMask,
   ChatType.Bound chatType
) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundPlayerChatPacket> STREAM_CODEC = Packet.codec(
      ClientboundPlayerChatPacket::write, ClientboundPlayerChatPacket::new
   );

   public void handle(ClientGamePacketListener arg0_m062fbde133568de1) {
      arg0_m062fbde133568de1.handlePlayerChat(this);
   }

   private ClientboundPlayerChatPacket(RegistryFriendlyByteBuf arg0_me10e8c7483f3c1fc) {
      this(
         arg0_me10e8c7483f3c1fc.readUUID(),
         arg0_me10e8c7483f3c1fc.readVarInt(),
         arg0_me10e8c7483f3c1fc.readNullable(MessageSignature::read),
         new SignedMessageBody.Packed(arg0_me10e8c7483f3c1fc),
         FriendlyByteBuf.readNullable(arg0_me10e8c7483f3c1fc, ComponentSerialization.TRUSTED_STREAM_CODEC),
         FilterMask.read(arg0_me10e8c7483f3c1fc),
         ChatType.Bound.STREAM_CODEC.decode(arg0_me10e8c7483f3c1fc)
      );
   }

   @Override
   public boolean isSkippable() {
      return true;
   }

   private void write(RegistryFriendlyByteBuf arg0_mc5a322f31564e87d) {
      arg0_mc5a322f31564e87d.writeUUID(this.sender);
      arg0_mc5a322f31564e87d.writeVarInt(this.index);
      arg0_mc5a322f31564e87d.writeNullable(this.signature, MessageSignature::write);
      this.body.write(arg0_mc5a322f31564e87d);
      FriendlyByteBuf.writeNullable(arg0_mc5a322f31564e87d, this.unsignedContent, ComponentSerialization.TRUSTED_STREAM_CODEC);
      FilterMask.write(arg0_mc5a322f31564e87d, this.filterMask);
      ChatType.Bound.STREAM_CODEC.encode(arg0_mc5a322f31564e87d, this.chatType);
   }

   @Override
   public PacketType<ClientboundPlayerChatPacket> type() {
      return GamePacketTypes.CLIENTBOUND_PLAYER_CHAT;
   }
}
