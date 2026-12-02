package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;

public interface Nameable {
   default boolean hasCustomName() {
      return this.getCustomName() != null;
   }

   @Nullable
   default Component getCustomName() {
      return null;
   }

   Component getName();

   default Component getDisplayName() {
      return this.getName();
   }
}
