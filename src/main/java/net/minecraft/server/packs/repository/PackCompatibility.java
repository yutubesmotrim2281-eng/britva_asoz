package net.minecraft.server.packs.repository;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.InclusiveRange;

public enum PackCompatibility {
   TOO_OLD("old"),
   TOO_NEW("new"),
   COMPATIBLE("compatible");

   private final Component description;
   private final Component confirmation;

   PackCompatibility(String arg2_m960b074a66f68f2e) {
      this.description = Component.translatable("pack.incompatible." + arg2_m960b074a66f68f2e).withStyle(ChatFormatting.GRAY);
      this.confirmation = Component.translatable("pack.incompatible.confirm." + arg2_m960b074a66f68f2e);
   }

   public boolean isCompatible() {
      return this == COMPATIBLE;
   }

   public static PackCompatibility forVersion(InclusiveRange<Integer> arg0_m8131ce2aeeaa6e94, int arg1_m8131ce2aeeaa6e94) {
      if (arg0_m8131ce2aeeaa6e94.maxInclusive() < arg1_m8131ce2aeeaa6e94) {
         return TOO_OLD;
      } else {
         return arg1_m8131ce2aeeaa6e94 < arg0_m8131ce2aeeaa6e94.minInclusive() ? TOO_NEW : COMPATIBLE;
      }
   }

   public Component getDescription() {
      return this.description;
   }

   public Component getConfirmation() {
      return this.confirmation;
   }
}
