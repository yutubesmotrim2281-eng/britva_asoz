package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.function.Function;
import java.util.function.IntFunction;

public class EntityVariantFix extends NamedEntityFix {
   private final String fieldName;
   private final IntFunction<String> idConversions;

   @Override
   protected Typed<?> fix(Typed<?> var1) {
      return var1.update(
         DSL.remainderFinder(),
         var1x -> updateAndRename(
            var1x,
            this.fieldName,
            "variant",
            var1xx -> DataFixUtils.orElse(var1xx.asNumber().map(var2 -> var1xx.createString(this.idConversions.apply(var2.intValue()))).result(), var1xx)
         )
      );
   }

   private static <T> Dynamic<T> updateAndRename(Dynamic<T> var0, String var1, String var2, Function<Dynamic<T>, Dynamic<T>> var3) {
      return var0.map(var4 -> {
         com.mojang.serialization.DynamicOps<T> var5 = var0.getOps();
         Function<T, T> var6 = var2xx -> var3.apply(new Dynamic<>(var5, var2xx)).getValue();
         return var5.get((T)var4, var1).map(var4x -> (T)var5.set(var4, var2, var6.apply(var4x))).result().orElse((T)var4);
      });
   }

   public EntityVariantFix(Schema var1, String var2, TypeReference var3, String var4, String var5, IntFunction<String> var6) {
      super(var1, false, var2, var3, var4);
      this.fieldName = var5;
      this.idConversions = var6;
   }
}
