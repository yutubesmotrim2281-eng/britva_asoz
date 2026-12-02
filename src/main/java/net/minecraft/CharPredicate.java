package net.minecraft;

import java.util.Objects;

@FunctionalInterface
public interface CharPredicate {
   default CharPredicate or(CharPredicate arg0_me127cbff920c1d66) {
      Objects.requireNonNull(arg0_me127cbff920c1d66);
      return arg1_mfe01a86162a90d43 -> this.test(arg1_mfe01a86162a90d43) || arg0_me127cbff920c1d66.test(arg1_mfe01a86162a90d43);
   }

   default CharPredicate negate() {
      return arg0_m4d9f4cd024ab188b -> !this.test(arg0_m4d9f4cd024ab188b);
   }

   boolean test(char var1);

   default CharPredicate and(CharPredicate arg0_m584bdeeec2d9582a) {
      Objects.requireNonNull(arg0_m584bdeeec2d9582a);
      return arg1_m6a55a80314b82db1 -> this.test(arg1_m6a55a80314b82db1) && arg0_m584bdeeec2d9582a.test(arg1_m6a55a80314b82db1);
   }
}
