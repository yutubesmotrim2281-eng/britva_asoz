package net.minecraft.server.network;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.network.chat.FilterMask;

public record FilteredText(String raw, FilterMask mask) {
   public static final FilteredText EMPTY = passThrough("");

   public static FilteredText fullyFiltered(String var0) {
      return new FilteredText(var0, FilterMask.FULLY_FILTERED);
   }

   public String filteredOrEmpty() {
      return Objects.requireNonNullElse(this.filtered(), "");
   }

   @Nullable
   public String filtered() {
      return this.mask.apply(this.raw);
   }

   public boolean isFiltered() {
      return !this.mask.isEmpty();
   }

   public static FilteredText passThrough(String var0) {
      return new FilteredText(var0, FilterMask.PASS_THROUGH);
   }
}
