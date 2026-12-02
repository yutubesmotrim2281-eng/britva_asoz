package net.minecraft.util.parsing.packrat;

import java.util.ArrayList;
import java.util.List;

public interface ErrorCollector<S> {
   void store(int var1, SuggestionSupplier<S> var2, Object var3);

   void finish(int var1);

   default void store(int arg0_mc5317598b2c6b237, Object arg1_mc5317598b2c6b237) {
      this.store(arg0_mc5317598b2c6b237, SuggestionSupplier.empty(), arg1_mc5317598b2c6b237);
   }

   class LongestOnly<S> implements ErrorCollector<S> {
      private final List<ErrorEntry<S>> entries = new ArrayList<>();
      private int lastCursor = -1;

      @Override
      public void finish(int arg0_m05eb43c48963fd0e) {
         this.discardErrorsFromShorterParse(arg0_m05eb43c48963fd0e);
      }

      public int cursor() {
         return this.lastCursor;
      }

      public List<ErrorEntry<S>> entries() {
         return this.entries;
      }

      @Override
      public void store(int arg0_m7312ed13ba529fd1, SuggestionSupplier<S> arg1_m7312ed13ba529fd1, Object arg2_m7312ed13ba529fd1) {
         this.discardErrorsFromShorterParse(arg0_m7312ed13ba529fd1);
         if (arg0_m7312ed13ba529fd1 == this.lastCursor) {
            this.entries.add(new ErrorEntry<>(arg0_m7312ed13ba529fd1, arg1_m7312ed13ba529fd1, arg2_m7312ed13ba529fd1));
         }
      }

      private void discardErrorsFromShorterParse(int arg0_m5715aa12dacb2128) {
         if (arg0_m5715aa12dacb2128 > this.lastCursor) {
            this.lastCursor = arg0_m5715aa12dacb2128;
            this.entries.clear();
         }
      }
   }
}
