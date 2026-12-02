package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.Const.PrimitiveType;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.PrimitiveCodec;
import net.minecraft.resources.ResourceLocation;

public class NamespacedSchema extends Schema {
   public static final PrimitiveCodec<String> NAMESPACED_STRING_CODEC = new PrimitiveCodec<String>() {
      @Override
      public String toString() {
         return "NamespacedString";
      }

      @Override
      public <T> DataResult<String> read(DynamicOps<T> var1, T var2) {
         return var1.getStringValue(var2).map(NamespacedSchema::ensureNamespaced);
      }

      public <T> T write(DynamicOps<T> var1, String var2) {
         return (T)var1.createString(var2);
      }
   };
   private static final Type<String> NAMESPACED_STRING = new PrimitiveType<>(NAMESPACED_STRING_CODEC);

   public static String ensureNamespaced(String arg0_mb06789c67f3cf94a) {
      ResourceLocation local1_1_mb06789c67f3cf94a = ResourceLocation.tryParse(arg0_mb06789c67f3cf94a);
      return local1_1_mb06789c67f3cf94a != null ? local1_1_mb06789c67f3cf94a.toString() : arg0_mb06789c67f3cf94a;
   }

   public static Type<String> namespacedString() {
      return NAMESPACED_STRING;
   }

   public NamespacedSchema(int arg0_m38f9ce09cf994ed7, Schema arg1_m38f9ce09cf994ed7) {
      super(arg0_m38f9ce09cf994ed7, arg1_m38f9ce09cf994ed7);
   }

   @Override
   public Type<?> getChoiceType(TypeReference arg0_m0e10a00bbcf27d0b, String arg1_m0e10a00bbcf27d0b) {
      return super.getChoiceType(arg0_m0e10a00bbcf27d0b, ensureNamespaced(arg1_m0e10a00bbcf27d0b));
   }
}
