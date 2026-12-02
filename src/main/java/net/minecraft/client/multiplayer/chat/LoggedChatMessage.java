package net.minecraft.client.multiplayer.chat;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.util.ExtraCodecs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface LoggedChatMessage extends LoggedChatEvent {
   boolean canReport(UUID var1);

   static LoggedChatMessage.System system(Component var0, Instant var1) {
      return new LoggedChatMessage.System(var0, var1);
   }

   default Component toNarrationComponent() {
      return this.toContentComponent();
   }

   static LoggedChatMessage.Player player(GameProfile var0, PlayerChatMessage var1, ChatTrustLevel var2) {
      return new LoggedChatMessage.Player(var0, var1, var2);
   }

   Component toContentComponent();

   @OnlyIn(Dist.CLIENT)
   record Player(GameProfile profile, PlayerChatMessage message, ChatTrustLevel trustLevel) implements LoggedChatMessage {
      public static final MapCodec<LoggedChatMessage.Player> CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               ExtraCodecs.GAME_PROFILE.fieldOf("profile").forGetter(LoggedChatMessage.Player::profile),
               PlayerChatMessage.MAP_CODEC.forGetter(LoggedChatMessage.Player::message),
               ChatTrustLevel.CODEC.optionalFieldOf("trust_level", ChatTrustLevel.SECURE).forGetter(LoggedChatMessage.Player::trustLevel)
            )
            .apply(var0, LoggedChatMessage.Player::new)
      );
      private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT);

      @Override
      public boolean canReport(UUID var1) {
         return this.message.hasSignatureFrom(var1);
      }

      public UUID profileId() {
         return this.profile.getId();
      }

      public Component toHeadingComponent() {
         Component var1 = this.getTimeComponent();
         return Component.translatable("gui.chatSelection.heading", this.profile.getName(), var1);
      }

      @Override
      public LoggedChatEvent.Type type() {
         return LoggedChatEvent.Type.PLAYER;
      }

      @Override
      public Component toContentComponent() {
         if (!this.message.filterMask().isEmpty()) {
            Component var1 = this.message.filterMask().applyWithFormatting(this.message.signedContent());
            return var1 != null ? var1 : Component.empty();
         } else {
            return this.message.decoratedContent();
         }
      }

      @Override
      public Component toNarrationComponent() {
         Component var1 = this.toContentComponent();
         Component var2 = this.getTimeComponent();
         return Component.translatable("gui.chatSelection.message.narrate", this.profile.getName(), var1, var2);
      }

      private Component getTimeComponent() {
         LocalDateTime var1 = LocalDateTime.ofInstant(this.message.timeStamp(), ZoneOffset.systemDefault());
         return Component.literal(var1.format(TIME_FORMATTER)).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);
      }
   }

   @OnlyIn(Dist.CLIENT)
   record System(Component message, Instant timeStamp) implements LoggedChatMessage {
      public static final MapCodec<LoggedChatMessage.System> CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               ComponentSerialization.CODEC.fieldOf("message").forGetter(LoggedChatMessage.System::message),
               ExtraCodecs.INSTANT_ISO8601.fieldOf("time_stamp").forGetter(LoggedChatMessage.System::timeStamp)
            )
            .apply(var0, LoggedChatMessage.System::new)
      );

      @Override
      public LoggedChatEvent.Type type() {
         return LoggedChatEvent.Type.SYSTEM;
      }

      @Override
      public Component toContentComponent() {
         return this.message;
      }

      @Override
      public boolean canReport(UUID var1) {
         return false;
      }
   }
}
