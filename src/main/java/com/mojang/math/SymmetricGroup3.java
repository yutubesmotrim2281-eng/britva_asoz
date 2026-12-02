package com.mojang.math;

import java.util.Arrays;
import net.minecraft.Util;
import org.joml.Matrix3f;

public enum SymmetricGroup3 {
   P123(0, 1, 2),
   P213(1, 0, 2),
   P132(0, 2, 1),
   P231(1, 2, 0),
   P312(2, 0, 1),
   P321(2, 1, 0);

   private final int[] permutation;
   private final Matrix3f transformation;
   private static final int ORDER = 3;
   private static final SymmetricGroup3[][] cayleyTable = Util.make(
      new SymmetricGroup3[values().length][values().length],
      arg0_mc2fd10f3836f5da5 -> {
         for (SymmetricGroup3 local4_2_mc2fd10f3836f5da5 : values()) {
            for (SymmetricGroup3 local8_4_mc2fd10f3836f5da5 : values()) {
               int[] local9_5_mc2fd10f3836f5da5 = new int[3];

               for (int local10_6_mc2fd10f3836f5da5 = 0; local10_6_mc2fd10f3836f5da5 < 3; local10_6_mc2fd10f3836f5da5++) {
                  local9_5_mc2fd10f3836f5da5[local10_6_mc2fd10f3836f5da5] = local4_2_mc2fd10f3836f5da5.permutation[local8_4_mc2fd10f3836f5da5.permutation[local10_6_mc2fd10f3836f5da5]];
               }

               SymmetricGroup3 local10_8_mc2fd10f3836f5da5 = Arrays.stream(values())
                  .filter(arg1_mca37675f4c825d34 -> Arrays.equals(arg1_mca37675f4c825d34.permutation, local9_5_mc2fd10f3836f5da5))
                  .findFirst()
                  .get();
               arg0_mc2fd10f3836f5da5[local4_2_mc2fd10f3836f5da5.ordinal()][local8_4_mc2fd10f3836f5da5.ordinal()] = local10_8_mc2fd10f3836f5da5;
            }
         }
      }
   );

   SymmetricGroup3(int arg2_mf81d4f500d7a2de7, int arg3_mf81d4f500d7a2de7, int arg4_mf81d4f500d7a2de7) {
      this.permutation = new int[]{arg2_mf81d4f500d7a2de7, arg3_mf81d4f500d7a2de7, arg4_mf81d4f500d7a2de7};
      this.transformation = new Matrix3f();
      this.transformation.set(this.permutation(0), 0, 1.0F);
      this.transformation.set(this.permutation(1), 1, 1.0F);
      this.transformation.set(this.permutation(2), 2, 1.0F);
   }

   public SymmetricGroup3 compose(SymmetricGroup3 arg0_m83a310298b88c5db) {
      return cayleyTable[this.ordinal()][arg0_m83a310298b88c5db.ordinal()];
   }

   public int permutation(int arg0_m495809898ca01bb7) {
      return this.permutation[arg0_m495809898ca01bb7];
   }

   public Matrix3f transformation() {
      return this.transformation;
   }
}
