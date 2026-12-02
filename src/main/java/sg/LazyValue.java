package sg;

import java.util.function.Supplier;
import lombok.Generated;

public class LazyValue<T> {
   private final Supplier<T> supplier;
   private T cachedValue;

   public T get() {
      if (this.cachedValue == null) {
         this.cachedValue = this.supplier.get();
      }

      return this.cachedValue;
   }

   @Generated
   public LazyValue(Supplier<T> supplier) {
      this.supplier = supplier;
   }

   public static <T> sg.LazyValue<T> of(Supplier<T> supplier) {
      return new sg.LazyValue<>(supplier);
   }
}
