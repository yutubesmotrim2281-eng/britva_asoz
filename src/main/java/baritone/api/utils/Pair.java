package baritone.api.utils;

import java.util.Objects;

public final class Pair<A, B> {
   private final A a;
   private final B b;

   public A first() {
      return this.a;
   }

   @Override
   public int hashCode() {
      return 31 * Objects.hashCode(this.a) + Objects.hashCode(this.b);
   }

   @Override
   public boolean equals(Object arg0_mfc9434c4137c414b) {
      if (this == arg0_mfc9434c4137c414b) {
         return true;
      } else if (arg0_mfc9434c4137c414b != null && arg0_mfc9434c4137c414b.getClass() == Pair.class) {
         Pair<?, ?> local2_4_mfc9434c4137c414b = (Pair<?, ?>)arg0_mfc9434c4137c414b;
         return Objects.equals(this.a, local2_4_mfc9434c4137c414b.a) && Objects.equals(this.b, local2_4_mfc9434c4137c414b.b);
      } else {
         return false;
      }
   }

   public B second() {
      return this.b;
   }

   public Pair(A arg0_m403f00929408ef33, B arg1_m403f00929408ef33) {
      this.a = arg0_m403f00929408ef33;
      this.b = arg1_m403f00929408ef33;
   }
}
