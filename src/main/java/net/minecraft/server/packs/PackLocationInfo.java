package net.minecraft.server.packs;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.repository.PackSource;

public record PackLocationInfo(String id, Component title, PackSource source, Optional<KnownPack> knownPackInfo) {
   public Component createChatLink(boolean arg0_m35f6349b623e5eb7, Component arg1_m35f6349b623e5eb7) {
      return ComponentUtils.wrapInSquareBrackets(this.source.decorate(Component.literal(this.id)))
         .withStyle(
            arg2_mc89cc5ea234b9cec -> arg2_mc89cc5ea234b9cec.withColor(arg0_m35f6349b623e5eb7 ? ChatFormatting.GREEN : ChatFormatting.RED)
               .withInsertion(StringArgumentType.escapeIfRequired(this.id))
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.empty().append(this.title).append("\n").append(arg1_m35f6349b623e5eb7)))
         );
   }
}
