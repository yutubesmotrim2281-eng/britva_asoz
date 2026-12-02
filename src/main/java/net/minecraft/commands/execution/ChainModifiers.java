package net.minecraft.commands.execution;

public record ChainModifiers(byte flags) {
   public static final ChainModifiers DEFAULT = new ChainModifiers((byte)0);
   private static final byte FLAG_FORKED = 1;
   private static final byte FLAG_IS_RETURN = 2;

   public ChainModifiers setReturn() {
      return this.setFlag((byte)2);
   }

   public boolean isReturn() {
      return (this.flags & 2) != 0;
   }

   public ChainModifiers setForked() {
      return this.setFlag((byte)1);
   }

   private ChainModifiers setFlag(byte arg0_m6b1bac325c6e54c3) {
      int local2_1_m6b1bac325c6e54c3 = this.flags | arg0_m6b1bac325c6e54c3;
      return local2_1_m6b1bac325c6e54c3 != this.flags ? new ChainModifiers((byte)local2_1_m6b1bac325c6e54c3) : this;
   }

   public boolean isForked() {
      return (this.flags & 1) != 0;
   }
}
