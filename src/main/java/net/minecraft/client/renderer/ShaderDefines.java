package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ShaderDefines(Map<String, String> values, Set<String> flags) {
   public static final ShaderDefines EMPTY = new ShaderDefines(Map.of(), Set.of());
   public static final Codec<ShaderDefines> CODEC = RecordCodecBuilder.create(
      var0 -> var0.group(
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("values", Map.of()).forGetter(ShaderDefines::values),
            Codec.STRING.listOf().xmap(Set::copyOf, List::copyOf).optionalFieldOf("flags", Set.of()).forGetter(ShaderDefines::flags)
         )
         .apply(var0, ShaderDefines::new)
   );

   public String asSourceDirectives() {
      StringBuilder var1 = new StringBuilder();

      for (java.util.Map.Entry<java.lang.String,java.lang.String> var3 : this.values.entrySet()) {
         String var4 = (String)var3.getKey();
         String var5 = (String)var3.getValue();
         var1.append("#define ").append(var4).append(" ").append(var5).append('\n');
      }

      for (String var7 : this.flags) {
         var1.append("#define ").append(var7).append('\n');
      }

      return var1.toString();
   }

   public boolean isEmpty() {
      return this.values.isEmpty() && this.flags.isEmpty();
   }

   public ShaderDefines withOverrides(ShaderDefines var1) {
      if (this.isEmpty()) {
         return var1;
      }

      if (var1.isEmpty()) {
         return this;
      }

      ImmutableMap.Builder var2 = ImmutableMap.builderWithExpectedSize(this.values.size() + var1.values.size());
      var2.putAll(this.values);
      var2.putAll(var1.values);
      ImmutableSet.Builder var3 = ImmutableSet.builderWithExpectedSize(this.flags.size() + var1.flags.size());
      var3.addAll(this.flags);
      var3.addAll(var1.flags);
      return new ShaderDefines(var2.buildKeepingLast(), var3.build());
   }

   public static ShaderDefines.Builder builder() {
      return new ShaderDefines.Builder();
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final ImmutableMap.Builder<String, String> values = ImmutableMap.builder();
      private final ImmutableSet.Builder<String> flags = ImmutableSet.builder();

      Builder() {
      }

      public ShaderDefines.Builder define(String arg0_mdddf30ef3717c49d, float arg1_mdddf30ef3717c49d) {
         this.values.put(arg0_mdddf30ef3717c49d, String.valueOf(arg1_mdddf30ef3717c49d));
         return this;
      }

      public ShaderDefines.Builder define(String arg0_me4ed603386b52ef3) {
         this.flags.add(arg0_me4ed603386b52ef3);
         return this;
      }

      public ShaderDefines build() {
         return new ShaderDefines(this.values.build(), this.flags.build());
      }

      private static String escapeNewLines(String arg0_m8f114a5c1de3b832) {
         return arg0_m8f114a5c1de3b832.replaceAll("\n", "\\\\\n");
      }

      public ShaderDefines.Builder define(String arg0_mecfc14d08cb80b1e, String arg1_mecfc14d08cb80b1e) {
         if (arg1_mecfc14d08cb80b1e.isBlank()) {
            throw new IllegalArgumentException("Cannot define empty string");
         }

         this.values.put(arg0_mecfc14d08cb80b1e, escapeNewLines(arg1_mecfc14d08cb80b1e));
         return this;
      }
   }
}
