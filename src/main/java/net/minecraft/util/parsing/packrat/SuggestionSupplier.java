package net.minecraft.util.parsing.packrat;

import java.util.stream.Stream;

public interface SuggestionSupplier<S> {
   static <S> SuggestionSupplier<S> empty() {
      return var0 -> Stream.empty();
   }

   Stream<String> possibleValues(ParseState<S> var1);
}
