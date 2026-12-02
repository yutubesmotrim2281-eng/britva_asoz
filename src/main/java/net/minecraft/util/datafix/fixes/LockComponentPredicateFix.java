package net.minecraft.util.datafix.fixes;

import com.google.common.escape.Escaper;
import com.google.common.escape.Escapers;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import javax.annotation.Nullable;

public class LockComponentPredicateFix extends DataComponentRemainderFix {
   public static final Escaper ESCAPER = Escapers.builder().addEscape('"', "\\\"").addEscape('\\', "\\\\").build();

   @Nullable
   public static <T> Dynamic<T> fixLock(Dynamic<T> var0) {
      java.util.Optional<java.lang.String> var1 = var0.asString().result();
      if (var1.isEmpty()) {
         return null;
      }

      if (((String)var1.get()).isEmpty()) {
         return null;
      }

      com.mojang.serialization.Dynamic<T> var2 = var0.createString("\"" + ESCAPER.escape((String)var1.get()) + "\"");
      com.mojang.serialization.Dynamic<T> var3 = var0.emptyMap().set("minecraft:custom_name", var2);
      return var0.emptyMap().set("components", var3);
   }

   @Nullable
   @Override
   protected <T> Dynamic<T> fixComponent(Dynamic<T> var1) {
      return fixLock(var1);
   }

   public LockComponentPredicateFix(Schema var1) {
      super(var1, "LockComponentPredicateFix", "minecraft:lock");
   }
}
