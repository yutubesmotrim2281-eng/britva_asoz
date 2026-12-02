package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import java.util.function.Consumer;
import net.minecraft.world.level.ChunkPos;

public interface ChunkTrackingView {
   ChunkTrackingView EMPTY = new ChunkTrackingView() {
      @Override
      public boolean contains(int arg0_m0b15260b44a0a9e4, int arg1_m0b15260b44a0a9e4, boolean arg2_m0b15260b44a0a9e4) {
         return false;
      }

      @Override
      public void forEach(Consumer<ChunkPos> arg0_md7bf5dcc6989dc30) {
      }
   };

   static boolean isWithinDistance(
      int arg0_m1f6449a5b8edeb7f,
      int arg1_m1f6449a5b8edeb7f,
      int arg2_m1f6449a5b8edeb7f,
      int arg3_m1f6449a5b8edeb7f,
      int arg4_m1f6449a5b8edeb7f,
      boolean arg5_m1f6449a5b8edeb7f
   ) {
      int local6_3_m1f6449a5b8edeb7f = arg5_m1f6449a5b8edeb7f ? 2 : 1;
      long local7_4_m1f6449a5b8edeb7f = Math.max(0, Math.abs(arg3_m1f6449a5b8edeb7f - arg0_m1f6449a5b8edeb7f) - local6_3_m1f6449a5b8edeb7f);
      long local9_5_m1f6449a5b8edeb7f = Math.max(0, Math.abs(arg4_m1f6449a5b8edeb7f - arg1_m1f6449a5b8edeb7f) - local6_3_m1f6449a5b8edeb7f);
      long local11_6_m1f6449a5b8edeb7f = local7_4_m1f6449a5b8edeb7f * local7_4_m1f6449a5b8edeb7f + local9_5_m1f6449a5b8edeb7f * local9_5_m1f6449a5b8edeb7f;
      int local13_7_m1f6449a5b8edeb7f = arg2_m1f6449a5b8edeb7f * arg2_m1f6449a5b8edeb7f;
      return local11_6_m1f6449a5b8edeb7f < local13_7_m1f6449a5b8edeb7f;
   }

   boolean contains(int var1, int var2, boolean var3);

   default boolean contains(int arg0_m77f4b696e6a3dfb8, int arg1_m77f4b696e6a3dfb8) {
      return this.contains(arg0_m77f4b696e6a3dfb8, arg1_m77f4b696e6a3dfb8, true);
   }

   void forEach(Consumer<ChunkPos> var1);

   default boolean contains(ChunkPos arg0_m2f1f279ba00cc597) {
      return this.contains(arg0_m2f1f279ba00cc597.x, arg0_m2f1f279ba00cc597.z);
   }

   static void difference(
      ChunkTrackingView arg0_me85aff098e5f4829,
      ChunkTrackingView arg1_me85aff098e5f4829,
      Consumer<ChunkPos> arg2_me85aff098e5f4829,
      Consumer<ChunkPos> arg3_me85aff098e5f4829
   ) {
      if (!arg0_me85aff098e5f4829.equals(arg1_me85aff098e5f4829)) {
         if (arg0_me85aff098e5f4829 instanceof ChunkTrackingView.Positioned local4_1_me85aff098e5f4829
            && arg1_me85aff098e5f4829 instanceof ChunkTrackingView.Positioned local5_2_me85aff098e5f4829
            && local4_1_me85aff098e5f4829.squareIntersects(local5_2_me85aff098e5f4829)) {
            int local6_3_me85aff098e5f4829 = Math.min(local4_1_me85aff098e5f4829.minX(), local5_2_me85aff098e5f4829.minX());
            int local7_4_me85aff098e5f4829 = Math.min(local4_1_me85aff098e5f4829.minZ(), local5_2_me85aff098e5f4829.minZ());
            int local8_5_me85aff098e5f4829 = Math.max(local4_1_me85aff098e5f4829.maxX(), local5_2_me85aff098e5f4829.maxX());
            int local9_6_me85aff098e5f4829 = Math.max(local4_1_me85aff098e5f4829.maxZ(), local5_2_me85aff098e5f4829.maxZ());

            for (int local10_7_me85aff098e5f4829 = local6_3_me85aff098e5f4829;
               local10_7_me85aff098e5f4829 <= local8_5_me85aff098e5f4829;
               local10_7_me85aff098e5f4829++
            ) {
               for (int local11_8_me85aff098e5f4829 = local7_4_me85aff098e5f4829;
                  local11_8_me85aff098e5f4829 <= local9_6_me85aff098e5f4829;
                  local11_8_me85aff098e5f4829++
               ) {
                  boolean local12_9_me85aff098e5f4829 = local4_1_me85aff098e5f4829.contains(local10_7_me85aff098e5f4829, local11_8_me85aff098e5f4829);
                  boolean local13_10_me85aff098e5f4829 = local5_2_me85aff098e5f4829.contains(local10_7_me85aff098e5f4829, local11_8_me85aff098e5f4829);
                  if (local12_9_me85aff098e5f4829 != local13_10_me85aff098e5f4829) {
                     if (local13_10_me85aff098e5f4829) {
                        arg2_me85aff098e5f4829.accept(new ChunkPos(local10_7_me85aff098e5f4829, local11_8_me85aff098e5f4829));
                     } else {
                        arg3_me85aff098e5f4829.accept(new ChunkPos(local10_7_me85aff098e5f4829, local11_8_me85aff098e5f4829));
                     }
                  }
               }
            }

            return;
         }

         arg0_me85aff098e5f4829.forEach(arg3_me85aff098e5f4829);
         arg1_me85aff098e5f4829.forEach(arg2_me85aff098e5f4829);
      }
   }

   static boolean isInViewDistance(
      int arg0_mf9aa153441fcfc01, int arg1_mf9aa153441fcfc01, int arg2_mf9aa153441fcfc01, int arg3_mf9aa153441fcfc01, int arg4_mf9aa153441fcfc01
   ) {
      return isWithinDistance(arg0_mf9aa153441fcfc01, arg1_mf9aa153441fcfc01, arg2_mf9aa153441fcfc01, arg3_mf9aa153441fcfc01, arg4_mf9aa153441fcfc01, false);
   }

   static ChunkTrackingView of(ChunkPos arg0_mf1b90ed6878e4c72, int arg1_mf1b90ed6878e4c72) {
      return new ChunkTrackingView.Positioned(arg0_mf1b90ed6878e4c72, arg1_mf1b90ed6878e4c72);
   }

   default boolean isInViewDistance(int arg0_mbe6c74da8af29cdd, int arg1_mbe6c74da8af29cdd) {
      return this.contains(arg0_mbe6c74da8af29cdd, arg1_mbe6c74da8af29cdd, false);
   }

   record Positioned(ChunkPos center, int viewDistance) implements ChunkTrackingView {
      int maxX() {
         return this.center.x + this.viewDistance + 1;
      }

      @Override
      public void forEach(Consumer<ChunkPos> arg0_m7bd13b3cbfff684b) {
         for (int local2_1_m7bd13b3cbfff684b = this.minX(); local2_1_m7bd13b3cbfff684b <= this.maxX(); local2_1_m7bd13b3cbfff684b++) {
            for (int local3_2_m7bd13b3cbfff684b = this.minZ(); local3_2_m7bd13b3cbfff684b <= this.maxZ(); local3_2_m7bd13b3cbfff684b++) {
               if (this.contains(local2_1_m7bd13b3cbfff684b, local3_2_m7bd13b3cbfff684b)) {
                  arg0_m7bd13b3cbfff684b.accept(new ChunkPos(local2_1_m7bd13b3cbfff684b, local3_2_m7bd13b3cbfff684b));
               }
            }
         }
      }

      int maxZ() {
         return this.center.z + this.viewDistance + 1;
      }

      int minX() {
         return this.center.x - this.viewDistance - 1;
      }

      @VisibleForTesting
      protected boolean squareIntersects(ChunkTrackingView.Positioned arg0_m82c5db1020ff2216) {
         return this.minX() <= arg0_m82c5db1020ff2216.maxX()
            && this.maxX() >= arg0_m82c5db1020ff2216.minX()
            && this.minZ() <= arg0_m82c5db1020ff2216.maxZ()
            && this.maxZ() >= arg0_m82c5db1020ff2216.minZ();
      }

      int minZ() {
         return this.center.z - this.viewDistance - 1;
      }

      @Override
      public boolean contains(int arg0_m83b3f7a133d8edf5, int arg1_m83b3f7a133d8edf5, boolean arg2_m83b3f7a133d8edf5) {
         return ChunkTrackingView.isWithinDistance(
            this.center.x, this.center.z, this.viewDistance, arg0_m83b3f7a133d8edf5, arg1_m83b3f7a133d8edf5, arg2_m83b3f7a133d8edf5
         );
      }
   }
}
