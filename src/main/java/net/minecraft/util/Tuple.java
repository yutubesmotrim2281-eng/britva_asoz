package net.minecraft.util;

public class Tuple<A, B> {
   private A a;
   private B b;

   public void setA(A var1) {
      this.a = (A)var1;
   }

   public A getA() {
      return this.a;
   }

   public void setB(B var1) {
      this.b = (B)var1;
   }

   public B getB() {
      return this.b;
   }

   public Tuple(A var1, B var2) {
      this.a = (A)var1;
      this.b = (B)var2;
   }
}
