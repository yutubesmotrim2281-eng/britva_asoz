package net.minecraft.network.chat;

import net.minecraft.server.level.ServerPlayer;

public interface OutgoingChatMessage {
   Component content();

   static OutgoingChatMessage create(PlayerChatMessage var0) {
      return (OutgoingChatMessage)(var0.isSystem() ? new OutgoingChatMessage.Disguised(var0.decoratedContent()) : new OutgoingChatMessage.Player(var0));
   }

   void sendToPlayer(ServerPlayer var1, boolean var2, ChatType.Bound var3);

   record Disguised(Component content) implements OutgoingChatMessage {
      @Override
      public void sendToPlayer(ServerPlayer arg0_mbe3b4ce6bc8db1c2, boolean arg1_mbe3b4ce6bc8db1c2, ChatType.Bound arg2_mbe3b4ce6bc8db1c2) {
         arg0_mbe3b4ce6bc8db1c2.connection.sendDisguisedChatMessage(this.content, arg2_mbe3b4ce6bc8db1c2);
      }
   }

   record Player(PlayerChatMessage message) implements OutgoingChatMessage {
      @Override
      public void sendToPlayer(ServerPlayer arg0_mb97d6a685458ef6d, boolean arg1_mb97d6a685458ef6d, ChatType.Bound arg2_mb97d6a685458ef6d) {
         PlayerChatMessage local4_1_mb97d6a685458ef6d = this.message.filter(arg1_mb97d6a685458ef6d);
         if (!local4_1_mb97d6a685458ef6d.isFullyFiltered()) {
            arg0_mb97d6a685458ef6d.connection.sendPlayerChatMessage(local4_1_mb97d6a685458ef6d, arg2_mb97d6a685458ef6d);
         }
      }

      @Override
      public Component content() {
         return this.message.decoratedContent();
      }
   }
}
