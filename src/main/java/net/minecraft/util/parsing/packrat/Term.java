package net.minecraft.util.parsing.packrat;

import java.util.List;
import java.util.Optional;
import org.apache.commons.lang3.mutable.MutableBoolean;

public interface Term<S> {
   static <S, T> Term<S> marker(Atom<T> var0, T var1) {
      return new Term.Marker<>(var0, var1);
   }

   static <S> Term<S> optional(Term<S> var0) {
      return new Term.Maybe<>(var0);
   }

   @SafeVarargs
   static <S> Term<S> alternative(Term<S>... var0) {
      return new Term.Alternative<>(List.of(var0));
   }

   static <S> Term<S> named(Atom<?> var0) {
      return new Term.Reference<>(var0);
   }

   static <S> Term<S> cut() {
      return new Term<S>() {
         @Override
         public String toString() {
            return "↑";
         }

         @Override
         public boolean parse(ParseState<S> var1, Scope var2, Control var3) {
            var3.cut();
            return true;
         }
      };
   }

   static <S> Term<S> empty() {
      return new Term<S>() {
         @Override
         public String toString() {
            return "ε";
         }

         @Override
         public boolean parse(ParseState<S> var1, Scope var2, Control var3) {
            return true;
         }
      };
   }

   boolean parse(ParseState<S> var1, Scope var2, Control var3);

   @SafeVarargs
   static <S> Term<S> sequence(Term<S>... var0) {
      return new Term.Sequence<>(List.of(var0));
   }

   record Alternative<S>(List<Term<S>> elements) implements Term<S> {
      @Override
      public boolean parse(ParseState<S> arg0_mae81db5db626cb4e, Scope arg1_mae81db5db626cb4e, Control arg2_mae81db5db626cb4e) {
         MutableBoolean local4_1_mae81db5db626cb4e = new MutableBoolean();
         Control local5_2_mae81db5db626cb4e = local4_1_mae81db5db626cb4e::setTrue;
         int local6_3_mae81db5db626cb4e = arg0_mae81db5db626cb4e.mark();

         for (Term<S> local8_5_mae81db5db626cb4e : this.elements) {
            if (local4_1_mae81db5db626cb4e.isTrue()) {
               break;
            }

            Scope local9_7_mae81db5db626cb4e = new Scope();
            if (local8_5_mae81db5db626cb4e.parse(arg0_mae81db5db626cb4e, local9_7_mae81db5db626cb4e, local5_2_mae81db5db626cb4e)) {
               arg1_mae81db5db626cb4e.putAll(local9_7_mae81db5db626cb4e);
               return true;
            }

            arg0_mae81db5db626cb4e.restore(local6_3_mae81db5db626cb4e);
         }

         return false;
      }
   }

   record Marker<S, T>(Atom<T> name, T value) implements Term<S> {
      @Override
      public boolean parse(ParseState<S> var1, Scope var2, Control var3) {
         var2.put(this.name, this.value);
         return true;
      }
   }

   record Maybe<S>(Term<S> term) implements Term<S> {
      @Override
      public boolean parse(ParseState<S> arg0_m0f83a6366d969cb8, Scope arg1_m0f83a6366d969cb8, Control arg2_m0f83a6366d969cb8) {
         int local4_1_m0f83a6366d969cb8 = arg0_m0f83a6366d969cb8.mark();
         if (!this.term.parse(arg0_m0f83a6366d969cb8, arg1_m0f83a6366d969cb8, arg2_m0f83a6366d969cb8)) {
            arg0_m0f83a6366d969cb8.restore(local4_1_m0f83a6366d969cb8);
         }

         return true;
      }
   }

   record Reference<S, T>(Atom<T> name) implements Term<S> {
      @Override
      public boolean parse(ParseState<S> var1, Scope var2, Control var3) {
         java.util.Optional<T> var4 = var1.parse(this.name);
         if (var4.isEmpty()) {
            return false;
         }

         var2.put(this.name, (T)var4.get());
         return true;
      }
   }

   record Sequence<S>(List<Term<S>> elements) implements Term<S> {
      @Override
      public boolean parse(ParseState<S> arg0_ma04fd397962e2824, Scope arg1_ma04fd397962e2824, Control arg2_ma04fd397962e2824) {
         int local4_1_ma04fd397962e2824 = arg0_ma04fd397962e2824.mark();

         for (Term<S> local6_3_ma04fd397962e2824 : this.elements) {
            if (!local6_3_ma04fd397962e2824.parse(arg0_ma04fd397962e2824, arg1_ma04fd397962e2824, arg2_ma04fd397962e2824)) {
               arg0_ma04fd397962e2824.restore(local4_1_ma04fd397962e2824);
               return false;
            }
         }

         return true;
      }
   }
}
