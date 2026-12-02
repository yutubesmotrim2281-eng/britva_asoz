package net.minecraft.core;

public final class QuartPos {
   public static final int BITS = 2;
   public static final int SIZE = 4;
   public static final int MASK = 3;
   private static final int SECTION_TO_QUARTS_BITS = 2;

   public static int fromBlock(int arg0_m47896897dc0cb293) {
      return arg0_m47896897dc0cb293 >> 2;
   }

   private QuartPos() {
   }

   public static int quartLocal(int arg0_mc80fff98428de5f5) {
      return arg0_mc80fff98428de5f5 & 3;
   }

   public static int fromSection(int arg0_m44534a8eae82f7d1) {
      return arg0_m44534a8eae82f7d1 << 2;
   }

   public static int toSection(int arg0_me0aa923359d7a989) {
      return arg0_me0aa923359d7a989 >> 2;
   }

   public static int toBlock(int arg0_m56f52d016e0e82da) {
      return arg0_m56f52d016e0e82da << 2;
   }
}
