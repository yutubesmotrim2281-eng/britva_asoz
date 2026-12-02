package net.minecraft.commands.arguments.selector;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

public record SelectorPattern(String pattern, EntitySelector resolved) {
   public static final Codec<SelectorPattern> CODEC = Codec.STRING.comapFlatMap(SelectorPattern::parse, SelectorPattern::pattern);

   public static DataResult<SelectorPattern> parse(String var0) {
      try {
         EntitySelectorParser var1 = new EntitySelectorParser(new StringReader(var0), true);
         return DataResult.success(new SelectorPattern(var0, var1.parse()));
      } catch (CommandSyntaxException var2) {
         return DataResult.error(() -> "Invalid selector component: " + var0 + ": " + var2.getMessage());
      }
   }

   @Override
   public String toString() {
      return this.pattern;
   }

   @Override
   public int hashCode() {
      return this.pattern.hashCode();
   }

   @Override
   public boolean equals(Object var1) {
      return var1 instanceof SelectorPattern var2 && this.pattern.equals(var2.pattern);
   }
}
