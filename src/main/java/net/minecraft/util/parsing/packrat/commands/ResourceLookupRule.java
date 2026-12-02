package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.parsing.packrat.Atom;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;

public abstract class ResourceLookupRule<C, V> implements Rule<StringReader, V>, ResourceSuggestion {
   private final Atom<ResourceLocation> idParser;
   protected final C context;

   @Override
   public Optional<V> parse(ParseState<StringReader> arg0_m79484ca8bc6557a3) {
      arg0_m79484ca8bc6557a3.input().skipWhitespace();
      int local2_1_m79484ca8bc6557a3 = arg0_m79484ca8bc6557a3.mark();
      Optional<ResourceLocation> local3_2_m79484ca8bc6557a3 = arg0_m79484ca8bc6557a3.parse(this.idParser);
      if (local3_2_m79484ca8bc6557a3.isPresent()) {
         try {
            return Optional.of(this.validateElement(arg0_m79484ca8bc6557a3.input(), local3_2_m79484ca8bc6557a3.get()));
         } catch (Exception local4_6_m79484ca8bc6557a3) {
            arg0_m79484ca8bc6557a3.errorCollector().store(local2_1_m79484ca8bc6557a3, this, local4_6_m79484ca8bc6557a3);
            return Optional.empty();
         }
      } else {
         arg0_m79484ca8bc6557a3.errorCollector()
            .store(local2_1_m79484ca8bc6557a3, this, ResourceLocation.ERROR_INVALID.createWithContext(arg0_m79484ca8bc6557a3.input()));
         return Optional.empty();
      }
   }

   protected ResourceLookupRule(Atom<ResourceLocation> arg0_m37091d7085e3db26, C arg1_m37091d7085e3db26) {
      this.idParser = arg0_m37091d7085e3db26;
      this.context = arg1_m37091d7085e3db26;
   }

   protected abstract V validateElement(ImmutableStringReader var1, ResourceLocation var2) throws Exception;
}
