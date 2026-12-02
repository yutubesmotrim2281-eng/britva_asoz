package net.minecraft.util.parsing.packrat;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;

public abstract class ParseState<S> {
   private final Map<ParseState.CacheKey<?>, ParseState.CacheEntry<?>> ruleCache = new HashMap<>();
   private final Dictionary<S> dictionary;
   private final ErrorCollector<S> errorCollector;

   protected ParseState(Dictionary<S> var1, ErrorCollector<S> var2) {
      this.dictionary = var1;
      this.errorCollector = var2;
   }

   public abstract void restore(int var1);

   public ErrorCollector<S> errorCollector() {
      return this.errorCollector;
   }

   public abstract int mark();

   public abstract S input();

   private <T> void storeInCache(ParseState.CacheKey<T> var1, Optional<T> var2) {
      this.ruleCache.put(var1, new ParseState.CacheEntry(var2, this.mark()));
   }

   public <T> Optional<T> parseTopRule(Atom<T> var1) {
      java.util.Optional<T> var2 = this.parse(var1);
      if (var2.isPresent()) {
         this.errorCollector.finish(this.mark());
      }

      return var2;
   }

   public <T> Optional<T> parse(Atom<T> var1) {
      ParseState.CacheKey var2 = new ParseState.CacheKey(var1, this.mark());
      ParseState.CacheEntry var3 = this.lookupInCache(var2);
      if (var3 != null) {
         this.restore(var3.mark());
         return var3.value;
      }

      net.minecraft.util.parsing.packrat.Rule<S,T> var4 = this.dictionary.get(var1);
      if (var4 == null) {
         throw new IllegalStateException("No symbol " + var1);
      }

      Optional var5 = var4.parse(this);
      this.storeInCache(var2, var5);
      return var5;
   }

   @Nullable
   private <T> ParseState.CacheEntry<T> lookupInCache(ParseState.CacheKey<T> var1) {
      return (ParseState.CacheEntry<T>)this.ruleCache.get(var1);
   }

   record CacheEntry<T>(Optional<T> value, int mark) {
   }

   record CacheKey<T>(Atom<T> name, int mark) {
   }
}
