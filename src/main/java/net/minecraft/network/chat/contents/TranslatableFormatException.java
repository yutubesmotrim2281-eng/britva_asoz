package net.minecraft.network.chat.contents;

import java.util.Locale;

public class TranslatableFormatException extends IllegalArgumentException {
   public TranslatableFormatException(TranslatableContents arg0_m50504f0cdc94d3ae, Throwable arg1_m50504f0cdc94d3ae) {
      super(String.format(Locale.ROOT, "Error while parsing: %s", arg0_m50504f0cdc94d3ae), arg1_m50504f0cdc94d3ae);
   }

   public TranslatableFormatException(TranslatableContents arg0_m5ed1a260cdc2b49e, int arg1_m5ed1a260cdc2b49e) {
      super(String.format(Locale.ROOT, "Invalid index %d requested for %s", arg1_m5ed1a260cdc2b49e, arg0_m5ed1a260cdc2b49e));
   }

   public TranslatableFormatException(TranslatableContents arg0_m08f32dbd4dd486fb, String arg1_m08f32dbd4dd486fb) {
      super(String.format(Locale.ROOT, "Error parsing: %s: %s", arg0_m08f32dbd4dd486fb, arg1_m08f32dbd4dd486fb));
   }
}
