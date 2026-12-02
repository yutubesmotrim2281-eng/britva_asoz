package net.minecraft.util;

import net.minecraft.network.chat.Component;

public interface OptionEnum {
   default Component getCaption() {
      return Component.translatable(this.getKey());
   }

   int getId();

   String getKey();
}
