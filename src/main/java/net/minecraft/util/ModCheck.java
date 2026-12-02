package net.minecraft.util;

import java.util.function.Supplier;
import org.apache.commons.lang3.ObjectUtils;

public record ModCheck(ModCheck.Confidence confidence, String description) {
   public boolean shouldReportAsModified() {
      return this.confidence.shouldReportAsModified;
   }

   public ModCheck merge(ModCheck var1) {
      return new ModCheck(ObjectUtils.max(this.confidence, var1.confidence), this.description + "; " + var1.description);
   }

   public static ModCheck identify(String var0, Supplier<String> var1, String var2, Class<?> var3) {
      String var4 = (String)var1.get();
      if (!var0.equals(var4)) {
         return new ModCheck(ModCheck.Confidence.DEFINITELY, var2 + " brand changed to '" + var4 + "'");
      } else {
         return var3.getSigners() == null
            ? new ModCheck(ModCheck.Confidence.VERY_LIKELY, var2 + " jar signature invalidated")
            : new ModCheck(ModCheck.Confidence.PROBABLY_NOT, var2 + " jar signature and brand is untouched");
      }
   }

   public String fullDescription() {
      return this.confidence.description + " " + this.description;
   }

   public enum Confidence {
      PROBABLY_NOT("Probably not.", false),
      VERY_LIKELY("Very likely;", true),
      DEFINITELY("Definitely;", true);

      final String description;
      final boolean shouldReportAsModified;

      Confidence(String arg2_m76b50f71c9baa903, boolean arg3_m76b50f71c9baa903) {
         this.description = arg2_m76b50f71c9baa903;
         this.shouldReportAsModified = arg3_m76b50f71c9baa903;
      }
   }
}
